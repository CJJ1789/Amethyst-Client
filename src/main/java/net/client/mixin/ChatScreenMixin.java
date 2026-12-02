package net.client.mixin;

import net.client.ClientConfig;
import net.client.ui.ChatRenderFlag;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.0.3_26：聊天输入行也要有一块和聊天记录同风格的底衬。
 *
 * <p>原版 ChatHud 只负责历史上的消息；输入框由 ChatScreen 自己画一条
 * 半透明黑带。1.0.3 起在样式模式下用 Redirect 把这条黑带整体替换成同风格
 * 的 Soar 面板，而不是在它上面再叠一层。</p>
 */
@Mixin(ChatScreen.class)
public class ChatScreenMixin {
   @Inject(method = {"render"}, at = {@At("HEAD")})
   private void client$beginChatText(int mouseX, int mouseY, float delta, CallbackInfo ci) {
      ChatRenderFlag.begin();
   }

   @Inject(method = {"render"}, at = {@At("RETURN")})
   private void client$endChatText(int mouseX, int mouseY, float delta, CallbackInfo ci) {
      ChatRenderFlag.end();
   }

   /**
    * 1.0.3：样式模式下把原版 ChatScreen 的输入条底衬整个替换掉。
    * 原来只是在 HEAD 再铺一层，原版 {@code fill(2, h-14, w-2, h-2, 0x80000000)}
    * 还会照画，于是深色输入条压在聊天面板上，出现两层叠加。
    */
   @Redirect(
      method = {"render"},
      at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screen/ChatScreen;fill(IIIII)V")
   )
   private static void client$chatInputBackground(int x1, int y1, int x2, int y2, int color) {
      if (ClientConfig.chatPanelStyle == 0) {
         net.minecraft.client.gui.DrawableHelper.fill(x1, y1, x2, y2, color);
         return;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null || mc.options == null
            || mc.options.chatVisibilityType == net.minecraft.entity.player.PlayerEntity.ChatVisibilityType.HIDDEN) {
         return;
      }
      Window window = new Window(mc);
      int w = (int) window.getScaledWidth();
      int h = (int) window.getScaledHeight();
      int style = ClientConfig.chatPanelStyle == HudTheme.STYLE_LIGHT
            ? HudTheme.STYLE_DARK : ClientConfig.chatPanelStyle;
      HudTheme.hudPanel(style, 2f, h - 14f, w - 4f, 12f, 0.9f);
   }
}
