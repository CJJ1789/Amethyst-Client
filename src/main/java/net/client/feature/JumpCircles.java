package net.client.feature;

import java.util.ArrayList;
import java.util.List;

import net.client.ClientConfig;
import net.client.util.WorldRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import org.lwjgl.opengl.GL11;

/**
 * 跳跃圆环——Soar 的 JumpCircleMod 移植。
 *
 * <p>起跳时记一个标记，落地那一下在脚下生成一圈圆环：20 tick 内从脚底向外撑开
 * （半径 0.7 格，内外两圈 alpha 0.6/0.2 的渐变带），然后消失。</p>
 *
 * <p>1.0.4：回放录制看不到圆环。回放只重放服务端数据包，玩家的 {@code jump()} 从来不会被
 * 调用，靠按键事件开辟的「起跳」标记永远是空的。这里除了保留按键信号，还从运动数据本身
 * 判定起跳（离地后高度涨过 0.4 格 = 跳起来了），所以回放导出时圆环能正常重建。</p>
 */
public final class JumpCircles {
   /** 一次普通跳跃最高约 1.25 格；留一点余量给跳跃提升。 */
   private static final double JUMP_RISE = 0.4D;
   /** 普通跳跃滞空约 12~14 tick，超过这个数基本是飞行/掉下去，不算跳跃。 */
   private static final int MAX_AIR_TICKS = 30;

   private static final List<Circle> CIRCLES = new ArrayList<>();
   private static boolean jumping;
   private static boolean wasOnGround;
   private static double takeoffY;
   private static int airTicks;

   private JumpCircles() {
   }

   /** 由 PlayerEntity.jump() 注入调用：真人操作时按键即视为起跳。 */
   public static void onJump() {
      jumping = true;
   }

   public static void reset() {
      CIRCLES.clear();
      jumping = false;
      wasOnGround = false;
      takeoffY = 0.0D;
      airTicks = 0;
   }

   public static void tick() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null) {
         reset();
         return;
      }
      boolean onGround = mc.player.onGround;
      if (onGround) {
         if (jumping && airTicks <= MAX_AIR_TICKS) {
            CIRCLES.add(new Circle(mc.player.x, mc.player.y, mc.player.z));
         }
         jumping = false;
         airTicks = 0;
         takeoffY = mc.player.y;
      } else {
         if (wasOnGround) {
            takeoffY = mc.player.y;
            airTicks = 0;
         }
         airTicks++;
         // 回放的位移来自数据包，vertical velocity 不一定被写回，优先用高度差判定；
         // 实时游戏里 velocityY 也是可靠的第二个信号。
         if (mc.player.y - takeoffY > JUMP_RISE || mc.player.velocityY > 0.05D) {
            jumping = true;
         }
      }
      wasOnGround = onGround;
      CIRCLES.removeIf(Circle::update);
   }

   public static void render(float tickDelta) {
      if (!ClientConfig.jumpCircle || CIRCLES.isEmpty()) {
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
      // 1.0.3_10：改成独立的可配置颜色，不再跟客户端主题色绑定。
      int color = ClientConfig.jumpCircleColor;

      WorldRender.begin(false);
      try {
         for (Circle circle : CIRCLES) {
            double progress = circle.getAnimation(tickDelta);
            double radius = createAnimation(1.0D - progress) * 0.7D;
            GL11.glBegin(GL11.GL_QUAD_STRIP);
            for (int i = 0; i <= 360; i += 5) {
               double x = Math.cos(Math.toRadians((double)i)) * radius;
               double z = Math.sin(Math.toRadians((double)i)) * radius;
               WorldRender.color(color, (float)(0.6D * progress));
               GL11.glVertex3d(circle.x - camX + x, circle.y - camY + 0.2D, circle.z - camZ + z);
               WorldRender.color(color, (float)(0.2D * progress));
               GL11.glVertex3d(circle.x - camX + x * 1.4D, circle.y - camY + 0.2D, circle.z - camZ + z * 1.4D);
            }
            GL11.glEnd();
         }
      } finally {
         WorldRender.end();
      }
   }

   /** Soar 的缓动：sqrt(1 - (v-1)^2)，前半段冲得快，后半段贴着外圈收尾。 */
   private static double createAnimation(double value) {
      return Math.sqrt(1.0D - Math.pow(value - 1.0D, 2.0D));
   }

   private static final class Circle {
      final double x;
      final double y;
      final double z;
      int tick = 20;
      int prevTick = 20;

      Circle(double x, double y, double z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      double getAnimation(float partialTicks) {
         return ((float)this.prevTick + (float)(this.tick - this.prevTick) * partialTicks) / 20.0F;
      }

      boolean update() {
         this.prevTick = this.tick;
         return this.tick-- <= 0;
      }
   }
}
