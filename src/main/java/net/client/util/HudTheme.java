package net.client.util;

import com.mojang.blaze3d.platform.GlStateManager;

import net.client.ui.ClientTheme;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;

/**
 * HUD 背景样式 —— 原样移植 Soar {@code HUDMod.drawBackground} 的九种 Mod Theme。
 *
 * <p>Soar 用 NanoVG 画：{@code drawShadow} 是一圈由粗到细的黑色描边，
 * {@code drawGradientShadow} 是一圈渐变描边，{@code drawGradientRoundedRect} 是主色渐变。
 * 这里全部改走 Amethyst 的 Md3Canvas（主菜单 / 物品栏 / 热键栏同一套），并用
 * {@code beginPreserve} 保留调用处矩阵，聊天框、计分板、Tab 栏可以直接按各自坐标画。</p>
 *
 * <p>样式编号与 {@code SettingsSpec.PANEL_STYLE_NAMES} 一一对应。</p>
 */
public final class HudTheme {
   /** 原版：不铺面板（逐行黑条由调用方自己画）。 */
   public static final int STYLE_ORIGINAL = 0;
   /** Soar Normal：主色渐变底 + 黑投影。 */
   public static final int STYLE_NORMAL = 1;
   /** Soar Glow：主色渐变底 + 渐变发光。 */
   public static final int STYLE_GLOW = 2;
   /** Soar Outline：淡黑底 + 主色渐变描边 + 黑投影。 */
   public static final int STYLE_OUTLINE = 3;
   /** Soar Vanilla：淡黑底 + 黑投影。 */
   public static final int STYLE_VANILLA = 4;
   /** Soar Outline Glow：淡黑底 + 渐变描边 + 渐变发光。 */
   public static final int STYLE_OUTLINE_GLOW = 5;
   /** Soar Vanilla Glow：淡黑底 + 渐变发光。 */
   public static final int STYLE_VANILLA_GLOW = 6;
   /** Soar Shadow：只有一圈投影，内部透明。 */
   public static final int STYLE_SHADOW = 7;
   /** Soar Dark：深灰底 + 黑投影。 */
   public static final int STYLE_DARK = 8;
   /** Soar Light：浅灰底 + 黑投影。 */
   public static final int STYLE_LIGHT = 9;

   /** Soar 默认圆角。 */
   public static final float RADIUS = 6.0F;
   /** Soar Vanilla / Outline 的淡黑底（0x64000000）。 */
   public static final int VANILLA_COLOR = 0x64000000;

   private static final Md3Canvas CANVAS = new Md3Canvas();

   private HudTheme() {
   }

   /**
    * 1.0.3_27：名字标签专用面板。
    *
    * <p>名字标签是在「已经缩放/旋转过的世界矩阵」里画的，不能用 {@link Md3Canvas}
    * 那套屏幕坐标投影。这里直接往 Tessellator 里写四边形，坐标单位是名牌本地空间
    * （文本高 9，左右各留 2），所以描边/阴影厚度都用 0.1~0.3 这种小值。</p>
    */
   public static void nameTagPanel(int style, float halfWidth, float top, float bottom, float alphaMul) {
      if (style <= STYLE_ORIGINAL || halfWidth <= 0f) {
         return;
      }
      float a = Math.max(0f, Math.min(1f, alphaMul));
      int c1 = ClientTheme.accent1();
      int c2 = ClientTheme.accent2();
      float x0 = -halfWidth - 2f;
      float x1 = halfWidth + 2f;
      float y0 = top;
      float y1 = bottom;

      Tessellator tess = Tessellator.getInstance();
      BufferBuilder buf = tess.getBuffer();
      buf.begin(7, VertexFormats.POSITION_COLOR);

      boolean shadow = style == STYLE_NORMAL || style == STYLE_VANILLA
              || style == STYLE_SHADOW || style == STYLE_DARK || style == STYLE_LIGHT;
      boolean glow = style == STYLE_GLOW || style == STYLE_VANILLA_GLOW
              || style == STYLE_OUTLINE_GLOW;

      if (shadow && style != STYLE_SHADOW) {
         for (int i = 3; i >= 1; i--) {
            float e = i * 0.22f;
            quad(buf, x0 - e, y0 - e, x1 + e, y1 + e, argb(0, 0, 0, 12 * a));
         }
      }
      if (glow) {
         for (int i = 3; i >= 1; i--) {
            float e = i * 0.18f;
            int col = Md3Colors.lerp(c1, c2, 0.5f);
            int rgb = col & 0xFFFFFF;
            quad(buf, x0 - e, y0 - e, x1 + e, y1 + e,
                    (int)(9f * a) << 24 | rgb);
         }
      }
      if (style == STYLE_SHADOW) {
         // 只有投影：用 7 层递进的黑描边把中间留空，不能铺实心黑块。
         for (int i = 7; i >= 1; i--) {
            float e = i * 0.16f;
            float t = 0.13f;
            int alpha = Math.round((1f + i * 2f) * a);
            ring(buf, x0 - e, y0 - e, x1 + e, y1 + e, t, argb(0, 0, 0, alpha));
         }
      }

      switch (style) {
         case STYLE_NORMAL:
         case STYLE_GLOW:
            gradientFill(buf, x0, y0, x1, y1, c1, c2, 220f * a, 12);
            break;
         case STYLE_VANILLA:
         case STYLE_VANILLA_GLOW:
         case STYLE_OUTLINE:
         case STYLE_OUTLINE_GLOW:
            quad(buf, x0, y0, x1, y1, argb(0, 0, 0, 100f * a));
            break;
         case STYLE_DARK:
            quad(buf, x0, y0, x1, y1, argb(20, 20, 20, 220f * a));
            break;
         case STYLE_LIGHT:
            quad(buf, x0, y0, x1, y1, argb(240, 240, 240, 220f * a));
            break;
         default:
            break;
      }

      if (style == STYLE_OUTLINE || style == STYLE_OUTLINE_GLOW) {
         float t = 0.14f;
         quad(buf, x0, y0, x1, y0 + t, alphaOf(c1, 255f * a));
         quad(buf, x0, y1 - t, x1, y1, alphaOf(c2, 255f * a));
         quad(buf, x0, y0 + t, x0 + t, y1 - t, alphaOf(c1, 255f * a));
         quad(buf, x1 - t, y0 + t, x1, y1 - t, alphaOf(c2, 255f * a));
      }

      tess.draw();
   }

