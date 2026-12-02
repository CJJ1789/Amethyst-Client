package net.client.mixin;

import net.client.ClientConfig;
import net.client.util.Anim;
import net.client.util.EaseBack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.platform.GlStateManager;

/**
 * 物品栏动画 / 粒子（Soar InventoryMod）+ 阻止药水效果移屏（InventoryEffectRenderer）。
 * 物品栏功能现在常开；背景交给动态模糊，不再绘制原版半透明黑底。
 */
@Mixin({HandledScreen.class})
public abstract class HandledScreenMixin {
   @Unique
   private final Anim client$xAnim = new Anim(0.0F);
   @Unique
   private final Anim client$yAnim = new Anim(0.0F);
   @Unique
   private EaseBack client$xBack;
   @Unique
   private EaseBack client$yBack;
   @Unique
   private boolean client$animPushed;

   @Shadow
   protected abstract boolean handleHotbarKeyPressed(int keyCode);

   @Inject(method = {"init"}, at = {@At("TAIL")})
   private void client$resetAnim(CallbackInfo ci) {
      Screen self = (Screen)(Object)this;
      this.client$xAnim.setValue(0.0F);
      this.client$yAnim.setValue(0.0F);
      if (ClientConfig.invAnimation && ClientConfig.invAnimationType == 1) {
         this.client$xBack = new EaseBack(380L, (float)self.width);
         this.client$yBack = new EaseBack(380L, (float)self.height);
      } else {
         this.client$xBack = null;
         this.client$yBack = null;
      }
   }

   /** 不再绘制原版半透明黑底，背后统一交给动态模糊。 */
   @Redirect(
      method = {"render"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/ingame/HandledScreen;renderBackground()V")
   )
   private void client$noVanillaBackground(HandledScreen screen) {
   }

   @Inject(method = {"render"}, at = {@At("HEAD")})
   private void client$openAnimIn(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
      this.client$animPushed = false;
      if (!ClientConfig.invAnimation) {
         return;
      }

      Screen self = (Screen)(Object)this;
      float w = (float)self.width;
      float h = (float)self.height;
      float scaleX;
      float scaleY;
      if (ClientConfig.invAnimationType == 1 && this.client$xBack != null) {
         scaleX = this.client$xBack.get() / w;
         scaleY = this.client$yBack.get() / h;
         GlStateManager.pushMatrix();
         GlStateManager.translate(w / 2.0F - w * scaleX / 2.0F, h / 2.0F - h * scaleY / 2.0F, 0.0F);
      } else {
         this.client$xAnim.set(w, 18.0D);
         this.client$yAnim.set(h, 18.0D);
         scaleX = this.client$xAnim.get() / w;
         scaleY = this.client$yAnim.get() / h;
         GlStateManager.pushMatrix();
         GlStateManager.translate(w / 2.0F - w * scaleX / 2.0F, h / 2.0F - h * scaleY / 2.0F, 0.0F);
      }
      GlStateManager.scale(Math.max(scaleX, 0.001F), Math.max(scaleY, 0.001F), 1.0F);
      this.client$animPushed = true;
   }

   @Inject(method = {"render"}, at = {@At("RETURN")})
   private void client$openAnimOut(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
      if (this.client$animPushed) {
         this.client$animPushed = false;
         GlStateManager.popMatrix();
      }
   }

   /** 鼠标点数字键把物品塞进热键栏（原版只在键盘操作里处理）。 */
   @Inject(method = {"mouseClicked"}, at = {@At("RETURN")})
   private void client$hotbarClick(int mouseX, int mouseY, int button, CallbackInfo ci) {
      if (button >= 100) {
         MinecraftClient mc = MinecraftClient.getInstance();
         int code = button - 100;
         // 鼠标侧键设成了「打开物品栏」时，再点一下就是关界面（和 Soar 的 HEAD 取消一致）。
         if (mc.options != null && mc.player != null
               && code == mc.options.inventoryKey.getCode()) {
            ((PlayerEntityInvoker)(Object)mc.player).client$closeHandledScreen();
            return;
         }
         this.handleHotbarKeyPressed(code);
      }
   }

}
