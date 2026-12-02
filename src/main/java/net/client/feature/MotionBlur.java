package net.client.feature;

import java.util.List;

import com.amethyst.blur.Blur;
import com.amethyst.blur.mixin.PostProcessShaderAccessor;
import com.amethyst.blur.mixin.ShaderEffectAccessor;
import com.mojang.blaze3d.platform.GlStateManager;

import net.client.ClientConfig;
import net.client.util.ClientLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.JsonGlProgram;
import net.minecraft.client.gl.PostProcessShader;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

/**
 * 动态模糊——Soar 的 MotionBlurMod 原样移植（把 Amethyst 原来那套帧反馈实现整个换掉）。
 *
 * <p>Soar 只有两种模式：</p>
 * <ul>
 *    <li><b>着色器</b>：{@code motion_blur.json} 是两趟——先把当前帧和上一帧按
 *        {@code BlurFactor} 混合到 swap，再把 swap 写回 main 和 previous。
 *        BlurFactor 就是强度：0.1 很淡、0.9 几乎拖住不动。</li>
 *    <li><b>累积缓冲</b>：固定管线的 {@code glAccum}，ACCUM(amount) + LOAD(1-amount) + RETURN。
 *        这套在 GLES / 某些转译层会报 1282（GL_INVALID_OPERATION），Soar 每秒查一次错误，
 *        一旦不支持就把整个功能关掉——这里保持同样行为。</li>
 * </ul>
 */
public final class MotionBlur {
   public static final int TYPE_ACCUM = 0;
   public static final int TYPE_SHADER = 1;

   private static final Identifier SHADER = new Identifier("minecraft:shaders/post/motion_blur.json");

   private static ShaderEffect group;
   private static float groupBlur = -1.0F;
   private static int prevWidth;
   private static int prevHeight;
   private static boolean failed;
   private static long lastCheck;
   private static long lastAttempt;

   private MotionBlur() {
   }

   /** 每帧在世界渲染结束后调用（对应 Soar 的 EventShader）。 */
   public static void applyShader(float tickDelta) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (failed || mc.world == null || !ClientConfig.motionBlur) {
         return;
      }
      if (ClientConfig.blurStyle != TYPE_SHADER) {
         return;
      }
      // Soar 用的是 displayWidth/displayHeight（物理像素），这里必须一致：
      // 传 GUI 缩放后的 mc.width/height 会让 swap/previous 只有屏幕的 1/scale，
      // 采样和回写都对不上整帧。
      int w = mc.getFramebuffer().textureWidth;
      int h = mc.getFramebuffer().textureHeight;

      if (group == null || prevWidth != w || prevHeight != h) {
         if (group == null && System.currentTimeMillis() - lastAttempt < 2000L) {
            return;
         }
         lastAttempt = System.currentTimeMillis();
         prevWidth = w;
         prevHeight = h;
         try {
            Blur.ensureResourcePack(mc);
            group = new ShaderEffect(mc.getTextureManager(), mc.getResourceManager(),
                  mc.getFramebuffer(), SHADER);
            group.setupDimensions(w, h);
            groupBlur = -1.0F;
         } catch (Throwable t) {
            // 虚拟资源包要等一次 reloadResources 才会进 ResourceManager；加载失败先别判死刑，
            // 每 2 秒重试一次（成功前不会刷屏）。
            group = null;
            ClientLog.warn("动态模糊：着色器加载失败，稍后重试", t);
            return;
         }
      }

      if (group == null) {
         return;
      }
      float amount = ClientConfig.blurAmount;
      if (groupBlur != amount) {
         groupBlur = amount;
         List<PostProcessShader> passes = ((ShaderEffectAccessor)group).blur$getPasses();
         for (PostProcessShader pass : passes) {
            JsonGlProgram program = ((PostProcessShaderAccessor)pass).blur$getProgram();
            GlUniform factor = program.getUniformByName("BlurFactor");
            if (factor != null) {
               factor.set(amount);
            }
         }
      }

      GlStateManager.matrixMode(5890);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      try {
         group.render(tickDelta);
      } catch (Throwable t) {
         // 设备不支持这条着色器链时不要让每一帧都抛异常：直接关掉并落盘。
         ClientConfig.motionBlur = false;
         ClientConfig.saveSoon();
         group = null;
         failed = true;
         ClientLog.warn("动态模糊：着色器渲染失败，已自动关闭", t);
      } finally {
         GlStateManager.popMatrix();
      }
   }

   /** 每帧 swap buffer 前调用（对应 Soar 的 EventUpdateDisplay）。 */
   public static void applyAccum() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!ClientConfig.motionBlur || ClientConfig.blurStyle != TYPE_ACCUM || mc.player == null) {
         return;
      }
      if (group != null) {
         group = null;
         groupBlur = -1.0F;
      }
      float amount = ClientConfig.blurAmount;
      // 和 Soar 完全一致：GL_MULT 先把累积缓冲乘 amount（保留上帧残影），
      // GL_ACCUM 把当前帧按 (1-amount) 叠上去，GL_RETURN 写回颜色缓冲。
      GL11.glAccum(259, amount);        // GL_MULT
      GL11.glAccum(256, 1.0F - amount); // GL_ACCUM
      GL11.glAccum(258, 1.0F);          // GL_RETURN

      long now = System.currentTimeMillis();
      if (lastCheck + 1000L < now) {
         lastCheck = now;
         int error = GL11.glGetError();
         if (error == 1282) {
            ClientConfig.motionBlur = false;
            ClientConfig.saveSoon();
            ClientLog.warn("动态模糊：当前环境不支持累积缓冲（GL_INVALID_OPERATION），已自动关闭");
         }
      }
   }
}