   private static void gradientFill(BufferBuilder buf, float x0, float y0, float x1, float y1,
         int c1, int c2, float alpha, int bands) {
      for (int i = 0; i < bands; i++) {
         float t0 = (float)i / bands;
         float t1 = (float)(i + 1) / bands;
         int col = Md3Colors.lerp(c1, c2, (t0 + t1) / 2f);
         int rgb = col & 0xFFFFFF;
         quad(buf, x0, y0 + (y1 - y0) * t0, x1, y0 + (y1 - y0) * t1,
                 alphaOf(rgb, alpha));
      }
   }

   private static int alphaOf(int rgb, float alpha) {
      int a = Math.max(0, Math.min(255, Math.round(alpha)));
      return a << 24 | rgb & 0xFFFFFF;
   }

   private static int argb(int r, int g, int b, float alpha) {
      int a = Math.max(0, Math.min(255, Math.round(alpha)));
      return a << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255;
   }

   private static void ring(BufferBuilder buf, float x0, float y0, float x1, float y1,
         float t, int color) {
      quad(buf, x0, y0, x1, y0 + t, color);
      quad(buf, x0, y1 - t, x1, y1, color);
      quad(buf, x0, y0 + t, x0 + t, y1 - t, color);
      quad(buf, x1 - t, y0 + t, x1, y1 - t, color);
   }

   private static void quad(BufferBuilder buf, float x0, float y0, float x1, float y1, int color) {
      float a = (float)(color >>> 24 & 0xFF) / 255f;
      float r = (float)(color >> 16 & 0xFF) / 255f;
      float g = (float)(color >> 8 & 0xFF) / 255f;
      float b = (float)(color & 0xFF) / 255f;
      buf.vertex((double)x0, (double)y1, 0.0).color(r, g, b, a).next();
      buf.vertex((double)x1, (double)y1, 0.0).color(r, g, b, a).next();
      buf.vertex((double)x1, (double)y0, 0.0).color(r, g, b, a).next();
      buf.vertex((double)x0, (double)y0, 0.0).color(r, g, b, a).next();
   }

   /** 通用面板：半透明纯黑圆角 + 淡投影（旧调用点保底用）。 */
   public static void panel(float x, float y, float w, float h, float radius, int argb) {
      if (w <= 0f || h <= 0f) {
         return;
      }
      if (!begin()) {
         return;
      }
      try {
         CANVAS.shadow(x, y, w, h, radius, 2);
         CANVAS.roundRect(x, y, w, h, radius, argb);
      } finally {
         CANVAS.endPreserve();
      }
   }

   /**
    * 按 Soar 样式铺一块 HUD 面板。
    *
    * @param style    STYLE_* 之一
    * @param alphaMul 0~1 的整体淡入淡出（聊天框显隐、Tab 展开用）
    */
   public static void hudPanel(int style, float x, float y, float w, float h, float alphaMul) {
      hudPanel(style, x, y, w, h, RADIUS, alphaMul);
   }

