package net.client.ui;

/**
 * Soar 的渐变调色方案（原 {@code me.eldodebug.soar.management.color.ColorManager}）。
 *
 * <p>Soar 的每一组 AccentColor 是一对颜色：UI 里凡是主色出现的地方都拿这一对做
 * 线性渐变（按钮、开关、选中态、HUD 面板）。这里把 31 组原样搬过来，和 Amethyst
 * 原来的「单一主题色」方案并存：{@code ClientConfig.gradientTheme} 关闭时仍然走
 * 原来的 themeColor 单色路径，打开后才用这里的预设。</p>
 */
public final class SoarAccents {

   /** 一组渐变主色：中文名 / 英文名 / 起始色 / 结束色。 */
   public static final class Accent {
      public final String nameZh;
      public final String nameEn;
      public final int color1;
      public final int color2;

      private Accent(String nameZh, String nameEn, int color1, int color2) {
         this.nameZh = nameZh;
         this.nameEn = nameEn;
         this.color1 = 0xFF000000 | (color1 & 0x00FFFFFF);
         this.color2 = 0xFF000000 | (color2 & 0x00FFFFFF);
      }

      /** 按当前界面语言取显示名。 */
      public String name(int langIndex) {
         return langIndex == 0 ? this.nameZh : this.nameEn;
      }
   }

   /** 顺序与 Soar 的 ColorManager 完全一致，下标即持久化用的 preset id。 */
   public static final Accent[] LIST = new Accent[]{
         new Accent("默认", "Default", 0xA8FFA9, 0x11FFBD),
         new Accent("暮色阳光", "Evening Sunshine", 0xB92B27, 0x1565C0),
         new Accent("淡橙", "Light Orange", 0xFFB75E, 0xED8F03),
         new Accent("珊瑚礁", "Reef", 0x00D2FF, 0x3A7BD5),
         new Accent("阿明", "Amin", 0x8E2DE2, 0x4A00E0),
         new Accent("魔法", "Magic", 0x59C173, 0x5D26C1),
         new Accent("芒果果肉", "Mango Pulp", 0xF09819, 0xEDDE5D),
         new Accent("月紫", "Moon Purple", 0x4E54C8, 0x8F94FB),
         new Accent("水色", "Aqualicious", 0x50C9C3, 0x96DEDA),
         new Accent("条纹", "Stripe", 0x1FA2FF, 0xA6FFCB),
         new Accent("变换", "Shifter", 0xBC4E9C, 0xF80759),
         new Accent("青翠", "Quepal", 0x11998E, 0x38EF7D),
         new Accent("虎鲸", "Orca", 0x44A08D, 0x093637),
         new Accent("绚烂", "Sublime Vivid", 0xFC466B, 0x3F5EFB),
         new Accent("月陨", "Moon Asteroid", 0x0F2027, 0x2C5364),
         new Accent("夏日犬", "Summer Dog", 0xA8FF78, 0x78FFD6),
         new Accent("粉红风情", "Pink Flavour", 0x800080, 0xFFC0CB),
         new Accent("罪恶之城红", "Sin City Red", 0xED213A, 0x93291E),
         new Accent("木材", "Timber", 0xFC00FF, 0x00DBDE),
         new Accent("黑皮诺", "Pinot Noir", 0x4B6CB7, 0x182848),
         new Accent("浊雾", "Dirty Fog", 0xB993D6, 0x8CA6DB),
         new Accent("小猪", "Piglet", 0xEE9CA7, 0xFFDDE1),
         new Accent("小叶", "Little Leaf", 0x76B852, 0x8DC26F),
         new Accent("纳尔逊", "Nelson", 0xF2709C, 0xFF9472),
         new Accent("绿松石流", "Turquoise flow", 0x136A8A, 0x267871),
         new Accent("紫林", "Purplin", 0x6A3093, 0xA044FF),
         new Accent("马丁尼", "Martini", 0xFDFC47, 0x24FE41),
         new Accent("SoundCloud", "SoundCloud", 0xFE8C00, 0xF83600),
         new Accent("收件箱", "Inbox", 0x457FCA, 0x5691C8),
         new Accent("紫水晶", "Amethyst", 0x9D50BB, 0x6E48AA),
         new Accent("腮红", "Blush", 0xB24592, 0xF15F79)
   };

   /** 默认预设：紫水晶（和客户端同名，颜色也最接近原版 M3 紫）。 */
   public static final int DEFAULT_PRESET = 29;

   private SoarAccents() {
   }

   public static int count() {
      return LIST.length;
   }

   public static Accent get(int index) {
      if (index < 0 || index >= LIST.length) {
         return LIST[DEFAULT_PRESET];
      }
      return LIST[index];
   }
}
