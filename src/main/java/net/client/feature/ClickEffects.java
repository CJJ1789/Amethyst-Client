package net.client.feature;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.client.ClientConfig;
import net.client.ui.SoarAccents;
import org.lwjgl.opengl.GL11;

/**
 * 点击特效——Soar 的 {@code ClickEffectMod} 移植。
 *
 * <p>每次在任意界面按下鼠标，就在点击处扩散一圈主题色圆环：650ms 内半径从 0 涨到 8px、
 * 透明度从 255 降到 0，缓动沿用 Soar 的 {@code EaseBackIn(650, 1, 0)}（即 {@code 1-(1-t)^3}）。
 * Soar 用 NanoVG 的 2px 描边画弧；这里没有 NanoVG，用内外两道半径的三角带拼出等宽的圆环，
 * 在 GL4ES 上也比线宽描边稳。</p>
 */
public final class ClickEffects {
   private static final long LIFE_MS = 650L;
   // 1.0.3_10：原来 8px/2px 在手机小屏上几乎看不见，稍微放大一点，肉眼能看出扩散。
   private static final float MAX_RADIUS = 14.0F;
   private static final float THICKNESS = 2.6F;
   private static final int MAX_EFFECTS = 24;

   private static final List<Effect> EFFECTS = new ArrayList<>();

   private ClickEffects() {
   }

   /** 由 MinecraftClient.runTick 在 Screen.handleMouse() 之前调用（GUI 坐标）。 */
   public static void add(int mouseX, int mouseY) {
      if (!ClientConfig.clickEffect) {
         return;
      }
      if (EFFECTS.size() >= MAX_EFFECTS) {
         EFFECTS.remove(0);
      }
      EFFECTS.add(new Effect(mouseX, mouseY, System.currentTimeMillis()));
   }

   public static void reset() {
      EFFECTS.clear();
   }

   public static void render(int screenWidth, int screenHeight) {
      if (EFFECTS.isEmpty()) {
         return;
      }
      long now = System.currentTimeMillis();
      Iterator<Effect> it = EFFECTS.iterator();
      while (it.hasNext()) {
         if (now - it.next().start >= LIFE_MS) {
            it.remove();
         }
      }
      if (EFFECTS.isEmpty()) {
         return;
      }

      int color1 = ClientConfig.themeColor;
      int color2 = ClientConfig.themeColor;
      if (ClientConfig.gradientTheme) {
         SoarAccents.Accent accent = SoarAccents.get(ClientConfig.gradientPreset);
         color1 = accent.color1;
         color2 = accent.color2;
      }

      GL11.glPushAttrib(1048575);
      GL11.glEnable(GL11.GL_BLEND);
      GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GL11.glDisable(GL11.GL_TEXTURE_2D);
      GL11.glDisable(GL11.GL_LIGHTING);
      GL11.glDisable(GL11.GL_CULL_FACE);
      GL11.glDisable(GL11.GL_ALPHA_TEST);
      GL11.glDisable(GL11.GL_DEPTH_TEST);
      GL11.glDepthMask(false);
      GL11.glShadeModel(GL11.GL_SMOOTH);
      try {
         for (Effect effect : EFFECTS) {
            float t = (float)(now - effect.start) / (float)LIFE_MS;
            if (t < 0.0F) {
               t = 0.0F;
            }
            if (t > 1.0F) {
               t = 1.0F;
            }
            float eased = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
            float alpha = (255.0F - eased * 255.0F) / 255.0F;
            if (alpha <= 0.0F) {
               continue;
            }
            float radius = eased * MAX_RADIUS;
            float inner = Math.max(0.0F, radius - THICKNESS);
            float outer = radius;

            // 1.0.3_28：点击圆环跟着渐变走——外扩时从 color1 过渡到 color2。
            float r = lerp(color1 >> 16 & 0xFF, color2 >> 16 & 0xFF, t) / 255.0F;
            float g = lerp(color1 >> 8 & 0xFF, color2 >> 8 & 0xFF, t) / 255.0F;
            float b = lerp(color1 & 0xFF, color2 & 0xFF, t) / 255.0F;
            GL11.glColor4f(r, g, b, alpha);
            GL11.glBegin(GL11.GL_TRIANGLE_STRIP);
            for (int i = 0; i <= 360; i += 6) {
               double rad = Math.toRadians(i);
               float cos = (float)Math.cos(rad);
               float sin = (float)Math.sin(rad);
               GL11.glVertex2f(effect.x + cos * inner, effect.y + sin * inner);
               GL11.glVertex2f(effect.x + cos * outer, effect.y + sin * outer);
            }
            GL11.glEnd();
         }
      } finally {
         GL11.glDepthMask(true);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopAttrib();
      }
   }

   private static float lerp(int a, int b, float t) {
      return (float)a + ((float)b - (float)a) * t;
   }

   private static final class Effect {
      final float x;
      final float y;
      final long start;

      Effect(float x, float y, long start) {
         this.x = x;
         this.y = y;
         this.start = start;
      }
   }
}
