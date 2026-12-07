package net.client.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.client.ClientConfig;
import net.client.util.HudFill;
import net.client.util.HudLayout;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.item.ItemStack;

/**
 * 26.12.06：护甲/手持物品耐久 + FPS 显示。
 *
 * <p>护甲面板沿用「药水效果」那套排布：左边 16×16 物品图标、右边一行数字，
 * 顺序固定为 头盔 / 胸甲 / 护腿 / 靴子 / 主手。可损坏的物品显示**剩余耐久**
 * （按剩余比例变绿→黄→红），方块/食物这类显示**数量**（>1 时才写数字），
 * 空槽直接不画（没有穿的东西就整行消失，面板高度跟着收缩）。</p>
 *
 * <p>FPS 面板是贴文字宽度的居中文字面板，八种排版（与 CPS 同一套模板）：
 * {@code FPS 0} / {@code 0 FPS} / {@code [FPS: 0]} / {@code <FPS> 0} …；
 * 「FPS 伪装」按倍率（0.1–100）缩放显示值，只影响显示数字，不改真实帧率。</p>
 */
public final class HudStats {
   private static final float ROW_H = 18f;
   private static final float PAD = 4f;
   private static final float ICON = 16f;

   private static final float TEXT_W = 56f;
   private static final float TEXT_H = 13f;

   private HudStats() {
   }

   public static void render(MinecraftClient mc, Window window) {
      if (mc == null || mc.player == null || mc.options == null
            || mc.options.hudHidden || window == null || mc.textRenderer == null) {
         return;
      }
      tickDisplayFps();
      int sw = (int)window.getScaledWidth();
      int sh = (int)window.getScaledHeight();
      if (ClientConfig.armorHud) {
         drawArmor(mc, sw, sh);
      }
      if (ClientConfig.fpsHud) {
         drawFps(mc, sw, sh);
      }
   }

   /** FPS 面板当前真实宽度（编辑器画框用）。 */
   public static float fpsPanelWidth(MinecraftClient mc) {
      if (mc == null || mc.textRenderer == null) {
         return TEXT_W;
      }
      String value = ClientConfig.fpsDual ? "000/000" : "000";
      String label = ClientConfig.fpsText == null ? "" : ClientConfig.fpsText.trim();
      String text = HudExtras.formatText(ClientConfig.fpsFormat, value, label, ClientConfig.fpsColon);
      return Math.max(TEXT_W, mc.textRenderer.getStringWidth(text) + 12f);
   }

   /* ================= 护甲 / 手持 ================= */

