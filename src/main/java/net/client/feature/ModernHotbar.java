package net.client.feature;

import com.mojang.blaze3d.platform.GlStateManager;

import net.client.ClientConfig;
import net.client.ui.ClientTheme;
import net.client.ui.md3.render.Md3Canvas;
import net.client.util.Anim;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * 现代热键栏——Soar 的 ModernHotbarMod 移植（不依赖 NanoVG，用 Amethyst 自己的
 * Material 画布画圆角底板，再按原版方式摆物品）。
 *
 * <p>三种样式：</p>
 * <ul>
 *    <li><b>普通</b>：182×22 的黑色 39% 圆角条 + 投影，选中框用淡淡的白色；
 *        原版 Soar 这里选中框和底板同色（等于看不见），这里补了一点白，方便辨认。</li>
 *    <li><b>Soar</b>：主题色竖向渐变条，白色 55% 的选中框。</li>
 *    <li><b>Chill</b>：通栏（贴着屏幕两边）的深灰条，选中框浅灰，保留经验条。</li>
 * </ul>
 *
 * <p>物品仍由 {@link ItemRenderer} 画，坐标取 Soar 的
 * {@code x = 中心 - 88 + 20*槽位, y = 高度 - 23}，比原版高 4 像素。</p>
 */
public final class ModernHotbar {
   private static final Anim SELECT_ANIM = new Anim();
   private static final Md3Canvas CANVAS = new Md3Canvas();
   private static final int DESIGN_NORMAL = 0;
   private static final int DESIGN_SOAR = 1;
   private static final int DESIGN_CHILL = 2;

   private ModernHotbar() {
   }

   public static void render(InGameHud hud, Window window, float tickDelta) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!(mc.getCameraEntity() instanceof PlayerEntity)) {
         return;
      }
      PlayerEntity player = (PlayerEntity)mc.getCameraEntity();
      int sw = (int)window.getScaledWidth();
      int sh = (int)window.getScaledHeight();
      int center = sw / 2;
      int height = sh;
      int design = ClientConfig.hotbarDesign;
      int selected = player.inventory.selectedSlot;

      animateSelection(selected);

      int barX = center - 91;
      int barY = height - 22;
      int barW = 182;
      int barH = 22;

      // 1) 底板：1.0.3_27 起如果选了 Soar 面板样式，整条底板交给 HudTheme；
      //    否则继续用原来的 普通 / Soar / Chill 三种设计。
      int panelStyle = ClientConfig.hotbarPanelStyle;
      if (panelStyle != 0) {
         if (design == DESIGN_CHILL) {
            HudTheme.hudPanel(panelStyle, 0.0F, (float)(height - 22), (float)sw, 22.0F, 0.0F, 1.0F);
         } else {
            HudTheme.hudPanel(panelStyle, (float)barX, (float)barY, (float)barW, (float)barH, 6.0F, 1.0F);
         }
      } else {
         CANVAS.beginNoScale(sw, sh);
         switch (design) {
            case DESIGN_SOAR:
               CANVAS.shadow((float)barX, (float)barY, (float)barW, (float)barH, 6.0F, 8);
               // 1.0.3_30：Soar 布局 + 默认（无面板样式）也要跟随主题渐变。
               if (ClientConfig.gradientTheme) {
                  CANVAS.gradientRoundRect((float)barX, (float)barY, (float)barW, (float)barH,
                        6.0F, multiplyAlpha(ClientTheme.accent1(), 0.82F),
                        multiplyAlpha(ClientTheme.accent2(), 0.82F));
               } else {
                  CANVAS.roundRect((float)barX, (float)barY, (float)barW, (float)barH, 6.0F,
                        multiplyAlpha(ClientConfig.themeColor, 0.82F));
               }
               break;
            case DESIGN_CHILL:
               CANVAS.fill(0.0F, (float)(height - 22), (float)sw, 22.0F, 0xB4141414);
               break;
            default:
               CANVAS.shadow((float)barX, (float)barY, (float)barW, (float)barH, 6.0F, 8);
               CANVAS.roundRect((float)barX, (float)barY, (float)barW, (float)barH, 6.0F, 0x64000000);
               break;
         }
         CANVAS.end();
      }

      // 2) 选中框
      float selX;
      float selY;
      float selW = 22.0F;
      float selH = 22.0F;
      int selColor;
      if (design == DESIGN_CHILL) {
         selX = (float)(center - 91) + SELECT_ANIM.get() * 20.0F;
         selY = (float)(height - 22);
         selColor = panelStyle == 0 ? 0xB4E6E6E6
                 : (panelStyle == HudTheme.STYLE_LIGHT ? 0x64000000 : 0x8CFFFFFF);
      } else {
         selX = (float)(center - 91) + SELECT_ANIM.get() * 20.0F;
         selY = (float)(height - 22);
         selColor = panelStyle != 0
                 ? (panelStyle == HudTheme.STYLE_LIGHT ? 0x64000000 : 0x8CFFFFFF)
                 : (design == DESIGN_SOAR ? 0x8CFFFFFF : 0x1AFFFFFF);
      }
      CANVAS.beginNoScale(sw, sh);
      CANVAS.roundRect(selX, selY, selW, selH, 6.0F, selColor);
      CANVAS.end();

      // 3) 物品 + 数量/耐久
      ItemRenderer itemRenderer = mc.getItemRenderer();
      float oldZ = itemRenderer.zOffset;
      itemRenderer.zOffset = -90.0F;
      GlStateManager.enableRescaleNormal();
      GlStateManager.enableBlend();
      GlStateManager.blendFuncSeparate(770, 771, 1, 0);
      DiffuseLighting.enable();
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = player.inventory.main[slot];
         if (stack == null) {
            continue;
         }
         int x = center - 88 + slot * 20;
         // 底板已经下移到 height-22，物品跟着落在 22px 槽位正中（原版热键栏的位置）。
         int y = height - 19;
         float pop = (float)stack.pickupTick - tickDelta;
         if (pop > 0.0F) {
            GlStateManager.pushMatrix();
            float g = 1.0F + pop / 5.0F;
            GlStateManager.translate((float)(x + 8), (float)(y + 12), 0.0F);
            GlStateManager.scale(1.0F / g, (g + 1.0F) / 2.0F, 1.0F);
            GlStateManager.translate((float)(-(x + 8)), (float)(-(y + 12)), 0.0F);
         }
         itemRenderer.renderInGuiWithOverrides(stack, x, y);
         if (pop > 0.0F) {
            GlStateManager.popMatrix();
         }
         itemRenderer.renderGuiItemOverlay(mc.textRenderer, stack, x, y);
      }
      DiffuseLighting.disable();
      GlStateManager.disableRescaleNormal();
      GlStateManager.disableBlend();
      itemRenderer.zOffset = oldZ;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   /** 平滑选中框：Soar 用 SimpleAnimation 25 的速度追当前的槽位，关掉就是硬切。 */
   private static void animateSelection(int selected) {
      if (ClientConfig.hotbarSmooth) {
         SELECT_ANIM.set((float)selected, 25.0D);
      } else {
         SELECT_ANIM.setValue((float)selected);
      }
   }

   private static int multiplyAlpha(int argb, float scale) {
      int a = MathHelper.clamp((int)((float)(argb >>> 24 & 0xFF) * scale), 0, 255);
      return a << 24 | argb & 0xFFFFFF;
   }
}
