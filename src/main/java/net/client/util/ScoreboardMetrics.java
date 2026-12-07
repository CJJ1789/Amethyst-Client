package net.client.util;

/**
 * 计分板当前「真实面板尺寸」的共享读数。
 *
 * <p>计分板的宽高取决于当前榜单内容（行数、名字长度、标题），不是固定 120×110。
 * 编辑器如果按固定参考框换算位置，框和实际绘制的面板就会对不上 —— 位置看着「不准」。
 * 所以 HUD 渲染时把真实尺寸写一份进来，编辑器用同一对数字算框，两边就严格重合。</p>
 */
public final class ScoreboardMetrics {
   private static int width;
   private static int height;

   private ScoreboardMetrics() {
   }

   public static void set(int w, int h) {
      width = w;
      height = h;
   }

   /** 真实面板宽（含内边距）；没有数据时返回 0。 */
   public static int width() {
      return width;
   }

   public static int height() {
      return height;
   }
}
