package net.client.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.client.ClientConfig;
import net.client.util.HudFill;
import net.client.util.HudLayout;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * 1.0.7：四个轻量 HUD —— 连击计数 / CPS / 指南针 / 按键显示。
 *
 * <p>四块共用同一套「背景样式」（0 = 原版黑色半透明，1..9 = HudTheme 的九种面板），
 * 默认样式的底色 / 透明度由各分组里的「背景颜色」单独调。位置与大小都走
 * {@link HudLayout} 的百分比 + 0.01–2.00 缩放，所以编辑页里能用同一套框拖动。</p>
 *
 * <p>1.0.7_3：连击与 CPS 面板统一成固定宽度（100×16，文字居中），不再随内容忽宽忽窄；
 * 指南针内部按 0.6 倍绘制（参考尺寸 180×24），按键按 0.7 倍绘制（参考尺寸 74×74），
 * 这样滑杆停在 1.00 就是「看着正常」的大小。</p>
 */
public final class HudExtras {
   private static final long CLICK_WINDOW_MS = 1000L;
   private static final int CLICK_SLOTS = 32;

   /** 连击 / CPS 的统一面板尺寸（1.00x）。 */
   /** 连击 / CPS / FPS 三块统一的面板宽度（文案再长也不会把它拉长）。 */
   private static final float PANEL_W = 56f;
   private static final float TEXT_H = 13f;

   /** 指南针条形：120×16 原生绘制（66×12 那版字太小，读不清）。 */
   private static final float COMPASS_DESIGN_W = 120f;
   private static final float COMPASS_DESIGN_H = 16f;

   /* ---------------- 连击 ---------------- */
   private static Entity comboLastTarget;
   private static int comboCount;
   private static float lastHealth = -1f;
   /** 本次 attackEntity 调用前的目标血量；只有真的掉血才算一次命中。 */
   private static Entity comboPendingTarget;
   private static float comboPendingHealth;
   private static int comboPendingHurt;
   private static long comboPendingUntil;
   private static Entity comboHurtTarget;

   /* ---------------- CPS ---------------- */
   private static final long[] leftClicks = new long[CLICK_SLOTS];
   private static final long[] rightClicks = new long[CLICK_SLOTS];
   private static int leftAt;
   private static int leftCount;
   private static int rightAt;
   private static int rightCount;
   private static boolean leftDownPrev;
   private static boolean rightDownPrev;

   /* ---------------- 按键 ---------------- */
   private static final int KEY_W = 0;
   private static final int KEY_A = 1;
   private static final int KEY_S = 2;
   private static final int KEY_D = 3;
   private static final int KEY_LMB = 4;
   private static final int KEY_RMB = 5;
   private static final float[] keyAnim = new float[6];

   private HudExtras() {
   }

   /** 打中一次敌人：同一目标累加，换目标从 1 重新开始。 */
   public static void onAttack(Entity target) {
      if (target == null) {
         return;
      }
      if (target == comboLastTarget) {
         if (comboCount < 999) {
            comboCount++;
         }
      } else {
         comboLastTarget = target;
         comboCount = 1;
      }
   }

   /**
    * 26.12.06_8：attackEntity 在「这次没打中/目标还在无敌帧」时也会被调用。
    * 只在调用前记下血量，调用后真的掉血才 +1，避免连点越快连击涨得越快。
    */
   public static void beginAttack(Entity target) {
      comboPendingTarget = target;
      comboPendingHealth = target instanceof LivingEntity ? ((LivingEntity) target).getHealth() : 0f;
      comboPendingHurt = target instanceof LivingEntity ? ((LivingEntity) target).hurtTime : 0;
      comboPendingUntil = System.currentTimeMillis() + 300L;
   }

   public static void endAttack(Entity target) {
      Entity pending = comboPendingTarget;
      if (!(target instanceof LivingEntity) || target != pending) {
         comboPendingTarget = null;
         return;
      }
      LivingEntity living = (LivingEntity) target;
      if (!living.isAlive()) {
         comboPendingTarget = null;
         return;
      }
      // 服务端同步有延迟：血条/受伤动画还没刷新时，先挂起，下一 tick 再确认。
      // 同一个受伤周期只算一次，避免连点在一个无敌帧里重复加分。
      boolean healthDropped = living.getHealth() < comboPendingHealth;
      boolean hurtStarted = living.hurtTime > 0 && comboPendingHurt <= 0 && comboHurtTarget != target;
      if (healthDropped || hurtStarted) {
         comboHurtTarget = target;
         comboPendingTarget = null;
         onAttack(target);
      }
   }

