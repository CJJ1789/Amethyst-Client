package net.client.feature;

import java.util.ArrayList;
import java.util.List;

import net.client.ClientConfig;
import net.client.util.WorldRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

/**
 * 面包屑——Soar 的 BreadcrumbsMod 移植。
 *
 * <p>每走一小段记一个点，最多留 N 个（默认 15，可以在设置里 1–150 调）。渲染时每个点
 * 都做一个面向镜头的圆点：中心 0.7、外层 1.4 / 2.3 的淡光圈只在你靠近时才出现，
 * 所以远处看起来只是一条细细的线。</p>
 */
public final class Breadcrumbs {
   private static final List<Vec3d> PATH = new ArrayList<>();

   private Breadcrumbs() {
   }

   public static void tick() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null) {
         PATH.clear();
         return;
      }
      if (!ClientConfig.breadcrumbs) {
         PATH.clear();
         return;
      }
      // 掉落频率：和上一个点至少隔 N 格（设置里 0.1–8，默认 1.5）才记一个新点，
      // 往回走/原地小抖动不会把线糊成一团。
      // 1.0.4：最小值从 0.5 拉到 0.1，想要「一路连续拖尾」的可以调到最短。
      double spacing = ClientConfig.breadcrumbSpacing;
      if (spacing < 0.1D) {
         spacing = 0.1D;
      }
      boolean moved = mc.player.prevX != mc.player.x || mc.player.prevY != mc.player.y
            || mc.player.prevZ != mc.player.z;
      if (moved) {
         Vec3d last = PATH.isEmpty() ? null : PATH.get(PATH.size() - 1);
         if (last == null || mc.player.distanceTo(last.x, last.y, last.z) >= spacing) {
            PATH.add(new Vec3d(mc.player.x, mc.player.y, mc.player.z));
         }
      }
      while (PATH.size() > ClientConfig.breadcrumbTime) {
         PATH.remove(0);
      }
   }

   public static void render(float tickDelta) {
      if (!ClientConfig.breadcrumbs || PATH.isEmpty()) {
         return;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null) {
         return;
      }
      EntityRenderDispatcher dispatcher = mc.getEntityRenderManager();
      double camX = dispatcher.cameraX;
      double camY = dispatcher.cameraY;
      double camZ = dispatcher.cameraZ;
      float viewY = mc.getCameraEntity() == null ? 0.0F
            : mc.getCameraEntity().prevYaw + (mc.getCameraEntity().yaw - mc.getCameraEntity().prevYaw) * tickDelta;
      float viewX = mc.getCameraEntity() == null ? 0.0F
            : mc.getCameraEntity().prevPitch + (mc.getCameraEntity().pitch - mc.getCameraEntity().prevPitch) * tickDelta;
      int color = ClientConfig.breadcrumbColor;

      WorldRender.begin(true);
      try {
      int index = 0;
      for (Vec3d point : PATH) {
         index++;
         double distance = mc.player.distanceTo(point.x, point.y - 1.0D, point.z);
         int quality = (int)(distance * 4.0D + 10.0D);
         if (quality > 350) {
            quality = 350;
         }
         boolean draw = true;
         if (index % 10 != 0 && distance > 25.0D) {
            draw = false;
         }
         if (index % 3 == 0 && distance > 15.0D) {
            draw = false;
         }
         if (!draw) {
            continue;
         }

         GL11.glPushMatrix();
         GL11.glTranslated(point.x - camX, point.y - camY, point.z - camZ);
         float scale = 0.04F;
         GL11.glScalef(-scale, -scale, -scale);
         GL11.glRotated((double)(-viewY), 0.0D, 1.0D, 0.0D);
         GL11.glRotated((double)viewX, 1.0D, 0.0D, 0.0D);

         filledCircle(color, 0.7D, 100.0F / 255.0F, quality);
         if (distance < 4.0D) {
            filledCircle(color, 1.4D, 50.0F / 255.0F, quality);
         }
         if (distance < 20.0D) {
            filledCircle(color, 2.3D, 30.0F / 255.0F, quality);
         }
         GL11.glPopMatrix();
      }
      } finally {
         WorldRender.end();
      }
   }

   private static void filledCircle(int color, double radius, float alpha, int quality) {
      WorldRender.color(color, alpha);
      GL11.glBegin(6);
      int step = Math.max(1, quality);
      for (int i = 0; i <= 360 / step; i++) {
         double angle = (double)(i * step) * Math.PI / 180.0D;
         GL11.glVertex2d(Math.sin(angle) * radius, Math.cos(angle) * radius);
      }
      GL11.glEnd();
   }
}
