package net.client.mixin;

import net.client.ClientConfig;
import net.client.ui.ChatRenderFlag;
import net.client.util.HudFill;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ChatHud.class},
   priority = 1200
)
public abstract class ChatHudMixin {
   /*
    * 1.0.4 perf：聊天行宽缓存。
    *
    * 面板高度 / 宽度需要知道「可见行里最长的一行有多宽」。旧实现每帧都对每一行
    * 调 asFormattedString()（逐字符拼 § 样式码）再 getStringWidth()（逐字符查
    * 字形宽度），手机上就是每帧固定几十微秒的字符串垃圾 + 上千次字形查表。
    *
    * 行宽只取决于文本本身，所以按 ChatHudLine 的对象身份缓存（聊天行是不可变的
    * 文本快照，同一对象宽度恒定）。容量 32 的环形表、开放寻址，命中时零分配；
    * 表满后按写入游标覆盖最旧的槽位（旧对象已经被淘汰，不会再用到）。
    */
   private static final int WIDTH_CACHE_SIZE = 32;
   private static final int WIDTH_CACHE_MASK = WIDTH_CACHE_SIZE - 1;
   private static final ChatHudLine[] widthKeys = new ChatHudLine[WIDTH_CACHE_SIZE];
   private static final int[] widthValues = new int[WIDTH_CACHE_SIZE];
   private static int widthCursor;
   /** 现代字体开关会改变 getStringWidth 的结果，切换时整表作废。 */
   private static boolean widthCacheModernFont;

   @Shadow
   @Final
   private MinecraftClient client;

   @Shadow
   private java.util.List<ChatHudLine> visibleMessages;

   @Shadow
   private int scrolledLines;

   @Shadow
   public abstract int getWidth();

   @Shadow
   public abstract float getChatScale();

