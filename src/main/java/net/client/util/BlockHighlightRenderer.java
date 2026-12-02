package net.client.util;

import net.client.ClientConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import org.lwjgl.opengl.GL11;

/**
 * 方块覆盖（Block Overlay）——替换 Amethyst 原来那套「实心填充 + 12 条描边」，直接换成
 * Soar 的实现：
 *
 * <ul>
 *    <li>填充 / 描边的透明度分开调（Soar 的 fillAlpha / outlineAlpha，默认都只有 15%，很克制）；</li>
 *    <li>描边线宽可调（默认 4）；</li>
 *    <li>可选的滑入动画：准星换方块时包围盒以 24 的速度补间过去，而不是瞬移；</li>
 *    <li>可选的「穿透」：关掉深度测试，隔着墙也能看见高亮。</li>
 * </ul>
 *
 * <p>Soar 的滑入只对 6 个坐标分量各跑一条 SimpleAnimation，这里用同样的 {@link Anim}
 * 逐分量收敛；最终包围盒再向外扩 0.01，避免和方块表面 z-fighting。</p>
 */
public final class BlockHighlightRenderer {
   private static final Anim[] CORNERS = new Anim[]{
         new Anim(), new Anim(), new Anim(), new Anim(), new Anim(), new Anim()
   };
   private static Box currentBox;
   private static Box slideBox;

   private BlockHighlightRenderer() {
   }