   private static void drawArmor(MinecraftClient mc, int sw, int sh) {
      float scale = HudLayout.clampScale(ClientConfig.armorHudScale);
      float x = HudLayout.px(ClientConfig.armorPosX, (float)sw, HudLayout.ARMOR_BOX_W * scale);
      float y = HudLayout.px(ClientConfig.armorPosY, (float)sh, HudLayout.ARMOR_BOX_H * scale);

      ItemStack[] slots = new ItemStack[5];
      slots[0] = mc.player.inventory.armor[3]; // 头盔
      slots[1] = mc.player.inventory.armor[2]; // 胸甲
      slots[2] = mc.player.inventory.armor[1]; // 护腿
      slots[3] = mc.player.inventory.armor[0]; // 靴子
      slots[4] = mc.player.inventory.getMainHandStack();

      // 26.12.06_2：空槽不再留占位框，只把有东西的行收进来；一件都没有就整个面板不画。
      int count = 0;
      ItemStack[] rows = new ItemStack[5];
      for (int i = 0; i < slots.length; i++) {
         ItemStack stack = slots[i];
         if (stack != null && stack.getItem() != null) {
            rows[count++] = stack;
         }
      }
      if (count == 0) {
         return;
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate(x, y, 0f);
      if (scale != 1f) {
         GlStateManager.scale(scale, scale, 1f);
      }

      float w = HudLayout.ARMOR_BOX_W;
      float h = PAD * 2f + count * ROW_H;
      HudExtras.panel(ClientConfig.armorStyle, 0f, 0f, w, h, ClientConfig.armorBgColor);

      TextRenderer font = mc.textRenderer;
      ItemRenderer items = mc.getItemRenderer();

      // 图标要在 GUI 光照下画；文字放到光照关掉之后再写，否则实体会被环境光影响。
      DiffuseLighting.enable();
      try {
         for (int i = 0; i < count; i++) {
            items.renderGuiItemModel(rows[i], (int)(PAD + 1f), (int)(PAD + i * ROW_H + 1f));
         }
      } finally {
         DiffuseLighting.disable();
      }
      for (int i = 0; i < count; i++) {
         float ry = PAD + i * ROW_H;
         ItemStack stack = rows[i];
         font.drawWithShadow(label(stack), PAD + ICON + 6f,
               ry + (ICON - font.fontHeight) / 2f + 1f, color(stack));
      }
      GlStateManager.popMatrix();
   }

   /** 可损坏物品写剩余耐久，其余写数量（1 个不写）。 */
   private static String label(ItemStack stack) {
      if (stack.isDamageable() && !stack.isUnbreakable() && stack.getMaxDamage() > 0) {
         return Integer.toString(Math.max(0, stack.getMaxDamage() - stack.getDamage()));
      }
      return stack.count > 1 ? Integer.toString(stack.count) : "";
   }

   /** 耐久按剩余比例上色；数量保持白色。 */
   private static int color(ItemStack stack) {
      if (!stack.isDamageable() || stack.isUnbreakable() || stack.getMaxDamage() <= 0) {
         return 0xFFFFFFFF;
      }
      float left = (float)(stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
      if (left > 0.6f) {
         return 0xFF55FF55;
      }
      if (left > 0.3f) {
         return 0xFFFFFF55;
      }
      return 0xFFFF5555;
   }

   /* ================= FPS ================= */

   /**
    * 帧率结算照抄 OptiFine 的 Quick Info / F3 两段式：前一个是<b>平均帧率</b>（这一秒里画了多少帧），
    * 后一个是<b>最低帧率</b>（这一秒里最长的那一帧对应的瞬时帧率 1/最长帧时长）。
    * OptiFine 官方说明里写的就是 “Average and minimum frames per second”，显示成 {@code 171/93 fps}。
    */
   private static long frameMarkNanos;
   private static long secondStartNanos;
   private static int framesInSecond;
   private static long slowestFrameNanos;
   private static int avgFps;
   private static int minFps;

   private static void tickDisplayFps() {
      long now = System.nanoTime();
      if (frameMarkNanos == 0L) {
         frameMarkNanos = now;
         secondStartNanos = now;
         return;
      }
      long frame = now - frameMarkNanos;
      frameMarkNanos = now;
      framesInSecond++;
      if (frame > slowestFrameNanos) {
         slowestFrameNanos = frame;
      }
      long elapsed = now - secondStartNanos;
      if (elapsed >= 1_000_000_000L && framesInSecond > 0) {
         avgFps = (int)((long)framesInSecond * 1_000_000_000L / elapsed);
         // 最长那一帧的瞬时帧率就是这一秒内的最低值，和 OptiFine 的口径一致。
         minFps = slowestFrameNanos > 0L
               ? (int)(1_000_000_000L / slowestFrameNanos) : avgFps;
         if (minFps > avgFps) {
            minFps = avgFps;
         }
         framesInSecond = 0;
         slowestFrameNanos = 0L;
         secondStartNanos = now;
      }
   }

   private static void drawFps(MinecraftClient mc, int sw, int sh) {
      float scale = HudLayout.clampScale(ClientConfig.fpsHudScale);
      float mul = ClientConfig.fpsSpoof
            ? Math.max(0.1f, Math.min(100f, ClientConfig.fpsSpoofMult)) : 1f;

      // 前一个数 = 平均帧率，后一个数 = 最低帧率（OptiFine 的 Average / Minimum）。
      int input = avgFps > 0 ? Math.round(avgFps * mul) : Math.max(0, Math.round(MinecraftClient.getCurrentFps() * mul));
      int shown = minFps > 0 ? Math.round(minFps * mul) : input;

      // 「FPS 双值显示」单独一个开关：关掉只写输入帧率；打开后在同一个位置补上
      // 「/可显示帧率」，八种排版模板会自动把它包进方括号/尖括号里。
      String value = ClientConfig.fpsDual ? input + "/" + shown : Integer.toString(input);
      String label = ClientConfig.fpsText == null ? "" : ClientConfig.fpsText.trim();
      String text = HudExtras.formatText(ClientConfig.fpsFormat, value, label, ClientConfig.fpsColon);

      TextRenderer font = mc.textRenderer;
      float tw = font.getStringWidth(text);
      // 宽度与连击 / CPS 完全统一（56，OCB 那套文字框尺寸），只有文字超宽时才跟着长。
      float w = Math.max(TEXT_W, tw + 12f);
      float h = TEXT_H;
      // 按真实面板宽高算位置，文字一长也不会探出屏幕。
      float x = HudLayout.px(ClientConfig.fpsPosX, (float)sw, w * scale);
      float y = HudLayout.px(ClientConfig.fpsPosY, (float)sh, h * scale);

      GlStateManager.pushMatrix();
      GlStateManager.translate(x, y, 0f);
      if (scale != 1f) {
         GlStateManager.scale(scale, scale, 1f);
      }
      HudExtras.panel(ClientConfig.fpsStyle, 0f, 0f, w, h, ClientConfig.fpsBgColor);
      int color = 0xFFFFFFFF;
      font.drawWithShadow(text, (w - tw) / 2f, (h - font.fontHeight) / 2f + 1f, color);
      GlStateManager.popMatrix();
   }
}