   /** 服务端扣血/受伤动画可能晚 1-2 tick 才到，挂起的攻击在 300ms 内补一次确认。 */
   private static void tickComboPending() {
      Entity pending = comboPendingTarget;
      if (pending == null) {
         return;
      }
      if (System.currentTimeMillis() > comboPendingUntil) {
         comboPendingTarget = null;
         return;
      }
      if (!(pending instanceof LivingEntity)) {
         comboPendingTarget = null;
         return;
      }
      LivingEntity living = (LivingEntity) pending;
      if (!living.isAlive()) {
         comboPendingTarget = null;
         return;
      }
      boolean healthDropped = living.getHealth() < comboPendingHealth;
      boolean hurtStarted = living.hurtTime > 0 && comboPendingHurt <= 0 && comboHurtTarget != pending;
      if (healthDropped || hurtStarted) {
         comboHurtTarget = pending;
         comboPendingTarget = null;
         onAttack(pending);
      }
   }

   /** 受伤周期结束（hurtTime 归零）后允许下一次命中计数。 */
   private static void tickComboHurt() {
      tickComboPending();
      Entity target = comboHurtTarget;
      if (target == null) {
         return;
      }
      if (!(target instanceof LivingEntity) || !target.isAlive()) {
         comboHurtTarget = null;
         return;
      }
      LivingEntity living = (LivingEntity) target;
      if (living.hurtTime <= 0) {
         comboHurtTarget = null;
      }
   }

   public static int combo() {
      return comboCount;
   }

   public static void render(MinecraftClient mc, Window window) {
      if (mc == null || mc.player == null || mc.options == null
            || mc.options.hudHidden || window == null || mc.textRenderer == null) {
         return;
      }
      tickCombo(mc);
      pollClicks();

      int sw = (int)window.getScaledWidth();
      int sh = (int)window.getScaledHeight();

      if (ClientConfig.comboHud) {
         drawCombo(mc, sw, sh);
      }
      if (ClientConfig.cpsHud) {
         drawCps(mc, sw, sh);
      }
      if (ClientConfig.compassHud) {
         drawCompass(mc, sw, sh);
      }
      if (ClientConfig.keysHud) {
         drawKeys(mc, sw, sh);
      }
   }

   /* ================= 连击 / CPS ================= */

   private static void tickCombo(MinecraftClient mc) {
      tickComboHurt();
      float health = mc.player.getHealth();
      if (health <= 0f) {
         comboCount = 0;
         comboLastTarget = null;
      } else if (lastHealth >= 0f && health < lastHealth) {
         comboCount = 0;
         comboLastTarget = null;
      }
      lastHealth = health;
   }

   private static void pollClicks() {
      boolean left = Mouse.isButtonDown(0);
      boolean right = Mouse.isButtonDown(1);
      long now = System.currentTimeMillis();
      if (left && !leftDownPrev) {
         leftClicks[leftAt] = now;
         leftAt = (leftAt + 1) % CLICK_SLOTS;
         if (leftCount < CLICK_SLOTS) {
            leftCount++;
         }
      }
      if (right && !rightDownPrev) {
         rightClicks[rightAt] = now;
         rightAt = (rightAt + 1) % CLICK_SLOTS;
         if (rightCount < CLICK_SLOTS) {
            rightCount++;
         }
      }
      leftDownPrev = left;
      rightDownPrev = right;
   }

   private static int cps(long[] slots, int count) {
      long now = System.currentTimeMillis();
      int live = 0;
      for (int i = 0; i < count; i++) {
         if (now - slots[i] <= CLICK_WINDOW_MS) {
            live++;
         }
      }
      return live;
   }

   private static void drawCombo(MinecraftClient mc, int sw, int sh) {
      // 连击为 0 也照常画（显示「0 Combo」），否则刚打开开关时看不到任何东西。
      float scale = HudLayout.clampScale(ClientConfig.comboHudScale);
      String label = comboLabel();
      String text = format(ClientConfig.comboFormat, comboCount, label, ClientConfig.comboColon);
      drawTextPanel(mc, text, ClientConfig.comboStyle, ClientConfig.comboBgColor, scale,
            ClientConfig.comboPosX, ClientConfig.comboPosY, sw, sh);
   }

