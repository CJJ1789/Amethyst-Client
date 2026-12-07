package net.client.util;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.List;
import net.client.ClientConfig;
import net.client.mixin.LivingEntityRendererScaleAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public final class AfterimageRenderer {

   private AfterimageRenderer() {
   }

   public static void renderAll(List<Afterimage> list, float partialTicks) {
      if (list != null && !list.isEmpty()) {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc.world != null && mc.getCameraEntity() != null) {
            EntityRenderDispatcher dispatcher = mc.getEntityRenderManager();
            if (dispatcher != null) {
               double[] cam = cameraPos(mc, partialTicks);
               float strength = MathHelper.clamp(ClientConfig.afterimageStrength, 0.2F, 2.0F);
               int shells = Math.min(Math.max(ClientConfig.afterimageLayers, 1), 12);
               int rgb = ClientConfig.afterimageColor;
               float red = (float)(rgb >> 16 & 0xFF) / 255.0F;
               float green = (float)(rgb >> 8 & 0xFF) / 255.0F;
               float blue = (float)(rgb & 0xFF) / 255.0F;
               float core = coreOpacity(strength);

               for (Afterimage ghost : list) {
                  float alpha = ghost.getAlpha() * strength;
                  if (!(alpha <= 0.01F)) {
                     LivingEntity entity = ghost.entity;
                     if (entity != null && !entity.removed) {
                        if (!ghost.captured) {
                           ghost.captureFrom(entity);
                        }
                        EntityRenderer renderer = dispatcher.getRenderer(entity);
                        if (renderer instanceof LivingEntityRenderer) {
                           LivingEntityRenderer livingRenderer = (LivingEntityRenderer)renderer;
                           EntityModel model = livingRenderer.getModel();
                           if (model != null) {
                              try {
                                 drawGhost(ghost, entity, model, livingRenderer, cam, partialTicks, alpha, core, shells, red, green, blue);
                              } catch (Throwable var20) {
                                 ClientLog.error("单张残影渲染异常", var20);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static float coreOpacity(float strength) {
      return MathHelper.clamp(0.14F + 0.09F * strength, 0.1F, 0.4F);
   }

   /* 1.0.4 perf：每帧复用一个 double[3]，避免残影渲染循环里产生垃圾。 */
   private static final double[] CAMERA_POS = new double[3];

   private static double[] cameraPos(MinecraftClient mc, float partialTicks) {
      Entity camera = mc.getCameraEntity();
      if (camera == null) {
         CAMERA_POS[0] = 0.0;
         CAMERA_POS[1] = 0.0;
         CAMERA_POS[2] = 0.0;
         return CAMERA_POS;
      }
      CAMERA_POS[0] = camera.prevX + (camera.x - camera.prevX) * (double)partialTicks;
      CAMERA_POS[1] = camera.prevY + (camera.y - camera.prevY) * (double)partialTicks;
      CAMERA_POS[2] = camera.prevZ + (camera.z - camera.prevZ) * (double)partialTicks;
      return CAMERA_POS;
   }

   private static void placeModel(Afterimage ghost, double[] cam, float scale, LivingEntityRenderer renderer, LivingEntity entity, float partialTicks) {
      GlStateManager.translate((float)(-cam[0]), (float)(-cam[1]), (float)(-cam[2]));
      GlStateManager.translate(ghost.x, ghost.y, ghost.z);
      GlStateManager.rotate(180.0F - ghost.bodyYaw, 0.0F, 1.0F, 0.0F);
      GlStateManager.scale(-1.0F, -1.0F, 1.0F);
      ((LivingEntityRendererScaleAccessor)renderer).client$scale(entity, partialTicks);
      GlStateManager.translate(0.0F, -1.5078125F, 0.0F);
      if (scale != 1.0F) {
         GlStateManager.scale(scale, scale, scale);
      }
   }

   private static void drawGhost(
      Afterimage ghost,
      LivingEntity entity,
      EntityModel model,
      LivingEntityRenderer renderer,
      double[] cam,
      float partialTicks,
      float alpha,
      float core,
      int shells,
      float red,
      float green,
      float blue
   ) {
      float headYaw = ghost.headYaw - ghost.bodyYaw;
      float pitch = ghost.pitch;
      float savedSwing = model.handSwingProgress;
      boolean savedRiding = model.riding;
      boolean savedChild = model.child;
      boolean isBiped = model instanceof BiPedModel;
      boolean savedSneaking = false;
      boolean savedAiming = false;
      model.handSwingProgress = ghost.swingProgress;
      model.riding = ghost.riding;
      model.child = ghost.child;
      if (isBiped) {
         BiPedModel biped = (BiPedModel)model;
         savedSneaking = biped.sneaking;
         savedAiming = biped.aiming;
         biped.sneaking = ghost.sneaking;
         biped.aiming = false;
      }

      AfterimageRenderer.GlStateSnapshot state = AfterimageRenderer.GlStateSnapshot.capture();
      GlStateManager.pushMatrix();

      try {
         setupGhostState();
         GlStateManager.pushMatrix();
         placeModel(ghost, cam, 1.0F, renderer, entity, partialTicks);
         GlStateManager.depthMask(true);
         GlStateManager.enableCull();
         GlStateManager.cullFace(1029);
         GlStateManager.color(red, green, blue, alpha * core);
         drawModel(model, entity, ghost, headYaw, pitch);
         GlStateManager.popMatrix();

         for (int i = 0; i < shells; i++) {
            GlStateManager.pushMatrix();
            placeModel(ghost, cam, 1.0F + 0.055F * (float)(i + 1), renderer, entity, partialTicks);
            GlStateManager.depthMask(false);
            GlStateManager.enableCull();
            GlStateManager.cullFace(1028);
            float layerAlpha = alpha * core * (float)Math.pow(0.72F, (double)(i + 1));
            GlStateManager.color(red, green, blue, layerAlpha);
            drawModel(model, entity, ghost, headYaw, pitch);
            GlStateManager.popMatrix();
         }
      } finally {
         GlStateManager.popMatrix();
         state.restore();
         model.handSwingProgress = savedSwing;
         model.riding = savedRiding;
         model.child = savedChild;
         if (isBiped) {
            BiPedModel biped = (BiPedModel)model;
            biped.sneaking = savedSneaking;
            biped.aiming = savedAiming;
         }
      }
   }

   private static void drawModel(EntityModel model, LivingEntity entity, Afterimage ghost, float headYaw, float pitch) {
      model.render(entity, ghost.limbSwing, ghost.limbSwingAmount, ghost.ticksAlive, headYaw, pitch, 0.0625F);
   }

   private static void setupGhostState() {
      GlStateManager.disableTexture();
      GlStateManager.disableLighting();
      GlStateManager.disableAlphaTest();
      GlStateManager.disableColorMaterial();
      GlStateManager.disableColorLogic();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.enableDepthTest();
      GlStateManager.depthFunc(515);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   /**
    * 1.0.4 perf：GL 状态快照改成「复用同一个实例 + 复用直接缓冲区」。
    *
    * <p>旧实现每渲染一张残影就 {@code allocateDirect(16)} 两次，再 new 一个
    * boolean[4]、一个 float[4] 和一个快照对象。allocateDirect 在 Android 上要走
    * 到 VM 的直接内存分配，代价远高于普通小对象，而残影是逐帧、逐实体调用的，
    * 这些垃圾全部压在渲染线程上。快照只在单次 drawGhost 内有效、不会嵌套，
    * 所以用一个静态实例 + 两个静态缓冲区即可，语义完全一致。</p>
    */
   private static final class GlStateSnapshot {
      private static final java.nio.ByteBuffer MASK_BUFFER = java.nio.ByteBuffer.allocateDirect(16);
      private static final java.nio.FloatBuffer COLOR_BUFFER =
            java.nio.ByteBuffer.allocateDirect(16).asFloatBuffer();
      private static final GlStateSnapshot INSTANCE = new GlStateSnapshot();

      private boolean texture;
      private boolean lighting;
      private boolean alphaTest;
      private boolean colorMaterial;
      private boolean blend;
      private boolean cull;
      private boolean depthTest;
      private int depthFunc;
      private int blendSrc;
      private int blendDst;
      private int cullFace;
      private boolean depthMask;
      private final boolean[] colorMask = new boolean[4];
      private boolean colorLogic;
      private int shadeModel;
      private final float[] currentColor = new float[]{1.0F, 1.0F, 1.0F, 1.0F};

      private GlStateSnapshot() {
      }

      static GlStateSnapshot capture() {
         GlStateSnapshot s = INSTANCE;
         MASK_BUFFER.clear();
         GL11.glGetBoolean(3107, MASK_BUFFER);
         for (int i = 0; i < 4; i++) {
            s.colorMask[i] = MASK_BUFFER.get(i) != 0;
         }

         COLOR_BUFFER.clear();
         GL11.glGetFloat(2816, COLOR_BUFFER);
         for (int i = 0; i < 4; i++) {
            s.currentColor[i] = COLOR_BUFFER.get(i);
         }

         s.texture = GL11.glIsEnabled(3553);
         s.lighting = GL11.glIsEnabled(2896);
         s.alphaTest = GL11.glIsEnabled(3008);
         s.colorMaterial = GL11.glIsEnabled(2903);
         s.blend = GL11.glIsEnabled(3042);
         s.cull = GL11.glIsEnabled(2884);
         s.depthTest = GL11.glIsEnabled(2929);
         s.depthFunc = GL11.glGetInteger(2932);
         s.blendSrc = GL11.glGetInteger(3041);
         s.blendDst = GL11.glGetInteger(3040);
         s.cullFace = GL11.glGetInteger(2885);
         s.depthMask = GL11.glGetBoolean(2930);
         s.colorLogic = GL11.glIsEnabled(3058);
         s.shadeModel = GL11.glGetInteger(2820);
         return s;
      }

      void restore() {
         GlStateManager.colorMask(this.colorMask[0], this.colorMask[1], this.colorMask[2], this.colorMask[3]);
         GlStateManager.depthMask(this.depthMask);
         GlStateManager.depthFunc(this.depthFunc);
         GlStateManager.cullFace(this.cullFace);
         GlStateManager.blendFunc(this.blendSrc, this.blendDst);
         if (this.texture) {
            GlStateManager.enableTexture();
         } else {
            GlStateManager.disableTexture();
         }

         if (this.lighting) {
            GlStateManager.enableLighting();
         } else {
            GlStateManager.disableLighting();
         }

         if (this.alphaTest) {
            GlStateManager.enableAlphaTest();
         } else {
            GlStateManager.disableAlphaTest();
         }

         if (this.colorMaterial) {
            GlStateManager.enableColorMaterial();
         } else {
            GlStateManager.disableColorMaterial();
         }

         if (this.blend) {
            GlStateManager.enableBlend();
         } else {
            GlStateManager.disableBlend();
         }

         if (this.cull) {
            GlStateManager.enableCull();
         } else {
            GlStateManager.disableCull();
         }

         if (this.depthTest) {
            GlStateManager.enableDepthTest();
         } else {
            GlStateManager.disableDepthTest();
         }

         if (this.colorLogic) {
            GlStateManager.enableColorLogic();
         } else {
            GlStateManager.disableColorLogic();
         }
         GlStateManager.shadeModel(this.shadeModel);
         GlStateManager.color(this.currentColor[0], this.currentColor[1], this.currentColor[2], this.currentColor[3]);
      }
   }
}
