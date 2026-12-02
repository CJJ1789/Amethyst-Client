package net.client.mixin;

import net.client.ClientConfig;
import net.client.feature.ClickEffects;
import net.client.util.ServerListDrag;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Backdrop: MD3 surface for menu screens, blur + dim while in world. */
@Mixin({Screen.class})
public class ScreenMixin {
   @Shadow
   protected MinecraftClient client;

   @Shadow
   public int width;

   @Shadow
   public int height;

   // 1.0.2_18：删掉 here 原有的三段 renderBackground / renderDirtBackground 注入。
   // 它们自 1.0.2_17 起已经是空实现（方法体直接 return），却仍然 cancellable，
   // 与 com.amethyst.blur.mixin.ScreenMixin 抢同一个方法的 HEAD —— 谁先执行由加载顺序决定。
   // 原版页面背景交回原版 / Blur，这里不再插手。

   /** 标记 Screen 渲染区间，供 TextColorMixin 判断「这段文字是不是菜单里的」。 */
   @Inject(method = {"render(IIF)V"}, at = {@At("HEAD")})
   private void client$enterScreenRender(int mouseX, int mouseY, float delta, CallbackInfo ci) {
      // 1.0.3_29：字体阴影改为独立开关，文字渲染不再按屏幕类型屏蔽阴影。
      net.client.ui.ScreenRenderFlag.begin();
   }

   @Inject(method = {"render(IIF)V"}, at = {@At("RETURN")})
   private void client$exitScreenRender(int mouseX, int mouseY, float delta, CallbackInfo ci) {
      net.client.ui.ScreenRenderFlag.end();
   }

   /**
    * 1.0.3_18：点击特效真正的触发点。
    *
    * <p>之前挂在 {@code MinecraftClient.tick()} 里 {@code currentScreen.handleMouse()} 那个
    * INVOKE 上，但原版那段循环的条件是 {@code currentScreen == null || passEvents}——
    * 也就是说<b>只有没开界面的时候</b>才会走到，而开了界面时鼠标事件是
    * {@code Screen.handleInput()} → {@code Screen.handleMouse()} 这条链处理的。
    * 客户端自己的界面还重写了 mouseClicked 且不调 super，所以哪条都漏。
    * 挂到 {@code Screen.handleMouse()} 的 HEAD 上，所有界面的每一次鼠标事件都会经过这里，
    * 包括自绘界面。Soar 挂 mouseClicked 能生效也是因为它自己的界面会调 super，这里不能照抄。</p>
    */
   @Inject(method = {"handleMouse"}, at = {@At("HEAD")})
   private void client$clickEffect(CallbackInfo ci) {
      if (!ClientConfig.clickEffect) {
         return;
      }
      if (Mouse.getEventButton() != 0 || !Mouse.getEventButtonState()) {
         return;
      }
      int sw = this.width;
      int sh = this.height;
      if (sw <= 0 || sh <= 0 || this.client == null) {
         return;
      }
      int guiX = Mouse.getEventX() * sw / this.client.width;
      int guiY = sh - Mouse.getEventY() * sh / this.client.height - 1;
      ClickEffects.add(guiX, guiY);
   }

   @Inject(method = {"mouseDragged(IIIJ)V"}, at = {@At("HEAD")}, cancellable = true)
   private void client$serverListDrag(int mouseX, int mouseY, int button, long time,
                                              CallbackInfo ci) {
      if ((Object) this instanceof MultiplayerScreen
              && ServerListDrag.onDrag((MultiplayerScreen)(Object)this, mouseX, mouseY, button)) {
         // While a row is being reordered, do not let EntryListWidget also
         // handle the same drag (which made the list scroll under the row).
         ci.cancel();
      }
   }

}
