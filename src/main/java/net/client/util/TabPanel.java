package net.client.util;

import com.mojang.blaze3d.platform.GlStateManager;

/**
 * Tab 玩家列表的整块背景。
 *
 * <p>原版把表头、玩家行区、表尾各画一条黑底，看起来是三段分开的。这里把一帧里
 * 所有 fill 的矩形合并成一个包围盒，只画一张圆角面板；并用 0→1 的进度做展开/
 * 收起（缩放 + 透明度），打开和关闭都有过渡。</p>
 */
public final class TabPanel {
   /** 本帧刚收集到的实时包围盒。 */
   private static float liveMinX, liveMinY, liveMaxX, liveMaxY;
   /** 上一帧已经确认的包围盒；HEAD 画面板时用这一份，避免 reset 后空白。 */
   private static float panelMinX, panelMinY, panelMaxX, panelMaxY;
   private static boolean hasBounds;
   private static float progress;
   private static long lastRenderMs;

   private TabPanel() {
   }

   public static void reset() {
      liveMinX = Float.MAX_VALUE;
      liveMinY = Float.MAX_VALUE;
      liveMaxX = -Float.MAX_VALUE;
      liveMaxY = -Float.MAX_VALUE;
   }

   public static void collect(int x1, int y1, int x2, int y2) {
      liveMinX = Math.min(liveMinX, (float)Math.min(x1, x2));
      liveMinY = Math.min(liveMinY, (float)Math.min(y1, y2));
      liveMaxX = Math.max(liveMaxX, (float)Math.max(x1, x2));
      liveMaxY = Math.max(liveMaxY, (float)Math.max(y1, y2));
   }

   /** 本帧 Tab 正在渲染：用上一帧的包围盒先把面板画出来，再更新进度。 */
   public static void beginFrame(long now) {
      long dt = lastRenderMs == 0L ? 16L : Math.min(80L, now - lastRenderMs);
      lastRenderMs = now;
      progress = Math.min(1.0F, progress + (float)dt / 140.0F);
      if (hasBounds) {
         draw(progress);
      }
   }

   public static void endFrame() {
      if (liveMinX != Float.MAX_VALUE) {
         panelMinX = liveMinX;
         panelMinY = liveMinY;
         panelMaxX = liveMaxX;
         panelMaxY = liveMaxY;
         hasBounds = true;
      }
   }

   /** Tab 已经关掉：没有新的 render 了，这里让面板继续收起到 0。 */
   public static void tickClosed(long now) {
      if (!hasBounds || progress <= 0.0F) {
         return;
      }
      if (now - lastRenderMs > 40L) {
         progress = Math.max(0.0F, progress - 16.0F / 140.0F);
         draw(progress);
      }
   }

   private static void draw(float p) {
      if (p <= 0.02F) {
         return;
      }
      float w = panelMaxX - panelMinX;
      float h = panelMaxY - panelMinY;
      if (w <= 0f || h <= 0f) {
         return;
      }
      float scale = 0.92F + 0.08F * p;
      float cx = (panelMinX + panelMaxX) * 0.5F;
      float cy = (panelMinY + panelMaxY) * 0.5F;
      GlStateManager.pushMatrix();
      GlStateManager.translate(cx, cy, 0.0F);
      GlStateManager.scale(scale, scale, 1.0F);
      // 1.0.3_26：Tab 跟随计分板的 HUD 背景样式（原版样式不会走到这里）。
      HudTheme.hudPanel(net.client.ClientConfig.scorePanelStyle, -w / 2.0F, -h / 2.0F, w, h, p);
      GlStateManager.popMatrix();
   }
}
