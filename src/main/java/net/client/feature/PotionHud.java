package net.client.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.client.ClientConfig;
import net.client.util.HudFill;
import net.client.util.HudLayout;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

/**
 * 1.0.5：药水效果 HUD。
 *
 * <p>1.8.9 原版只在物品栏界面（{@code InventoryScreen.drawStatusEffects}）里画药水效果，
 * HUD 上完全没有。这里照着新版本的观感补一个：左侧 18×18 效果图标，
 * 右侧第一行「名称 + 等级」，第二行持续时间；背景直接复用
 * {@link HudTheme#hudPanel}（和聊天栏 / 计分板同一套九种样式）。</p>
 *
 * <p>图标来自原版物品栏贴图 {@code textures/gui/container/inventory.png}，
 * 与 1.8.9 的 {@code StatusEffect.getIconLevel()} 网格一致（u = idx%8*18，
 * v = 198 + idx/8*18）。所有图标合在一批里画，一块面板只多一次 draw。</p>
 */
public final class PotionHud {
   private static final Identifier INVENTORY_TEXTURE =
         new Identifier("textures/gui/container/inventory.png");

   private static final int ICON = 18;
   private static final int PAD = 5;
   private static final int ROW_H = 22;
   private static final int TEXT_GAP = 4;

   private static final int TEXT_COLOR = 0xFFFFFFFF;
   private static final int DURATION_COLOR = 0xFFD8D8D8;
   private static final int TEXT_COLOR_LIGHT = 0xFF1F1F1F;
   private static final int DURATION_COLOR_LIGHT = 0xFF4A4A4A;

   /** 私有 Tessellator：1.8.9 全局实例被别的 draw 复用时会抛 "Already building!"。 */
   private static final Tessellator TESS = new Tessellator(4096);

   private PotionHud() {
   }

   /** 当前配置下药水面板样式：0 = 原版黑色半透明（颜色取 potionBgColor），1..9 = HudTheme.STYLE_*。 */
   public static int style() {
      int style = ClientConfig.potionPanelStyle;
      if (style < HudTheme.STYLE_ORIGINAL) {
         return HudTheme.STYLE_ORIGINAL;
      }
      return style > HudTheme.STYLE_LIGHT ? HudTheme.STYLE_LIGHT : style;
   }

   public static void render(MinecraftClient mc, Window window) {
      if (!ClientConfig.potionHud || mc == null || mc.player == null
            || mc.options == null || mc.options.hudHidden || window == null) {
         return;
      }

      Collection<StatusEffectInstance> active = mc.player.getStatusEffectInstances();
      if (active == null || active.isEmpty()) {
         return;
      }

      List<StatusEffectInstance> effects = new ArrayList<StatusEffectInstance>(active);
      final TextRenderer font = mc.textRenderer;
      // 药水表是 HashMap，遍历顺序不稳定；按效果 id 排一下，避免面板每帧上下跳。
      Collections.sort(effects, new Comparator<StatusEffectInstance>() {
         @Override
         public int compare(StatusEffectInstance a, StatusEffectInstance b) {
            return Integer.compare(a.getEffectId(), b.getEffectId());
         }
      });

      int rows = effects.size();
      int widest = 0;
      String[] names = new String[rows];
      String[] durations = new String[rows];
      for (int i = 0; i < rows; i++) {
         StatusEffectInstance instance = effects.get(i);
         names[i] = name(instance);
         durations[i] = StatusEffect.getFormattedDuration(instance);
         if (font != null) {
            widest = Math.max(widest, font.getStringWidth(names[i]));
            widest = Math.max(widest, font.getStringWidth(durations[i]));
         }
      }

      int panelW = PAD * 2 + ICON + TEXT_GAP + widest;
      int panelH = PAD * 2 + rows * ROW_H;
      int sw = (int)window.getScaledWidth();
      int sh = (int)window.getScaledHeight();

      // 0.01–2.00 倍缩放，锚点在面板左上角，位置百分比不变。
      float scale = HudLayout.clampScale(ClientConfig.potionHudScale);

      // 1.0.5：位置百分比按「参考面板尺寸」的可移动范围换算（0 = 贴边、0.5 = 正中、
      // 1 = 贴另一边），参考尺寸与编辑器里的框一致，所以两边都显示 50% 时是同一个位置。
      // 位置按真实面板尺寸算，效果名字再长也不会探出屏幕。
      int x = (int)HudLayout.px(ClientConfig.potionPosX, (float)sw, panelW * scale);
      int y = (int)HudLayout.px(ClientConfig.potionPosY, (float)sh, panelH * scale);

      int style = style();

      GlStateManager.pushMatrix();
      if (scale != 1.0f) {
         GlStateManager.translate((float)x, (float)y, 0f);
         GlStateManager.scale(scale, scale, 1f);
         GlStateManager.translate((float)-x, (float)-y, 0f);
      }

      if (style == HudTheme.STYLE_ORIGINAL) {
         // 默认样式 = 原版聊天栏那种直角纯黑半透明底，颜色可自定义。
         HudFill.fill(x - 3, y - 2, x + panelW + 3, y + panelH + 2, ClientConfig.potionBgColor);
      } else {
         HudTheme.hudPanel(style, (float)x - 4f, (float)y - 3f,
               (float)panelW + 8f, (float)panelH + 6f, 1f);
      }

      // 26.12.06_7：浅色面板也保持白字，不再压成深灰。
      int nameColor = TEXT_COLOR;
      int timeColor = DURATION_COLOR;

      drawIcons(mc, effects, x + PAD, y + PAD);

      if (font != null) {
         for (int i = 0; i < rows; i++) {
            int rowY = y + PAD + i * ROW_H;
            font.drawWithShadow(names[i], (float)(x + PAD + ICON + TEXT_GAP),
                  (float)(rowY + 3), nameColor);
            font.drawWithShadow(durations[i], (float)(x + PAD + ICON + TEXT_GAP),
                  (float)(rowY + 12), timeColor);
         }
      }

      GlStateManager.popMatrix();
   }