   /** 1.0.3_27：允许调用方指定圆角（热键栏 Chill 通栏要 0）。 */
   public static void hudPanel(int style, float x, float y, float w, float h, float radius, float alphaMul) {
      if (style <= STYLE_ORIGINAL || w <= 0f || h <= 0f || alphaMul <= 0.01f) {
         return;
      }
      if (!begin()) {
         return;
      }
      float a = Math.max(0f, Math.min(1f, alphaMul));
      int c1 = ClientTheme.accent1();
      int c2 = ClientTheme.accent2();
      try {
         boolean darkShadow = style == STYLE_NORMAL || style == STYLE_VANILLA
                 || style == STYLE_SHADOW || style == STYLE_DARK || style == STYLE_LIGHT;
         boolean gradientGlow = style == STYLE_GLOW || style == STYLE_VANILLA_GLOW
                 || style == STYLE_OUTLINE_GLOW;

         if (darkShadow) {
            soarShadow(x, y, w, h, radius, a);
         } else if (gradientGlow) {
            CANVAS.gradientShadow(x, y, w, h, radius, c1, c2, a);
         } else if (style == STYLE_OUTLINE) {
            // Soar 的 Outline 阴影往外扩 2px，避免盖住描边。
            soarShadow(x - 2f, y - 2f, w + 4f, h + 4f, radius + 2f, a);
         }

         if (style == STYLE_OUTLINE || style == STYLE_OUTLINE_GLOW) {
            CANVAS.gradientStrokeRoundRect(x - 1f, y - 1f, w + 2f, h + 2f, radius + 1f, 1.5f,
                    Md3Colors.alpha(c1, Math.round(255f * a)),
                    Md3Colors.alpha(c2, Math.round(255f * a)));
         }

         switch (style) {
            case STYLE_NORMAL:
            case STYLE_GLOW:
               CANVAS.gradientRoundRect(x, y, w, h, radius,
                       Md3Colors.alpha(c1, Math.round(220f * a)),
                       Md3Colors.alpha(c2, Math.round(220f * a)));
               break;
            case STYLE_VANILLA:
            case STYLE_VANILLA_GLOW:
            case STYLE_OUTLINE:
            case STYLE_OUTLINE_GLOW:
               CANVAS.roundRect(x, y, w, h, radius,
                       Md3Colors.alpha(0x000000, Math.round(100f * a)));
               break;
            case STYLE_SHADOW:
               // Soar 的 Shadow 只有投影，面板本身是透明的。
               break;
            case STYLE_DARK:
               CANVAS.roundRect(x, y, w, h, radius,
                       Md3Colors.argb(Math.round(220f * a), 20, 20, 20));
               break;
            case STYLE_LIGHT:
               CANVAS.roundRect(x, y, w, h, radius,
                       Md3Colors.argb(Math.round(220f * a), 240, 240, 240));
               break;
            default:
               break;
         }
      } finally {
         CANVAS.endPreserve();
      }
   }

   /** Soar 的 drawShadow(7)：7 层由粗到细的黑色描边，alpha 每层 +2。 */
   private static void soarShadow(float x, float y, float w, float h, float radius, float mul) {
      int alpha = 1;
      for (float f = 7f; f > 0f; f--) {
         CANVAS.strokeRoundRect(x - f / 2f, y - f / 2f, w + f, h + f, radius + 2f, f,
                 Md3Colors.argb(Math.min(255, Math.round(alpha * mul)), 0, 0, 0));
         alpha += 2;
      }
   }

   /** 任意颜色的圆角矩形（按键按下的高光等需要自己配色的场景）。 */
   public static void roundedRect(float x, float y, float w, float h, float radius, int argb) {
      if (w <= 0f || h <= 0f) {
         return;
      }
      if (!begin()) {
         return;
      }
      try {
         CANVAS.roundRect(x, y, w, h, radius, argb);
      } finally {
         CANVAS.endPreserve();
      }
   }

   private static boolean begin() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null) {
         return false;
      }
      // 1.0.4 perf：HUD 面板每帧会被聊天栏 / 计分板 / 热键栏各调一次，
      // 统一走 HudMetrics 的时间片缓存，避免每块面板都 new 一个 ScaledResolution。
      Window window = net.client.util.HudMetrics.window(mc);
      int sw = (int)window.getScaledWidth();
      int sh = (int)window.getScaledHeight();
      if (sw <= 0 || sh <= 0) {
         return false;
      }
      GlStateManager.disableDepthTest();
      CANVAS.beginPreserve(sw, sh);
      return true;
   }
}
