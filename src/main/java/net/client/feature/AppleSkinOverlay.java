package net.client.feature;

import java.util.Random;

import com.mojang.blaze3d.platform.GlStateManager;

import net.client.ClientConfig;
import net.client.mixin.DrawableHelperInvoker;
import net.client.mixin.FoodItemAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.Window;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

/**
 * 苹果皮肤（AppleSkin）——Soar 的 AppleSkinMod 移植。
 *
 * <p>原版饥饿条只显示「当前饱食度」，看不出手上这块食物吃下去能回多少。这里在饥饿条
 * 右侧空白处画：</p>
 * <ul>
 *    <li>饱和度覆盖（金色，可半格）；</li>
 *    <li>手持食物能补的饥饿值预览（闪烁，带 25% 的底纹）；</li>
 *    <li>河豚/腐肉之类带负面效果的食物用「腐坏」图标。</li>
 * </ul>
 * <p>图标的抖动偏移必须和原版 renderStatusBars 用同一个随机种子（ticks * 312871），
 * 否则预览会跟饥饿图标错位。</p>
 */
public final class AppleSkinOverlay {
   private static final net.minecraft.util.Identifier ICONS = new net.minecraft.util.Identifier("textures/gui/icons.png");
   private static final int ICON_SIZE = 9;
   private static final int ICON_START_OFFSET = 16;

   private static final Random RANDOM = new Random();
   private static final int[] OFFSET_X = new int[10];
   private static final int[] OFFSET_Y = new int[10];

   private static float unclampedFlash = 0.0F;
   private static float flashAlpha = 0.0F;
   private static byte alphaDir = 1;
   private static boolean logged;

   private AppleSkinOverlay() {
   }

   public static void tick() {
      unclampedFlash += alphaDir * 0.125F;
      if (unclampedFlash >= 1.5F) {
         alphaDir = -1;
      } else if (unclampedFlash <= -0.5F) {
         alphaDir = 1;
      }
      flashAlpha = Math.max(0.0F, Math.min(1.0F, unclampedFlash));
   }