   @Shadow
   public abstract int getVisibleLineCount();

   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/ChatHud;fill(IIIII)V",
         ordinal = 0
      )
   )
   private static void client$chatBackground(int x1, int y1, int x2, int y2, int color) {
      // 样式模式下每句话的黑条由下面那一张整面板代替，这里直接跳过。
      if (ClientConfig.chatPanelStyle != 0) {
         return;
      }
      // 1.0.3_28：默认面板下直接用「聊天框背景颜色」，不再有背景开关/透明度滑块。
      int fade = color >>> 24 & 0xFF;
      int picked = ClientConfig.chatBgColor >>> 24 & 0xFF;
      int alpha = (int)Math.min(255.0F, (float)(picked * fade) / 127.0F);
      color = alpha << 24 | ClientConfig.chatBgColor & 16777215;

      HudFill.fill(x1, y1, x2, y2, color);
   }

   private static float animW = -1f;
   private static float animH = 0f;
   private static float animA = 0f;

   /** 聊天框高度修复：未聚焦时整体上移 12px，避免挡住血量/饥饿条（Lunar 同款）。 */
   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/GlStateManager;translate(FFF)V",
         ordinal = 0
      )
   )
   private static void client$chatHeightFix(float x, float y, float z) {
      boolean focused = MinecraftClient.getInstance().currentScreen
            instanceof net.minecraft.client.gui.screen.ChatScreen;
      float lift = ClientConfig.chatHeightFix && !focused ? 12f : 0f;
      // 1.0.5：聊天栏位置统一由「编辑 HUD 位置」页面调整（默认值等价于原版 (2,20)），
      // 不再有「自定义位置」开关。
      //
      // 坐标系：InGameHud.render 先把矩阵移到 (0, H-48) 才调 ChatHud.render，
      // 这里拿到的 20 是相对那个点的。
      //
      // 百分比用 HudLayout 的「可移动范围」语义：0 = 贴边、0.5 = 正中、1 = 贴另一边，
      // 计算时把文字块自身尺寸从可移动范围里扣掉，所以读数就是眼睛看到的位置。
      net.minecraft.client.util.Window window =
            net.client.util.HudMetrics.window(MinecraftClient.getInstance());
      if (window != null) {
         float sw = (float)window.getScaledWidth();
         float sh = (float)window.getScaledHeight();
         net.minecraft.client.gui.hud.ChatHud chat = MinecraftClient.getInstance().inGameHud.getChatHud();
         float chatScale = chat == null ? 1f : chat.getChatScale();
         float scale = net.client.util.HudLayout.clampScale(ClientConfig.chatHudScale);
         float boxW = net.client.util.HudLayout.chatBoxW(chatScale, scale);
         float boxH = net.client.util.HudLayout.chatBoxH(chatScale, scale);
         x = net.client.util.HudLayout.px(ClientConfig.chatPosX, sw, boxW);
         float anchor = net.client.util.HudLayout.bottom(ClientConfig.chatPosY, sh, boxH);
         // 转成 chat 局部坐标：anchor 是绝对 Y，外层已经把矩阵移到了 H-48。
         y = anchor - (sh - 48f);
      }
      com.mojang.blaze3d.platform.GlStateManager.translate(x, y - lift, z);
   }

   /**
    * 1.0.5：聊天栏大小（0.01–2.00）。
    *
    * <p>原版 render 里只有一处 {@code GlStateManager.scale(g, g, 1)}（translate 之后、
    * 逐行绘制之前），在这里把自定义缩放乘进去：缩放以文字块底边为锚点，所以
    * 变大向上长、变小向上收，位置锚点本身不动。</p>
    */
   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/GlStateManager;scale(FFF)V",
         ordinal = 0
      )
   )
   private static void client$chatScale(float x, float y, float z) {
      float s = net.client.util.HudLayout.clampScale(ClientConfig.chatHudScale);
      com.mojang.blaze3d.platform.GlStateManager.scale(x * s, y * s, z);
   }

   /** 聊天栏绘制区间：文字改用 7px / 9px 行高的 CHAT_TEXT。 */
   @Inject(method = {"render"}, at = {@At("HEAD")})
   private void client$beginChatText(int ticks, CallbackInfo ci) {
      ChatRenderFlag.begin();
   }

   @Inject(method = {"render"}, at = {@At("RETURN")})
   private void client$endChatText(int ticks, CallbackInfo ci) {
      ChatRenderFlag.end();
   }

   /**
    * 现代化聊天框背景（带展开/收起过渡）。
    *
    * <p>在 render 的 HEAD 里自己铺矩阵画，而不是等 scale 之后：这样即使这一帧
    * 一条消息都没有（原版会提前 return），面板仍然会按动画缩到 0 再消失。</p>
    */
   @Inject(method = {"render"}, at = {@At("HEAD")})
   private void client$modernPanel(int ticks, CallbackInfo ci) {
      // 「隐藏聊天栏」开关走的是 client$hideChat 的 HEAD cancel，而本方法同样挂在
      // HEAD 上。两个回调的注入顺序并不保证（取消之后这里的自绘面板仍可能已经
      // 画完），所以隐藏时必须在这里自己先退出，否则换了聊天栏样式后那块背景
      // 仍然留在屏幕上（回放导出里也同样会漏出来）。
      if (!ClientConfig.chatVisible || ci.isCancelled()) {
         return;
      }
      if (ClientConfig.chatPanelStyle == 0) {
         return;
      }
      if (this.client.options.chatVisibilityType == PlayerEntity.ChatVisibilityType.HIDDEN) {
         return;
      }
      boolean focused = this.client.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen;
      float fade = this.client.options.chatOpacity * 0.9F + 0.1F;
      int limit = this.getVisibleLineCount();
      int lines = 0;
      int longest = 0;
      for (int m = 0; m < limit; m++) {
         int index = m + this.scrolledLines;
         if (index >= this.visibleMessages.size()) {
            break;
         }
         ChatHudLine line = this.visibleMessages.get(index);
         if (line == null) {
            continue;
         }
         int age = ticks - line.getCreationTick();
         if (age >= 200 && !focused) {
            break;
         }
         double d = 1.0D - (double)age / 200.0D;
         d *= 10.0D;
         d = MathHelper.clamp(d, 0.0D, 1.0D);
         d *= d;
         int alpha = (int)(255.0D * d);
         if (focused) {
            alpha = 255;
         }
         alpha = (int)((float)alpha * fade);
         // 1.0.3：淡到几乎看不见的行不再参与面板高度。之前只跳过 alpha<=3，
         // 结果顶部会留出两三行空白，可见文字被挤在面板最底部。
         if (alpha <= 20) {
            continue;
         }
         lines = m + 1;
         // 1.0.4 perf：原文每帧对每行做 asFormattedString() + getStringWidth()，
         // 一帧最多十几次字符串拼接、几百次字形查询，全程跑在渲染线程上。
         // 行宽只跟文本内容有关，这里按 ChatHudLine 对象身份缓存，命中时零分配。
         longest = Math.max(longest, client$lineWidth(line));
      }

      float chatScale = this.getChatScale();
      int cap = MathHelper.ceil((float)this.getWidth() / chatScale) + 4;
      int screen = (int)((float)net.client.util.HudMetrics.window(this.client).getScaledWidth() / chatScale);
      int targetW = lines <= 0 ? 0 : Math.min(screen - 4, Math.max(cap, longest + 10));
      int targetH = lines * 9;
      float targetA = lines <= 0 ? 0f : (float)Math.min(255, (int)(100.0F * fade) + 20);

      if (animW < 0f) {
         animW = (float)targetW;
         animH = (float)targetH;
         animA = targetA;
      }
      // 每帧 22% 的平滑，约 6~8 帧（0.1~0.15 秒）完成展开/收起。
      animW += ((float)targetW - animW) * 0.22f;
      animH += ((float)targetH - animH) * 0.22f;
      animA += (targetA - animA) * 0.22f;
      if (animW < 0.5f || animH < 0.5f || animA < 3f) {
         return;
      }

      float lift = ClientConfig.chatHeightFix && !focused ? 12f : 0f;
      float panelX = 2.0F;
      float panelY = 20.0F;
      float hudScale = net.client.util.HudLayout.clampScale(ClientConfig.chatHudScale);
      // 本方法挂在 ChatHud.render 的 HEAD，仍在 InGameHud 那层 translate(0, H-48) 里，
      // 所以和文字一样用 chat 局部坐标；百分比范围同样扣掉文字块高度。
      net.minecraft.client.util.Window window =
            net.client.util.HudMetrics.window(this.client);
      float sw = (float)window.getScaledWidth();
      float sh = (float)window.getScaledHeight();
      float boxW = net.client.util.HudLayout.chatBoxW(chatScale, hudScale);
      float boxH = net.client.util.HudLayout.chatBoxH(chatScale, hudScale);
      panelX = net.client.util.HudLayout.px(ClientConfig.chatPosX, sw, boxW);
      float anchor = net.client.util.HudLayout.bottom(ClientConfig.chatPosY, sh, boxH);
      panelY = anchor - (sh - 48f);
      com.mojang.blaze3d.platform.GlStateManager.pushMatrix();
      com.mojang.blaze3d.platform.GlStateManager.translate(panelX, panelY - lift, 0.0F);
      com.mojang.blaze3d.platform.GlStateManager.scale(chatScale * hudScale, chatScale * hudScale, 1.0F);
      // 1.0.3_26：这里从「现代化淡黑面板」换成 Soar 的 HUD 背景样式。
      // animA 最高约 120（100*fade + 20），按它换算淡入淡出系数。
      HudTheme.hudPanel(ClientConfig.chatPanelStyle,
            -2f, -(float)Math.ceil(animH) - 1f, (float)Math.ceil(animW) + 4f,
            (float)Math.ceil(animH) + 1f, Math.min(1f, animA / 120f));
      com.mojang.blaze3d.platform.GlStateManager.popMatrix();
   }

   /**
    * 1.0.3_26：Soar Light 面板是 240,240,240，白色聊天字几乎看不见。
    * Soar 本身在 Dark/Light 主题下会把模块文字换成主题色；这里退一步，
    * 浅色面板时把聊天文字压成深灰，保留原 alpha 和 § 颜色代码。
    */
   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/font/TextRenderer;drawWithShadow(Ljava/lang/String;FFI)I"
      ),
      require = 0
   )
   private int client$lightChatText(net.minecraft.client.font.TextRenderer font,
         String text, float x, float y, int color) {
      // 26.12.06_7：浅色面板也保持原色（白字 + 阴影），不再压成深灰。
      return font.drawWithShadow(text, x, y, color);
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void client$hideChat(int ticks, CallbackInfo ci) {
      if (!ClientConfig.chatVisible) {
         ci.cancel();
      }
   }

   /** 取某行聊天文本的渲染宽度（带身份缓存，等价于原来的 getStringWidth）。 */
   private static int client$lineWidth(ChatHudLine line) {
      if (widthCacheModernFont != ClientConfig.modernFont) {
         widthCacheModernFont = ClientConfig.modernFont;
         for (int i = 0; i < WIDTH_CACHE_SIZE; i++) {
            widthKeys[i] = null;
         }
         widthCursor = 0;
      }
      int slot = System.identityHashCode(line) & WIDTH_CACHE_MASK;
      for (int i = 0; i < WIDTH_CACHE_SIZE; i++) {
         int at = (slot + i) & WIDTH_CACHE_MASK;
         ChatHudLine key = widthKeys[at];
         if (key == line) {
            return widthValues[at];
         }
         if (key == null) {
            int width = MinecraftClient.getInstance().textRenderer
                  .getStringWidth(line.getText().asFormattedString());
            widthKeys[at] = line;
            widthValues[at] = width;
            return width;
         }
      }
      // 表满：覆盖游标位置（被覆盖的行早已滚出可见区）。
      int at = widthCursor++ & WIDTH_CACHE_MASK;
      int width = MinecraftClient.getInstance().textRenderer
            .getStringWidth(line.getText().asFormattedString());
      widthKeys[at] = line;
      widthValues[at] = width;
      return width;
   }
}
