package net.client.feature;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.lwjgl.opengl.GL11;

/**
 * 客户端 UI 粒子——Soar 的 {@code ui/particle/ParticleEngine} 移植（星座式：小白点 + 相近点
 * 之间一条很淡的连线，鼠标附近的点会被推开）。每个界面都会画，不只是物品栏。
 *
 * <p>Soar 原版是按物理分辨率算粒子的（在 1080p 下点会显得特别大），这里改成 GUI 坐标，
 * 粒子的数量按界面尺寸折算，密度和观感保持一致。</p>
 */
public final class UiParticles {
   private static final List<Dot> DOTS = new ArrayList<>();
   private static final Random RANDOM = new Random();
   private static int width;
   private static int height;

   private UiParticles() {
   }

   public static void render(int screenWidth, int screenHeight, int mouseX, int mouseY) {
      ensure(screenWidth, screenHeight);
      update(mouseX, mouseY);

      GL11.glPushAttrib(1048575);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);

      // 连线先画，点后画，点才不会被线压暗
      GL11.glBegin(1);
      for (int i = 0; i < DOTS.size(); i++) {
         Dot a = DOTS.get(i);
         for (int j = i + 1; j < DOTS.size(); j++) {
            Dot b = DOTS.get(j);
            double dist = Math.hypot(a.x - b.x, a.y - b.y);
            if (dist < 55.0D) {
               float alpha = (float)(1.0D - dist / 55.0D) * 0.10F;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
               GL11.glVertex2d(a.x, a.y);
               GL11.glVertex2d(b.x, b.y);
            }
         }
      }
      GL11.glEnd();

      GL11.glBegin(7);
      for (Dot dot : DOTS) {
         drawDot(dot.x, dot.y, dot.size, 0.42F);
      }
      GL11.glEnd();

      GL11.glDepthMask(true);
      GL11.glPopAttrib();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static void drawDot(double x, double y, double size, float alpha) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
      GL11.glVertex2d(x - size, y - size);
      GL11.glVertex2d(x + size, y - size);
      GL11.glVertex2d(x + size, y + size);
      GL11.glVertex2d(x - size, y + size);
   }

   private static void ensure(int w, int h) {
      if (w == width && h == height) {
         return;
      }
      width = w;
      height = h;
      DOTS.clear();
      int count = Math.max(12, (w + h) / 6);
      for (int i = 0; i < count; i++) {
         DOTS.add(new Dot(
               RANDOM.nextDouble() * (double)w,
               RANDOM.nextDouble() * (double)h,
               RANDOM.nextDouble() * 0.8D + 0.4D,
               (RANDOM.nextDouble() - 0.5D) * 0.9D,
               (RANDOM.nextDouble() - 0.5D) * 0.9D));
      }
   }

   private static void update(int mouseX, int mouseY) {
      for (Dot dot : DOTS) {
         dot.x += dot.vx;
         dot.y += dot.vy;

         double dx = dot.x - (double)mouseX;
         double dy = dot.y - (double)mouseY;
         double dist = Math.hypot(dx, dy);
         if (dist < 42.0D && dist > 0.1D) {
            double push = (42.0D - dist) / 42.0D * 0.9D;
            dot.x += dx / dist * push;
            dot.y += dy / dist * push;
         }

         if (dot.x < -10.0D) {
            dot.x = (double)width + 10.0D;
         } else if (dot.x > (double)width + 10.0D) {
            dot.x = -10.0D;
         }
         if (dot.y < -10.0D) {
            dot.y = (double)height + 10.0D;
         } else if (dot.y > (double)height + 10.0D) {
            dot.y = -10.0D;
         }
      }
   }

   private static final class Dot {
      double x;
      double y;
      double size;
      double vx;
      double vy;

      Dot(double x, double y, double size, double vx, double vy) {
         this.x = x;
         this.y = y;
         this.size = size;
         this.vx = vx;
         this.vy = vy;
      }
   }
}