   public static void render(InGameHud hud, Window window, int ticks) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.player == null) {
         return;
      }
      // 26.12.06_7：苹果皮并进热键栏分类后，饥饿条被隐藏时它也必须一起消失，
      // 不然原版饥饿条没了、身上的饱和度/预览图标还挂在同一行。
      if (!ClientConfig.appleSkin || !ClientConfig.statusFood) {
         return;
      }

      HungerManager hunger = mc.player.getHungerManager();
      int right = (int)window.getScaledWidth() / 2 + 91;
      int top = (int)window.getScaledHeight() - 39;

      // 饥饿条和预览都用原版图标表；这里显式绑定一次，避免受上一个 HUD 元素的影响。
      mc.getTextureManager().bindTexture(ICONS);
      GlStateManager.enableTexture();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

      // 和 Soar 完全一致：这里 top 传 0，偏移量本身相对饥饿条顶部保存。
      generateOffsets(right, 0, ticks, hunger);

      drawSaturationOverlay(hud, 0.0F, hunger.getSaturationLevel(), 0, hunger.getFoodLevel(), right, top, 1.0F, mc);

      ItemStack held = mc.player.getMainHandStack();
      if (held == null || !(held.getItem() instanceof FoodItem)) {
         unclampedFlash = 0.0F;
         flashAlpha = 0.0F;
         alphaDir = 1;
         return;
      }

      FoodItem food = (FoodItem)held.getItem();
      int foodHunger = food.getHungerPoints(held);
      float foodSaturationIncrement = foodHunger * food.getSaturation(held) * 2.0F;

      if (!logged) {
         logged = true;
         net.client.util.ClientLog.info("AppleSkin 运行中：food=" + hunger.getFoodLevel()
               + " saturation=" + hunger.getSaturationLevel() + " held=" + held.getItem().getTranslationKey()
               + " hunger+=" + foodHunger);
      }

      int newFoodValue = hunger.getFoodLevel() + foodHunger;
      float newSaturationValue = hunger.getSaturationLevel() + foodSaturationIncrement;
      float saturationGained = newSaturationValue > (float)newFoodValue
            ? (float)newFoodValue - hunger.getSaturationLevel()
            : foodSaturationIncrement;

      drawHungerOverlay(hud, foodHunger, hunger.getFoodLevel(), right, top, flashAlpha,
            isRottenFood(food, held), mc);
      drawSaturationOverlay(hud, saturationGained, hunger.getSaturationLevel(), foodHunger,
            hunger.getFoodLevel(), right, top, flashAlpha, mc);
   }

   /** 和原版 renderStatusBars 一致：只有饱和度见底时才跟着 ticks 抖动。 */
   private static void generateOffsets(int right, int top, int ticks, HungerManager hunger) {
      RANDOM.setSeed((long)ticks * 312871L);
      boolean animated = hunger.getSaturationLevel() <= 0.0F
            && ticks % (hunger.getFoodLevel() * 3 + 1) == 0;
      for (int i = 0; i < 10; i++) {
         int x = right - i * 8 - 9;
         int y = top;
         if (animated) {
            y += RANDOM.nextInt(3) - 1;
         }
         OFFSET_X[i] = x - right;
         // 与 Soar 的 IntPoint 一致：y 是相对 top 的偏移（调用处传 top=0）。
         OFFSET_Y[i] = y;
      }
   }

   private static void drawSaturationOverlay(InGameHud hud, float saturationGained, float saturationLevel,
            int hungerRestored, int foodLevel, int right, int top, float alpha, MinecraftClient mc) {
      if (saturationLevel + saturationGained < 0.0F) {
         return;
      }

      GlStateManager.enableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
      GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

      float modifiedSaturation = Math.max(0.0F, Math.min(20.0F, saturationLevel + saturationGained));
      int modifiedFood = Math.max(0, Math.min(20, foodLevel + hungerRestored));

      int startSaturationBar = 0;
      int endSaturationBar = (int)Math.ceil((double)(modifiedSaturation / 2.0F));
      if (saturationGained != 0.0F) {
         startSaturationBar = (int)Math.max(saturationLevel / 2.0F, 0.0F);
      }

      for (int i = startSaturationBar; i < endSaturationBar; i++) {
         int x = right + OFFSET_X[i];
         int y = top + OFFSET_Y[i];

         int v = 3 * ICON_SIZE;
         int u = ICON_START_OFFSET + 4 * ICON_SIZE;
         int ub = ICON_START_OFFSET + ICON_SIZE;

         if (hasHungerEffect(mc)) {
            u += 4 * ICON_SIZE;
         }

         int ubX = x;
         int ubIconSize = ICON_SIZE;

         if (i * 2 + 1 == (int)modifiedSaturation) {
            int half = ICON_SIZE / 2;
            ubX += half;
            ub += half;
            ubIconSize -= half;
         }

         if (i * 2 + 1 == modifiedFood) {
            u += ICON_SIZE;
         }

         // 和 Soar 一致：先垫金色饱和度图标，再用原色饥饿图标盖回去。
         // 之前反过来的顺序会用半透明金色罩住整条饥饿条，满饥饿时看起来发暗发脏。
         GlStateManager.color(0.75F, 0.65F, 0.0F, alpha);
         drawIcon(hud, ubX, y, ub, v, ubIconSize, ICON_SIZE);

         if (modifiedSaturation > (float)modifiedFood) {
            continue;
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
         drawIcon(hud, x, y, u, v, ICON_SIZE, ICON_SIZE);
      }

      GlStateManager.disableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static void drawHungerOverlay(InGameHud hud, int hungerRestored, int foodLevel, int right, int top,
            float alpha, boolean rotten, MinecraftClient mc) {
      if (hungerRestored <= 0) {
         return;
      }

      GlStateManager.enableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
      GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

      int modifiedFood = Math.max(0, Math.min(20, foodLevel + hungerRestored));
      int startFoodBars = Math.max(0, foodLevel / 2);
      int endFoodBars = (int)Math.ceil((double)(modifiedFood / 2.0F));
      int i = startFoodBars;

      while (i < endFoodBars) {
         int x = right + OFFSET_X[i];
         int y = top + OFFSET_Y[i];

         int v = 3 * ICON_SIZE;
         int u = ICON_START_OFFSET + 4 * ICON_SIZE;
         int ub = ICON_START_OFFSET + ICON_SIZE;

         if (rotten) {
            u += 4 * ICON_SIZE;
            ub += 12 * ICON_SIZE;
         }

         if (i * 2 + 1 == modifiedFood) {
            u += ICON_SIZE;
         }

         GlStateManager.color(1.0F, 1.0F, 1.0F, alpha * 0.25F);
         drawIcon(hud, x, y, ub, v, ICON_SIZE, ICON_SIZE);
         GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
         drawIcon(hud, x, y, u, v, ICON_SIZE, ICON_SIZE);
         i++;
      }

      GlStateManager.disableBlend();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static boolean hasHungerEffect(MinecraftClient mc) {
      for (StatusEffectInstance effect : mc.player.getStatusEffectInstances()) {
         if (effect.getEffectId() == StatusEffect.HUNGER.getId()) {
            return true;
         }
      }
      return false;
   }

   /** 走 DrawableHelper 的实例方法（InGameHud 继承了它），坐标同样是 GUI 缩放后的坐标。 */
   private static void drawIcon(InGameHud hud, int x, int y, int u, int v, int width, int height) {
      ((DrawableHelperInvoker)(Object)hud).client$drawTexture(x, y, u, v, width, height);
   }

   /** 带负面效果的食物（腐肉、河豚、蜘蛛眼……）在原版贴图里用另一套「腐坏」图标。 */
   private static boolean isRottenFood(FoodItem food, ItemStack stack) {
      int effectId = ((FoodItemAccessor)(Object)food).client$statusEffectId();
      if (effectId < 0 || effectId >= StatusEffect.STATUS_EFFECTS.length) {
         return false;
      }
      StatusEffect effect = StatusEffect.STATUS_EFFECTS[effectId];
      return effect != null && effect.isNegative();
   }
}