   public static void render(BlockHitResult hit, float tickDelta) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world == null || mc.player == null || hit == null || hit.getBlockPos() == null) {
         return;
      }

      BlockPos pos = hit.getBlockPos();
      BlockState state = mc.world.getBlockState(pos);
      Block block = state.getBlock();
      String name = block.getTranslationKey();
      if (name == null || name.endsWith("air") || name.endsWith("air.void")) {
         return;
      }

      Entity cam = mc.getCameraEntity();
      if (cam == null) {
         cam = mc.player;
      }
      double cx = cam.prevX + (cam.x - cam.prevX) * (double)tickDelta;
      double cy = cam.prevY + (cam.y - cam.prevY) * (double)tickDelta;
      double cz = cam.prevZ + (cam.z - cam.prevZ) * (double)tickDelta;

      Box sel;
      try {
         sel = block.getSelectionBox(mc.world, pos);
      } catch (Exception e) {
         sel = new Box((double)pos.getX(), (double)pos.getY(), (double)pos.getZ(),
               (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)(pos.getZ() + 1));
      }
      if (sel == null) {
         return;
      }

      Box box = sel;
      if (ClientConfig.hlAnim) {
         if (!sel.equals(currentBox)) {
            slideBox = currentBox;
            currentBox = sel;
         }
         if (slideBox != null) {
            CORNERS[0].set((float)sel.minX, 24.0D);
            CORNERS[1].set((float)sel.minY, 24.0D);
            CORNERS[2].set((float)sel.minZ, 24.0D);
            CORNERS[3].set((float)sel.maxX, 24.0D);
            CORNERS[4].set((float)sel.maxY, 24.0D);
            CORNERS[5].set((float)sel.maxZ, 24.0D);
            box = new Box(
                  (double)CORNERS[0].get() - 0.01D,
                  (double)CORNERS[1].get() - 0.01D,
                  (double)CORNERS[2].get() - 0.01D,
                  (double)CORNERS[3].get() + 0.01D,
                  (double)CORNERS[4].get() + 0.01D,
                  (double)CORNERS[5].get() + 0.01D);
         } else {
            box = sel.expand(0.002D, 0.002D, 0.002D);
         }
      } else {
         box = sel.expand(0.002D, 0.002D, 0.002D);
      }

      double x1 = box.minX - cx;
      double y1 = box.minY - cy;
      double z1 = box.minZ - cz;
      double x2 = box.maxX - cx;
      double y2 = box.maxY - cy;
      double z2 = box.maxZ - cz;

      int fill = ClientConfig.highlightFill;
      int line = ClientConfig.highlightOutline;

      GL11.glPushAttrib(1048575);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      if (ClientConfig.hlDepth) {
         GL11.glDisable(2929);
      } else {
         GL11.glEnable(2929);
      }
      GL11.glDepthMask(false);

      if (ClientConfig.hlFillAlpha > 0.0F) {
         renderVolumeFill(x1, y1, z1, x2, y2, z2, red(fill), green(fill), blue(fill),
               ClientConfig.hlFillAlpha * alpha(fill));
      }
      if (ClientConfig.hlOutlineAlpha > 0.0F) {
         renderOutline(x1, y1, z1, x2, y2, z2, red(line), green(line), blue(line),
               ClientConfig.hlOutlineAlpha * alpha(line), ClientConfig.hlWidth);
      }

      GL11.glDepthMask(true);
      GL11.glPopAttrib();
   }

   /** 描边颜色本身也带 alpha，这里再乘一层滑杆，保持和颜色面板一致的观感。 */
   private static void renderVolumeFill(double x1, double y1, double z1, double x2, double y2, double z2,
         float r, float g, float b, float a) {
      Tessellator tess = Tessellator.getInstance();
      BufferBuilder buf = tess.getBuffer();
      int ri = (int)(r * 255.0F);
      int gi = (int)(g * 255.0F);
      int bi = (int)(b * 255.0F);
      int ai = (int)(a * 255.0F);
      buf.begin(7, VertexFormats.POSITION_COLOR);
      quad(buf, ri, gi, bi, ai, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
      quad(buf, ri, gi, bi, ai, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
      quad(buf, ri, gi, bi, ai, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
      quad(buf, ri, gi, bi, ai, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
      quad(buf, ri, gi, bi, ai, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
      quad(buf, ri, gi, bi, ai, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
      tess.draw();
   }

   private static void quad(BufferBuilder buf, int r, int g, int b, int a,
         double x1, double y1, double z1, double x2, double y2, double z2,
         double x3, double y3, double z3, double x4, double y4, double z4) {
      buf.vertex(x1, y1, z1).color(r, g, b, a).next();
      buf.vertex(x2, y2, z2).color(r, g, b, a).next();
      buf.vertex(x3, y3, z3).color(r, g, b, a).next();
      buf.vertex(x4, y4, z4).color(r, g, b, a).next();
   }

   private static void renderOutline(double x1, double y1, double z1, double x2, double y2, double z2,
         float r, float g, float b, float a, float width) {
      GL11.glEnable(2848);
      GL11.glHint(3154, 4354);
      GL11.glLineWidth(width);
      Tessellator tess = Tessellator.getInstance();
      BufferBuilder buf = tess.getBuffer();
      int ri = (int)(r * 255.0F);
      int gi = (int)(g * 255.0F);
      int bi = (int)(b * 255.0F);
      int ai = (int)(a * 255.0F);
      buf.begin(1, VertexFormats.POSITION_COLOR);
      edge(buf, ri, gi, bi, ai, x1, y1, z1, x2, y1, z1);
      edge(buf, ri, gi, bi, ai, x2, y1, z1, x2, y1, z2);
      edge(buf, ri, gi, bi, ai, x2, y1, z2, x1, y1, z2);
      edge(buf, ri, gi, bi, ai, x1, y1, z2, x1, y1, z1);
      edge(buf, ri, gi, bi, ai, x1, y2, z1, x2, y2, z1);
      edge(buf, ri, gi, bi, ai, x2, y2, z1, x2, y2, z2);
      edge(buf, ri, gi, bi, ai, x2, y2, z2, x1, y2, z2);
      edge(buf, ri, gi, bi, ai, x1, y2, z2, x1, y2, z1);
      edge(buf, ri, gi, bi, ai, x1, y1, z1, x1, y2, z1);
      edge(buf, ri, gi, bi, ai, x2, y1, z1, x2, y2, z1);
      edge(buf, ri, gi, bi, ai, x2, y1, z2, x2, y2, z2);
      edge(buf, ri, gi, bi, ai, x1, y1, z2, x1, y2, z2);
      tess.draw();
      GL11.glLineWidth(1.0F);
      GL11.glDisable(2848);
   }

   private static void edge(BufferBuilder buf, int r, int g, int b, int a,
         double x1, double y1, double z1, double x2, double y2, double z2) {
      buf.vertex(x1, y1, z1).color(r, g, b, a).next();
      buf.vertex(x2, y2, z2).color(r, g, b, a).next();
   }

   private static float red(int argb) {
      return (float)(argb >> 16 & 0xFF) / 255.0F;
   }

   private static float green(int argb) {
      return (float)(argb >> 8 & 0xFF) / 255.0F;
   }

   private static float blue(int argb) {
      return (float)(argb & 0xFF) / 255.0F;
   }

   private static float alpha(int argb) {
      return (float)(argb >>> 24 & 0xFF) / 255.0F;
   }
}