   private static void drawCps(MinecraftClient mc, int sw, int sh) {
      float scale = HudLayout.clampScale(ClientConfig.cpsHudScale);
      int left = cps(leftClicks, leftCount);
      int right = cps(rightClicks, rightCount);
      String text;
      int mode = ClientConfig.cpsMode;
      String label = cpsLabel();
      if (mode == 0) {
         text = format(ClientConfig.cpsFormat, left, label, ClientConfig.cpsColon);
      } else if (mode == 1) {
         text = format(ClientConfig.cpsFormat, right, label, ClientConfig.cpsColon);
      } else {
         text = "L " + format(ClientConfig.cpsFormat, left, label, ClientConfig.cpsColon)
               + "   R " + format(ClientConfig.cpsFormat, right, label, ClientConfig.cpsColon);
      }
      drawTextPanel(mc, text, ClientConfig.cpsStyle, ClientConfig.cpsBgColor, scale,
            ClientConfig.cpsPosX, ClientConfig.cpsPosY, sw, sh);
   }

   /** 自定义字符为空就不显示任何字符（数字照常显示）。 */
   private static String cpsLabel() {
      return ClientConfig.cpsText == null ? "" : ClientConfig.cpsText.trim();
   }

   /** 自定义字符为空就不显示任何字符（数字照常显示）。 */
   private static String comboLabel() {
      return ClientConfig.comboText == null ? "" : ClientConfig.comboText.trim();
   }

   /**
    * 连击 / CPS / FPS 共用的 8 种排版。
    * {@code colon} 打开时，标签与数字之间换成 ":"（{@code <FPS>:0}、{@code 0:<FPS>}）；
    * 标签是空串时只输出数字，任何字符都不加。
    */
   public static String format(int style, int value, String label, boolean colon) {
      return formatText(style, Integer.toString(value), label, colon);
   }

   public static String formatText(int style, String value, String label, boolean colon) {
      if (label == null || label.isEmpty()) {
         return value;
      }
      switch (style) {
         case 1:
            return colon ? value + ":" + label : value + " " + label;
         case 2:
            return colon ? "[" + label + ": " + value + "]" : "[" + label + " " + value + "]";
         case 3:
            return colon ? "[" + value + ": " + label + "]" : "[" + value + " " + label + "]";
         case 4:
            return colon ? "<" + label + ":" + value + ">" : "<" + label + " " + value + ">";
         case 5:
            return colon ? "<" + value + ":" + label + ">" : "<" + value + " " + label + ">";
         case 6:
            return colon ? "<" + label + ">:" + value : "<" + label + "> " + value;
         case 7:
            return colon ? value + ":<" + label + ">" : value + " <" + label + ">";
         default:
            return colon ? label + ":" + value : label + " " + value;
      }
   }

   /**
    * 文字面板：宽度跟着文字走（文字宽 + 14px 内边距），高度 16，文字居中。
    * 之前固定 100 宽，短文字两边会空出一大片，看着就是「面板太长」。
    * 盒子宽度只用来把面板在拖动框里居中，不参与面板实际宽度。
    */
   private static void drawTextPanel(MinecraftClient mc, String text, int style, int bg,
         float scale, float pctX, float pctY, int sw, int sh) {
      TextRenderer font = mc.textRenderer;
      float tw = font.getStringWidth(text);
      // 三块统一固定宽度；只有文字确实超宽时才按文字放宽，避免被裁掉。
      float w = Math.max(PANEL_W, tw + 12f);
      float h = TEXT_H;

      // 位置按「实际画出来的宽高」算，而不是按 56 的框 —— 否则文字一长，
      // 面板会探出屏幕边缘（右边 100% 或左边 0% 时最明显）。
      float x = HudLayout.px(pctX, (float)sw, w * scale);
      float y = HudLayout.px(pctY, (float)sh, h * scale);

      GlStateManager.pushMatrix();
      GlStateManager.translate(x, y, 0f);
      if (scale != 1f) {
         GlStateManager.scale(scale, scale, 1f);
      }
      panel(style, 0f, 0f, w, h, bg);
      font.drawWithShadow(text, (w - tw) / 2f, (h - font.fontHeight) / 2f + 1f,
            textColor(style));
      GlStateManager.popMatrix();
   }

   /** 连击 / CPS 面板当前真实宽度（含 12px 内边距），编辑器据此画框。 */
   public static float panelWidth(MinecraftClient mc, String text) {
      if (mc == null || mc.textRenderer == null) {
         return PANEL_W;
      }
      return Math.max(PANEL_W, mc.textRenderer.getStringWidth(text) + 12f);
   }

