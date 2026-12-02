package net.client.util;

import com.mojang.blaze3d.platform.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

/**
 * 世界空间叠加层（面包屑 / 跳跃圆环 / 攻击范围圈）共用的 GL 状态开关。
 *
 * <p>原来用 {@code glPushAttrib(ALL)} 一把梭，桌面 GL 没问题，但手机上的 GL4ES /
 * GLES 转译层经常不支持 pushAttrib，状态会漏回去甚至整段画不出来。这里改成
 * 逐个记下用到的开关，结束时按原值还原。</p>
 *
 * <p>1.0.4 修正（跳跃圆环和面包屑同时开启时圆环变黑）：
 * <ol>
 *   <li>旧代码把 {@code glGetInteger(3042)}（3042 是 GL_BLEND 这个 cap，返回的是开关状态 0/1）
 *       当成「混合目标因子」保存，再用 {@code glBlendFunc} 原样还原，等于把混合目标改成
 *       GL_ZERO / GL_ONE，整屏叠加层从此按错误公式混合；而 GlStateManager 的缓存还停在
 *       (SRC_ALPHA, ONE_MINUS_SRC_ALPHA)，后面再调 {@code blendFunc} 就会被缓存直接跳过。
 *       面包屑先画、圆环后画，于是「只有两个一起开时圆环发黑」。</li>
 *   <li>状态读写混用「原始 glIsEnabled」和「GlStateManager（带缓存、值相同就不下发）」，
 *       缓存和真实状态一旦错位，光照 / 雾 / 着色模式就会漏进下一个功能。现在统一用
 *       「先原始 GL 设到目标值，再调同名的 GlStateManager 方法」的写法，两个方向都能对齐。</li>
 *   <li>补上雾、颜色材质、深度写入的收放，叠加层不再受世界渲染遗留的雾色影响。</li>
 * </ol>
 */
public final class WorldRender {
   // 32969/32970/32971/32972 = GL_BLEND_SRC_RGB / DST_RGB / SRC_ALPHA / DST_ALPHA
   private static final int BLEND_SRC_RGB = 32969;
   private static final int BLEND_DST_RGB = 32970;
   private static final int BLEND_SRC_ALPHA = 32971;
   private static final int BLEND_DST_ALPHA = 32972;

   private static boolean prevTexture;
   private static boolean prevBlend;
   private static boolean prevDepth;
   private static boolean prevCull;
   private static boolean prevLighting;
   private static boolean prevAlpha;
   private static boolean prevLineSmooth;
   private static boolean prevFog;
   private static boolean prevColorMaterial;
   private static boolean prevDepthMask;
   private static int prevShade;
   private static final int[] prevBlendFunc = new int[4];

   private WorldRender() {
   }