   /** 效果名 + 罗马等级（amplifier 0 不显示等级，与原版一致）。 */
   private static String name(StatusEffectInstance instance) {
      StatusEffect effect = null;
      int id = instance.getEffectId();
      if (id >= 0 && id < StatusEffect.STATUS_EFFECTS.length) {
         effect = StatusEffect.STATUS_EFFECTS[id];
      }
      String label = effect == null ? I18n.translate("potion.unknown")
            : I18n.translate(effect.getTranslationKey());
      int amplifier = instance.getAmplifier();
      if (amplifier > 0) {
         label = label + " " + roman(amplifier + 1);
      }
      return label;
   }

   private static String roman(int value) {
      if (value <= 0) {
         return Integer.toString(value);
      }
      if (value > 20) {
         return Integer.toString(value);
      }
      String[] numerals = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X",
            "XI", "XII", "XIII", "XIV", "XV", "XVI", "XVII", "XVIII", "XIX", "XX"};
      return numerals[value];
   }

   /** 所有图标共用一张贴图，合成一批 QUADS 一次画完。 */
   private static void drawIcons(MinecraftClient mc, List<StatusEffectInstance> effects, int x, int y) {
      boolean any = false;
      for (StatusEffectInstance instance : effects) {
         StatusEffect effect = effectOf(instance);
         if (effect != null && effect.hasIcon()) {
            any = true;
            break;
         }
      }
      if (!any) {
         return;
      }

      GlStateManager.enableTexture();
      boolean blendWasOn = GL11.glIsEnabled(GL11.GL_BLEND);
      GlStateManager.enableBlend();
      GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA,
            GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
      GlStateManager.color(1f, 1f, 1f, 1f);
      mc.getTextureManager().bindTexture(INVENTORY_TEXTURE);

      BufferBuilder buffer = TESS.getBuffer();
      buffer.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE);
      for (int i = 0; i < effects.size(); i++) {
         StatusEffect effect = effectOf(effects.get(i));
         if (effect == null || !effect.hasIcon()) {
            continue;
         }
         int level = effect.getIconLevel();
         float u0 = (float)(level % 8 * 18) / 256f;
         float v0 = (float)(198 + level / 8 * 18) / 256f;
         float u1 = u0 + 18f / 256f;
         float v1 = v0 + 18f / 256f;
         float x0 = (float)x;
         float y0 = (float)(y + i * ROW_H);
         float x1 = x0 + (float)ICON;
         float y1 = y0 + (float)ICON;
         buffer.vertex(x0, y1, 0.0).texture(u0, v1).next();
         buffer.vertex(x1, y1, 0.0).texture(u1, v1).next();
         buffer.vertex(x1, y0, 0.0).texture(u1, v0).next();
         buffer.vertex(x0, y0, 0.0).texture(u0, v0).next();
      }
      TESS.draw();
      if (!blendWasOn) {
         GlStateManager.disableBlend();
      }
   }

   private static StatusEffect effectOf(StatusEffectInstance instance) {
      int id = instance.getEffectId();
      if (id < 0 || id >= StatusEffect.STATUS_EFFECTS.length) {
         return null;
      }
      return StatusEffect.STATUS_EFFECTS[id];
   }
}