   public static float comboPanelWidth(MinecraftClient mc) {
      String text = format(ClientConfig.comboFormat, comboCount, comboLabel(), ClientConfig.comboColon);
      return panelWidth(mc, text);
   }

   public static float cpsPanelWidth(MinecraftClient mc) {
      String label = cpsLabel();
      String text;
      int mode = ClientConfig.cpsMode;
      int left = cps(leftClicks, leftCount);
      int right = cps(rightClicks, rightCount);
      if (mode == 0) {
         text = format(ClientConfig.cpsFormat, left, label, ClientConfig.cpsColon);
      } else if (mode == 1) {
         text = format(ClientConfig.cpsFormat, right, label, ClientConfig.cpsColon);
      } else {
         text = "L " + format(ClientConfig.cpsFormat, left, label, ClientConfig.cpsColon)
               + "   R " + format(ClientConfig.cpsFormat, right, label, ClientConfig.cpsColon);
      }
      return panelWidth(mc, text);
   }

   /* ================= 指南针 ================= */

   private static final String[] CARDINALS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

   private static void drawCompass(MinecraftClient mc, int sw, int sh) {
      float scale = HudLayout.clampScale(ClientConfig.compassHudScale);
      float w = HudLayout.COMPASS_BOX_W;
      float h = HudLayout.COMPASS_BOX_H;
      float x = HudLayout.px(ClientConfig.compassPosX, (float)sw, w * scale);
      float y = HudLayout.px(ClientConfig.compassPosY, (float)sh, h * scale);

      GlStateManager.pushMatrix();
      GlStateManager.translate(x, y, 0f);
      if (scale != 1f) {
         GlStateManager.scale(scale, scale, 1f);
      }

      panel(ClientConfig.compassStyle, 0f, 0f, COMPASS_DESIGN_W, COMPASS_DESIGN_H,
            ClientConfig.compassBgColor);

      TextRenderer font = mc.textRenderer;
      float heading = MathHelper.wrapDegrees(mc.player.yaw);
      float pxPerDeg = COMPASS_DESIGN_W / 180f;
      float cx = COMPASS_DESIGN_W / 2f;
      int color = textColor(ClientConfig.compassStyle);
      boolean light = ClientConfig.compassStyle == HudTheme.STYLE_LIGHT;
      int tickColor = light ? 0x66000000 : 0x66FFFFFF;

      for (int deg = 0; deg < 360; deg += 15) {
         float delta = MathHelper.wrapDegrees((float)deg - heading);
         if (delta < -90f || delta > 90f) {
            continue;
         }
         float tx = cx + delta * pxPerDeg;
         boolean cardinal = deg % 45 == 0;
         // 16 高：上半放方位字母，底部刻度条，中间留给红色的朝向指示线。
         float tickH = cardinal ? 5f : 3f;
         int tickY = (int)(COMPASS_DESIGN_H - tickH);
         HudFill.fill((int)tx, tickY, (int)tx + 1, tickY + (int)tickH, tickColor);
         if (cardinal) {
            String name = CARDINALS[(deg / 45) % 8];
            font.drawWithShadow(name, tx - font.getStringWidth(name) / 2f, 2f, color);
         }
      }

      // 正中那根红色指示线，代表当前朝向。
      HudFill.fill((int)cx, 2, (int)cx + 1, (int)COMPASS_DESIGN_H - 2, 0xFFFF3B30);

      GlStateManager.popMatrix();
   }

   /* ================= 按键显示 ================= */

   /** 仿 Soar Keystrokes：22px 格子、4px 间隔、按下时从中心放大的圆角高光。 */
   /** 两套样式共用同一套格子尺寸：22px 格子、4px 间隔（就是 Soar 那套间距）。 */
   private static final float CELL = 22f;
   private static final float GAP = 4f;