   public static void begin(boolean throughWalls) {
      prevTexture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
      prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
      prevDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
      prevCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
      prevLighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
      prevAlpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
      prevFog = GL11.glIsEnabled(GL11.GL_FOG);
      prevColorMaterial = GL11.glIsEnabled(GL11.GL_COLOR_MATERIAL);
      prevLineSmooth = GL11.glIsEnabled(GL11.GL_LINE_SMOOTH);
      prevDepthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
      prevShade = GL11.glGetInteger(GL11.GL_SHADE_MODEL);
      prevBlendFunc[0] = GL11.glGetInteger(BLEND_SRC_RGB);
      prevBlendFunc[1] = GL11.glGetInteger(BLEND_DST_RGB);
      prevBlendFunc[2] = GL11.glGetInteger(BLEND_SRC_ALPHA);
      prevBlendFunc[3] = GL11.glGetInteger(BLEND_DST_ALPHA);

      setBlend(true);
      setBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA,
            GL11.GL_ONE, GL11.GL_ZERO);
      setTexture(false);
      setCull(false);
      setLighting(false);
      setAlphaTest(false);
      setFog(false);
      setColorMaterial(false);
      GL11.glEnable(2848); // GL_LINE_SMOOTH
      GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
      setDepthMask(false);
      setDepthTest(!throughWalls);
      setShadeModel(GL11.GL_SMOOTH);
      setColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void end() {
      setShadeModel(prevShade);
      setDepthMask(prevDepthMask);
      setDepthTest(prevDepth);
      if (prevLineSmooth) {
         GL11.glEnable(2848);
      } else {
         GL11.glDisable(2848);
      }
      setBlendFunc(prevBlendFunc[0], prevBlendFunc[1], prevBlendFunc[2], prevBlendFunc[3]);
      setAlphaTest(prevAlpha);
      setLighting(prevLighting);
      setFog(prevFog);
      setColorMaterial(prevColorMaterial);
      setCull(prevCull);
      setTexture(prevTexture);
      setBlend(prevBlend);
      setColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   /** 顶点色：直接下发到真实 GL，再同步 GlStateManager 的缓存值。 */
   public static void color(int argb, float alphaScale) {
      float a = (float)(argb >>> 24 & 0xFF) / 255.0F * alphaScale;
      float r = (float)(argb >> 16 & 0xFF) / 255.0F;
      float g = (float)(argb >> 8 & 0xFF) / 255.0F;
      float b = (float)(argb & 0xFF) / 255.0F;
      setColor(r, g, b, a);
   }

   public static void colorRaw(float r, float g, float b, float a) {
      setColor(r, g, b, a);
   }

   /* ------------------------------------------------------------------ */
   /* 状态设置：先原始 GL，再交给 GlStateManager 同步缓存                 */
   /* ------------------------------------------------------------------ */

   private static void setColor(float r, float g, float b, float a) {
      GL11.glColor4f(r, g, b, a);
      GlStateManager.color(r, g, b, a);
   }

   private static void setTexture(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_TEXTURE_2D);
         GlStateManager.enableTexture();
      } else {
         GL11.glDisable(GL11.GL_TEXTURE_2D);
         GlStateManager.disableTexture();
      }
   }

   private static void setBlend(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_BLEND);
         GlStateManager.enableBlend();
      } else {
         GL11.glDisable(GL11.GL_BLEND);
         GlStateManager.disableBlend();
      }
   }

   private static void setBlendFunc(int srcRgb, int dstRgb, int srcAlpha, int dstAlpha) {
      GL14.glBlendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
      GlStateManager.blendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha);
   }

   private static void setCull(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_CULL_FACE);
         GlStateManager.enableCull();
      } else {
         GL11.glDisable(GL11.GL_CULL_FACE);
         GlStateManager.disableCull();
      }
   }

   private static void setLighting(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_LIGHTING);
         GlStateManager.enableLighting();
      } else {
         GL11.glDisable(GL11.GL_LIGHTING);
         GlStateManager.disableLighting();
      }
   }

   private static void setAlphaTest(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_ALPHA_TEST);
         GlStateManager.enableAlphaTest();
      } else {
         GL11.glDisable(GL11.GL_ALPHA_TEST);
         GlStateManager.disableAlphaTest();
      }
   }

   private static void setFog(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_FOG);
         GlStateManager.enableFog();
      } else {
         GL11.glDisable(GL11.GL_FOG);
         GlStateManager.disableFog();
      }
   }

   private static void setColorMaterial(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_COLOR_MATERIAL);
         GlStateManager.enableColorMaterial();
      } else {
         GL11.glDisable(GL11.GL_COLOR_MATERIAL);
         GlStateManager.disableColorMaterial();
      }
   }

   private static void setDepthTest(boolean on) {
      if (on) {
         GL11.glEnable(GL11.GL_DEPTH_TEST);
         GlStateManager.enableDepthTest();
      } else {
         GL11.glDisable(GL11.GL_DEPTH_TEST);
         GlStateManager.disableDepthTest();
      }
   }

   private static void setDepthMask(boolean on) {
      GL11.glDepthMask(on);
      GlStateManager.depthMask(on);
   }

   private static void setShadeModel(int mode) {
      GL11.glShadeModel(mode);
      GlStateManager.shadeModel(mode);
   }
}
