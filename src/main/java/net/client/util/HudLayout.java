package net.client.util;

/**
 * 1.0.5：HUD 面板位置与大小。
 *
 * <p>位置存成「可移动范围」的百分比，而不是整屏百分比：
 * {@code px = pct × (屏幕尺寸 - 面板尺寸)}。这样 <b>0% = 贴左边/上边、50% = 正中、
 * 100% = 贴右边/下边</b>，滑块读数和实际位置一致；如果按 {@code pct × 屏幕} 算，
 * 面板左边缘到 50% 时视觉中心已经右移了半个面板宽，看起来就像「30~40% 就到中间了」。</p>
 *
 * <p>聊天栏是特例：原版它的锚点是「文字块底边」，所以 Y 用底边锚点
 * （0 = 贴底，1 = 贴顶），换算时同样扣掉文字块高度。</p>
 *
 * <p>关闭对应开关时，调用方完全不看这里的值，直接走原版坐标——
 * 这样「关 = 原版默认」是硬保证，而不是把默认值写死成看起来一样。</p>
 */
public final class HudLayout {
   /** 编辑器里三块面板的「1.00 倍」参考尺寸（真实渲染尺寸另外取自实际内容）。 */
   public static final float CHAT_BOX_W = 240f;
   public static final float CHAT_BOX_H = 72f;
   public static final float SCORE_BOX_W = 120f;
   public static final float SCORE_BOX_H = 110f;
   public static final float POTION_BOX_W = 150f;
   public static final float POTION_BOX_H = 70f;
   public static final float COMBO_BOX_W = 56f;
   public static final float COMBO_BOX_H = 13f;
   public static final float CPS_BOX_W = 56f;
   public static final float CPS_BOX_H = 13f;
   public static final float COMPASS_BOX_W = 120f;
   public static final float COMPASS_BOX_H = 16f;
   public static final float KEYS_BOX_W = 74f;
   public static final float KEYS_BOX_H = 74f;
   public static final float ARMOR_BOX_W = 64f;
   public static final float ARMOR_BOX_H = 98f;
   public static final float FPS_BOX_W = 56f;
   public static final float FPS_BOX_H = 13f;

   /** 默认位置：全部 0%（左上角），第一次开启就在左上角出现，由玩家自己拖。
    * 0.5 仍然是正中，只是不再是默认值。 */
   public static final float CHAT_X = 0.004F;
   public static final float CHAT_Y = 0.100F;
   public static final float SCORE_X = 0.980F;
   public static final float SCORE_Y = 0.450F;
   public static final float POTION_X = 0.0F;
   public static final float POTION_Y = 0.0F;
   public static final float COMBO_X = 0.0F;
   public static final float COMBO_Y = 0.0F;
   public static final float CPS_X = 0.0F;
   public static final float CPS_Y = 0.0F;
   public static final float COMPASS_X = 0.0F;
   public static final float COMPASS_Y = 0.0F;
   public static final float KEYS_X = 0.0F;
   public static final float KEYS_Y = 0.0F;
   public static final float ARMOR_X = 0.0F;
   public static final float ARMOR_Y = 0.0F;
   public static final float FPS_X = 0.0F;
   public static final float FPS_Y = 0.0F;

   public static final float MIN_SCALE = 0.01F;
   public static final float MAX_SCALE = 2.0F;

   private HudLayout() {
   }

   /**
    * 顶边 / 左边锚点：pct ∈ [0,1] → [0, screen - box]，0.5 正好居中。
    */
   public static float px(float pct, float screen, float box) {
      float span = screen - box;
      if (span <= 0f) {
         return 0f;
      }
      float v = pct * span;
      return v < 0f ? 0f : (v > span ? span : v);
   }

   /**
    * 底边锚点（聊天栏 Y）：0 = 文字块贴底边，1 = 文字块贴顶边，0.5 = 垂直居中。
    * 返回值是「文字块底边距屏幕顶边」的像素（也就是原版 ChatHud 的 translate 点）。
    */
   public static float bottom(float pct, float screen, float box) {
      return screen - px(pct, screen, box);
   }

   /** 像素 → 百分比（编辑器拖动时反算），分母扣掉自身尺寸，与 {@link #px} 互逆。 */
   public static float pct(float px, float screen, float box) {
      float span = screen - box;
      return span <= 0f ? 0.5f : px / span;
   }

   /** 底边锚点的反算：{@link #bottom} 的逆运算。 */
   public static float bottomPct(float anchor, float screen, float box) {
      float span = screen - box;
      return span <= 0f ? 0.5f : (screen - anchor) / span;
   }

   public static float clampScale(float scale) {
      return scale < MIN_SCALE ? MIN_SCALE : (scale > MAX_SCALE ? MAX_SCALE : scale);
   }

   /** 聊天栏参考宽度：按原版 chatScale 与自定义缩放换算，用于 X 的居中计算。 */
   public static float chatBoxW(float chatScale, float hudScale) {
      return CHAT_BOX_W * chatScale * hudScale;
   }

   public static float chatBoxH(float chatScale, float hudScale) {
      return CHAT_BOX_H * chatScale * hudScale;
   }
}