   private static void drawKeys(MinecraftClient mc, int sw, int sh) {
      float scale = HudLayout.clampScale(ClientConfig.keysHudScale);
      float x = HudLayout.px(ClientConfig.keysPosX, (float)sw, HudLayout.KEYS_BOX_W * scale);
      float y = HudLayout.px(ClientConfig.keysPosY, (float)sh, HudLayout.KEYS_BOX_H * scale);

      GlStateManager.pushMatrix();
      GlStateManager.translate(x, y, 0f);
      if (scale != 1f) {
         GlStateManager.scale(scale, scale, 1f);
      }

      // 间距只保留一套：22px 格子 + 4px 间隔（Soar 原本的间距，上一版改成贴紧是错的）。
      // 默认样式与 Soar 样式的区别只在按下高亮：默认直角纯色块，其余圆角高光从中心放大。
      float cell = CELL;
      float gap = GAP;
      float rowW = cell * 3f + gap * 2f;
      float left = (HudLayout.KEYS_BOX_W - rowW) / 2f;
      float y2 = (cell + gap) * 2f;

      drawKey(mc, "W", left + cell + gap, 0f, cell, cell, KEY_W);
      drawKey(mc, "A", left, cell + gap, cell, cell, KEY_A);
      drawKey(mc, "S", left + cell + gap, cell + gap, cell, cell, KEY_S);
      drawKey(mc, "D", left + (cell + gap) * 2f, cell + gap, cell, cell, KEY_D);

      float wide = (rowW - gap) / 2f;
      drawKey(mc, "LMB", left, y2, wide, cell, KEY_LMB);
      drawKey(mc, "RMB", left + wide + gap, y2, wide, cell, KEY_RMB);

      GlStateManager.popMatrix();
   }

   private static boolean down(int index) {
      switch (index) {
         case KEY_W:
            return Keyboard.isKeyDown(Keyboard.KEY_W);
         case KEY_A:
            return Keyboard.isKeyDown(Keyboard.KEY_A);
         case KEY_S:
            return Keyboard.isKeyDown(Keyboard.KEY_S);
         case KEY_D:
            return Keyboard.isKeyDown(Keyboard.KEY_D);
         case KEY_LMB:
            return Mouse.isButtonDown(0);
         default:
            return Mouse.isButtonDown(1);
      }
   }

   private static void drawKey(MinecraftClient mc, String name, float x, float y,
         float w, float h, int index) {
      float target = down(index) ? 1f : 0f;
      keyAnim[index] += (target - keyAnim[index]) * 0.35f;
      if (keyAnim[index] < 0.01f) {
         keyAnim[index] = 0f;
      }

      int style = ClientConfig.keysStyle;
      if (style <= HudTheme.STYLE_ORIGINAL) {
         // 默认样式：底色不外扩，22px 格子之间就是实打实的 4px 空隙；
         // 其余样式仍按面板规则外扩 2px，让 Soar 那种高光能连成一片。
         HudFill.fill((int)x, (int)y, (int)(x + w), (int)(y + h), ClientConfig.keysBgColor);
      } else {
         panel(style, x, y, w, h, ClientConfig.keysBgColor);
      }

      float a = keyAnim[index];
      if (a > 0.01f) {
         boolean light = style == HudTheme.STYLE_LIGHT;
         if (style <= HudTheme.STYLE_ORIGINAL) {
            // 默认样式：直角纯色块，按下就是亮/暗一层，不做扩散动画。
            int hi = light ? ((int)(110f * a) << 24) | 0x00101010
                  : ((int)(110f * a) << 24) | 0x00FFFFFF;
            HudFill.fill((int)x, (int)y, (int)(x + w), (int)(y + h), hi);
         } else {
            // 其余样式（Soar 那套）：圆角高光从中心放大。
            int hi = light ? ((int)(120f * a) << 24) | 0x00101010
                  : ((int)(120f * a) << 24) | 0x00FFFFFF;
            float sw2 = w * a;
            float sh2 = h * a;
            HudTheme.roundedRect(x + (w - sw2) / 2f, y + (h - sh2) / 2f, sw2, sh2, 6f, hi);
         }
      }

      TextRenderer font = mc.textRenderer;
      font.drawWithShadow(name, x + (w - font.getStringWidth(name)) / 2f,
            y + (h - font.fontHeight) / 2f + 1f, textColor(style));
   }

   /* ================= 公共绘制 ================= */

   /** 0 = 原版黑色半透明（bg），1..9 = HudTheme 的九种面板；两种都往外扩 2px。 */
   public static void panel(int style, float x, float y, float w, float h, int bg) {
      if (style <= HudTheme.STYLE_ORIGINAL) {
         HudFill.fill((int)(x - 2f), (int)(y - 2f), (int)(x + w + 2f), (int)(y + h + 2f), bg);
      } else {
         HudTheme.hudPanel(style, x - 2f, y - 2f, w + 4f, h + 4f, 1f);
      }
   }

   /**
    * 26.12.06_7：面板再浅也保持白字 —— 字体阴影本来就负责可读性，
    * 不再因为「浅色面板」把字压成黑/深灰（那会先黑一下再发灰）。
    */
   private static int textColor(int style) {
      return 0xFFFFFFFF;
   }
}
