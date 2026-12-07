package net.client.settings;

import com.amethyst.blur.Blur;
import net.client.ClientConfig;
import net.client.ime.ImeBridge;
import net.client.ui.md3.render.Md3Canvas;

/**
 * 1.0.2_2：把 ClientScreen 里那一大坨「按下标取/改设置值」的逻辑搬出来。
 *
 * 原来这些 switch 全部塞在 ClientScreen（两千多行）里，改一个设置要在一屏代码里
 * 上下翻。它们其实跟界面绘制毫无关系，只依赖 ClientConfig 与 SettingsSpec，
 * 所以独立成一个无状态工具类：界面只管画，取值/写值统一走这里。
 */
public final class SettingsValues {
   public static boolean isOn(int key) {
      switch (key) {
         case SettingsSpec.FOV_ON: return ClientConfig.fovClient;
         case SettingsSpec.GLINT_ON: return ClientConfig.customGlint;
         case SettingsSpec.FOG_ON: return ClientConfig.fogModify;
         case SettingsSpec.HL_ON: return ClientConfig.highlightBlock;
         case SettingsSpec.NAME_ON: return ClientConfig.selfNameTag;
         case SettingsSpec.WEATHER_ROOF: return ClientConfig.weatherThroughBlocks;
         case SettingsSpec.RAW_INPUT: return ClientConfig.rawInput;
         case SettingsSpec.TIME_ON: return ClientConfig.timeOverride;
         case SettingsSpec.BLUR_ON: return ClientConfig.motionBlur;
         case SettingsSpec.HURT_ON: return ClientConfig.hurtColorOn;
         case SettingsSpec.DROP_ON: return ClientConfig.realDrops;
         case SettingsSpec.CROSSHAIR_ON: return ClientConfig.customCrosshair;
         case SettingsSpec.NO_HURT: return ClientConfig.noHurtCam;
         case SettingsSpec.FULLBRIGHT: return ClientConfig.fullbright;
         case SettingsSpec.MIN_BOB: return ClientConfig.minimalBobbing;
         case SettingsSpec.AUTO_SPRINT: return ClientConfig.autoSprint;
         case SettingsSpec.CHAT_VISIBLE: return !ClientConfig.chatVisible; // 反向：开关亮起表示隐藏
         case SettingsSpec.SCORE_VISIBLE: return ClientConfig.hideScoreboard;
         case SettingsSpec.SCORE_NO_NUMBERS: return ClientConfig.hideScoreNumbers;
         case SettingsSpec.SCORE_CUSTOM: return ClientConfig.scoreboardCustom;
         case SettingsSpec.LEFT_HANDED: return ClientConfig.leftHanded;
         case SettingsSpec.BLOCKHIT_ON: return ClientConfig.blockHitAnim;
         case SettingsSpec.HEART_BLINK: return ClientConfig.hurtBlinkOff;
         case SettingsSpec.AF_ON: return ClientConfig.afterimage;
         case SettingsSpec.AF_SELF: return ClientConfig.afterimageSelf;
         case SettingsSpec.FREELOOK_ON: return ClientConfig.freelook;
         case SettingsSpec.DROP_REST: return ClientConfig.dropRest;
         case SettingsSpec.UI_OVERRIDE: return ClientConfig.uiOverride;
         case SettingsSpec.MODERN_FONT: return ClientConfig.modernFont;
         case SettingsSpec.FONT_SHADOW: return ClientConfig.fontShadow;
         case SettingsSpec.PAUSE_GAME: return ClientConfig.pauseGameInSettings;
         case SettingsSpec.CUSTOM_SELF_NAME: return ClientConfig.customSelfName;
         case SettingsSpec.BLUR_CHAT: return com.amethyst.blur.Blur.chatBlurValue();
         case SettingsSpec.HIDE_PARTICLES: return ClientConfig.hideOwnParticles;
         case SettingsSpec.PARTICLE_ON: return ClientConfig.customParticles;
         case SettingsSpec.IME_FIX: return ClientConfig.imeFix;
         case SettingsSpec.MINING_PARTICLES: return ClientConfig.hideMiningParticles;
         case SettingsSpec.SPRINT_PARTICLES: return ClientConfig.hideSprintParticles;
         case SettingsSpec.FOV_SMOOTH: return ClientConfig.fovSmooth;
         case SettingsSpec.FOV_SPRINT_ON: return ClientConfig.fovSprintOn;
         case SettingsSpec.FOV_SPEED_ON: return ClientConfig.fovSpeedOn;
         case SettingsSpec.FOV_SLOW_ON: return ClientConfig.fovSlowOn;
         case SettingsSpec.FOV_FLY_ON: return ClientConfig.fovFlyOn;
         case SettingsSpec.FOV_AIM_ON: return ClientConfig.fovAimOn;
         case SettingsSpec.FOV_WATER_ON: return ClientConfig.fovWaterOn;
         case SettingsSpec.APPLE_ON: return ClientConfig.appleSkin;
         case SettingsSpec.BLOOD_ON: return ClientConfig.bloodParticles;
         case SettingsSpec.BLOOD_SOUND: return ClientConfig.bloodSound;
         case SettingsSpec.BREAD_ON: return ClientConfig.breadcrumbs;
         case SettingsSpec.JUMP_ON: return ClientConfig.jumpCircle;
         case SettingsSpec.KILL_ON: return ClientConfig.killEffects;
         case SettingsSpec.KILL_SOUND: return ClientConfig.killEffectSound;
         case SettingsSpec.SLOW_SWING: return ClientConfig.slowSwing;
         case SettingsSpec.CLICK_EFFECT: return ClientConfig.clickEffect;
         case SettingsSpec.HOTBAR_ON: return ClientConfig.modernHotbar;
         case SettingsSpec.HOTBAR_SMOOTH: return ClientConfig.hotbarSmooth;
         case SettingsSpec.STATUS_ON: return !ClientConfig.statusBarsOn;
         case SettingsSpec.STATUS_ARMOR: return !ClientConfig.statusArmor;
         case SettingsSpec.STATUS_EXP: return !ClientConfig.statusExp;
         case SettingsSpec.STATUS_HEALTH: return !ClientConfig.statusHealth;
         case SettingsSpec.STATUS_FOOD: return !ClientConfig.statusFood;
         case SettingsSpec.STATUS_AIR: return !ClientConfig.statusAir;
         case SettingsSpec.CHAT_HEIGHT_FIX: return ClientConfig.chatHeightFix;
         case SettingsSpec.HL_ANIM: return ClientConfig.hlAnim;
         case SettingsSpec.INV_ANIM: return ClientConfig.invAnimation;
         case SettingsSpec.INV_POTION: return ClientConfig.invPreventPotion;
         case SettingsSpec.INV_PARTICLE: return ClientConfig.uiParticles;
         case SettingsSpec.OLD_ROD: return ClientConfig.oldRod;
         case SettingsSpec.OLD_SNEAK: return ClientConfig.oldSneak;
         case SettingsSpec.OLD_ARMOR: return ClientConfig.oldArmor;
         case SettingsSpec.OLD_PUSH: return ClientConfig.oldPush;
         case SettingsSpec.HL_DEPTH: return ClientConfig.hlDepth;
         case SettingsSpec.POTION_HUD: return ClientConfig.potionHud;
         case SettingsSpec.COMBO_HUD: return ClientConfig.comboHud;
         case SettingsSpec.CPS_HUD: return ClientConfig.cpsHud;
         case SettingsSpec.COMPASS_HUD: return ClientConfig.compassHud;
         case SettingsSpec.KEYS_HUD: return ClientConfig.keysHud;
         case SettingsSpec.ARMOR_HUD: return ClientConfig.armorHud;
         case SettingsSpec.FPS_HUD: return ClientConfig.fpsHud;
         case SettingsSpec.FPS_SPOOF: return ClientConfig.fpsSpoof;
         case SettingsSpec.FPS_DUAL: return ClientConfig.fpsDual;
         case SettingsSpec.COMBO_COLON: return ClientConfig.comboColon;
         case SettingsSpec.CPS_COLON: return ClientConfig.cpsColon;
         case SettingsSpec.FPS_COLON: return ClientConfig.fpsColon;
         default: return false;
      }
   }

   public static void toggle(int key) {
      switch (key) {
         case SettingsSpec.FOV_ON: ClientConfig.fovClient = !ClientConfig.fovClient; break;
         case SettingsSpec.GLINT_ON: ClientConfig.customGlint = !ClientConfig.customGlint; break;
         case SettingsSpec.FOG_ON: ClientConfig.fogModify = !ClientConfig.fogModify; break;
         case SettingsSpec.HL_ON: ClientConfig.highlightBlock = !ClientConfig.highlightBlock; break;
         case SettingsSpec.NAME_ON: ClientConfig.selfNameTag = !ClientConfig.selfNameTag; break;
         case SettingsSpec.WEATHER_ROOF: ClientConfig.weatherThroughBlocks = !ClientConfig.weatherThroughBlocks; break;
         case SettingsSpec.RAW_INPUT: ClientConfig.rawInput = !ClientConfig.rawInput; break;
         case SettingsSpec.TIME_ON: ClientConfig.timeOverride = !ClientConfig.timeOverride; break;
         case SettingsSpec.BLUR_ON: ClientConfig.motionBlur = !ClientConfig.motionBlur; break;
         case SettingsSpec.HURT_ON: ClientConfig.hurtColorOn = !ClientConfig.hurtColorOn; break;
         case SettingsSpec.DROP_ON: ClientConfig.realDrops = !ClientConfig.realDrops; break;
         case SettingsSpec.CROSSHAIR_ON: ClientConfig.customCrosshair = !ClientConfig.customCrosshair; break;
         case SettingsSpec.NO_HURT: ClientConfig.noHurtCam = !ClientConfig.noHurtCam; break;
         case SettingsSpec.FULLBRIGHT: ClientConfig.fullbright = !ClientConfig.fullbright; break;
         case SettingsSpec.MIN_BOB: ClientConfig.minimalBobbing = !ClientConfig.minimalBobbing; break;
         case SettingsSpec.AUTO_SPRINT: ClientConfig.autoSprint = !ClientConfig.autoSprint; break;
         case SettingsSpec.CHAT_VISIBLE: ClientConfig.chatVisible = !ClientConfig.chatVisible; break; // 默认 chatVisible=true，即“隐藏聊天栏”默认关闭
         case SettingsSpec.SCORE_VISIBLE: ClientConfig.hideScoreboard = !ClientConfig.hideScoreboard; break;
         case SettingsSpec.SCORE_NO_NUMBERS: ClientConfig.hideScoreNumbers = !ClientConfig.hideScoreNumbers; break;
         case SettingsSpec.SCORE_CUSTOM: ClientConfig.scoreboardCustom = !ClientConfig.scoreboardCustom; break;
         case SettingsSpec.LEFT_HANDED: ClientConfig.leftHanded = !ClientConfig.leftHanded; break;
         case SettingsSpec.BLOCKHIT_ON: ClientConfig.blockHitAnim = !ClientConfig.blockHitAnim; break;
         case SettingsSpec.HEART_BLINK: ClientConfig.hurtBlinkOff = !ClientConfig.hurtBlinkOff; break;
         case SettingsSpec.AF_ON: ClientConfig.afterimage = !ClientConfig.afterimage; break;
         case SettingsSpec.AF_SELF: ClientConfig.afterimageSelf = !ClientConfig.afterimageSelf; break;
         case SettingsSpec.FREELOOK_ON: ClientConfig.freelook = !ClientConfig.freelook; break;
         case SettingsSpec.DROP_REST: ClientConfig.dropRest = !ClientConfig.dropRest; break;
         case SettingsSpec.UI_OVERRIDE: ClientConfig.uiOverride = !ClientConfig.uiOverride; ClientConfig.save(); break;
         case SettingsSpec.MODERN_FONT: ClientConfig.modernFont = !ClientConfig.modernFont; break;
         case SettingsSpec.FONT_SHADOW: ClientConfig.fontShadow = !ClientConfig.fontShadow; break;
         case SettingsSpec.PAUSE_GAME: ClientConfig.pauseGameInSettings = !ClientConfig.pauseGameInSettings; break;
         case SettingsSpec.CUSTOM_SELF_NAME: ClientConfig.customSelfName = !ClientConfig.customSelfName; break;
         case SettingsSpec.BLUR_CHAT: com.amethyst.blur.Blur.setChatBlur(!com.amethyst.blur.Blur.chatBlurValue()); break;
         case SettingsSpec.HIDE_PARTICLES: ClientConfig.hideOwnParticles = !ClientConfig.hideOwnParticles; break;
         case SettingsSpec.PARTICLE_ON: ClientConfig.customParticles = !ClientConfig.customParticles; break;
         case SettingsSpec.IME_FIX:
            ClientConfig.imeFix = !ClientConfig.imeFix;
            ImeBridge.onConfigChanged();
            break;
         case SettingsSpec.MINING_PARTICLES: ClientConfig.hideMiningParticles = !ClientConfig.hideMiningParticles; break;
         case SettingsSpec.SPRINT_PARTICLES: ClientConfig.hideSprintParticles = !ClientConfig.hideSprintParticles; break;
         case SettingsSpec.FOV_SMOOTH: ClientConfig.fovSmooth = !ClientConfig.fovSmooth; break;
         case SettingsSpec.FOV_SPRINT_ON: ClientConfig.fovSprintOn = !ClientConfig.fovSprintOn; break;
         case SettingsSpec.FOV_SPEED_ON: ClientConfig.fovSpeedOn = !ClientConfig.fovSpeedOn; break;
         case SettingsSpec.FOV_SLOW_ON: ClientConfig.fovSlowOn = !ClientConfig.fovSlowOn; break;
         case SettingsSpec.FOV_FLY_ON: ClientConfig.fovFlyOn = !ClientConfig.fovFlyOn; break;
         case SettingsSpec.FOV_AIM_ON: ClientConfig.fovAimOn = !ClientConfig.fovAimOn; break;
         case SettingsSpec.FOV_WATER_ON: ClientConfig.fovWaterOn = !ClientConfig.fovWaterOn; break;
         case SettingsSpec.APPLE_ON: ClientConfig.appleSkin = !ClientConfig.appleSkin; break;
         case SettingsSpec.BLOOD_ON: ClientConfig.bloodParticles = !ClientConfig.bloodParticles; break;
         case SettingsSpec.BLOOD_SOUND: ClientConfig.bloodSound = !ClientConfig.bloodSound; break;
         case SettingsSpec.BREAD_ON: ClientConfig.breadcrumbs = !ClientConfig.breadcrumbs; break;
         case SettingsSpec.JUMP_ON: ClientConfig.jumpCircle = !ClientConfig.jumpCircle; break;
         case SettingsSpec.KILL_ON: ClientConfig.killEffects = !ClientConfig.killEffects; break;
         case SettingsSpec.KILL_SOUND: ClientConfig.killEffectSound = !ClientConfig.killEffectSound; break;
         case SettingsSpec.SLOW_SWING: ClientConfig.slowSwing = !ClientConfig.slowSwing; break;
         case SettingsSpec.CLICK_EFFECT: ClientConfig.clickEffect = !ClientConfig.clickEffect; break;
         case SettingsSpec.HOTBAR_ON: ClientConfig.modernHotbar = !ClientConfig.modernHotbar; break;
         case SettingsSpec.HOTBAR_SMOOTH: ClientConfig.hotbarSmooth = !ClientConfig.hotbarSmooth; break;
         case SettingsSpec.STATUS_ON: ClientConfig.statusBarsOn = !ClientConfig.statusBarsOn; break;
         case SettingsSpec.STATUS_ARMOR: ClientConfig.statusArmor = !ClientConfig.statusArmor; break;
         case SettingsSpec.STATUS_EXP: ClientConfig.statusExp = !ClientConfig.statusExp; break;
         case SettingsSpec.STATUS_HEALTH: ClientConfig.statusHealth = !ClientConfig.statusHealth; break;
         case SettingsSpec.STATUS_FOOD: ClientConfig.statusFood = !ClientConfig.statusFood; break;
         case SettingsSpec.STATUS_AIR: ClientConfig.statusAir = !ClientConfig.statusAir; break;
         case SettingsSpec.CHAT_HEIGHT_FIX: ClientConfig.chatHeightFix = !ClientConfig.chatHeightFix; break;
         case SettingsSpec.HL_ANIM: ClientConfig.hlAnim = !ClientConfig.hlAnim; break;
         case SettingsSpec.INV_ANIM: ClientConfig.invAnimation = !ClientConfig.invAnimation; break;
         case SettingsSpec.INV_POTION: ClientConfig.invPreventPotion = !ClientConfig.invPreventPotion; break;
         case SettingsSpec.INV_PARTICLE: ClientConfig.uiParticles = !ClientConfig.uiParticles; break;
         case SettingsSpec.OLD_ROD: ClientConfig.oldRod = !ClientConfig.oldRod; break;
         case SettingsSpec.OLD_SNEAK: ClientConfig.oldSneak = !ClientConfig.oldSneak; break;
         case SettingsSpec.OLD_ARMOR: ClientConfig.oldArmor = !ClientConfig.oldArmor; break;
         case SettingsSpec.OLD_PUSH: ClientConfig.oldPush = !ClientConfig.oldPush; break;
         case SettingsSpec.HL_DEPTH: ClientConfig.hlDepth = !ClientConfig.hlDepth; break;
         case SettingsSpec.POTION_HUD: ClientConfig.potionHud = !ClientConfig.potionHud; break;
         case SettingsSpec.COMBO_HUD: ClientConfig.comboHud = !ClientConfig.comboHud; break;
         case SettingsSpec.CPS_HUD: ClientConfig.cpsHud = !ClientConfig.cpsHud; break;
         case SettingsSpec.COMPASS_HUD: ClientConfig.compassHud = !ClientConfig.compassHud; break;
         case SettingsSpec.KEYS_HUD: ClientConfig.keysHud = !ClientConfig.keysHud; break;
         case SettingsSpec.ARMOR_HUD: ClientConfig.armorHud = !ClientConfig.armorHud; break;
         case SettingsSpec.FPS_HUD: ClientConfig.fpsHud = !ClientConfig.fpsHud; break;
         case SettingsSpec.FPS_SPOOF: ClientConfig.fpsSpoof = !ClientConfig.fpsSpoof; break;
         case SettingsSpec.FPS_DUAL: ClientConfig.fpsDual = !ClientConfig.fpsDual; break;
         case SettingsSpec.COMBO_COLON: ClientConfig.comboColon = !ClientConfig.comboColon; break;
         case SettingsSpec.CPS_COLON: ClientConfig.cpsColon = !ClientConfig.cpsColon; break;
         case SettingsSpec.FPS_COLON: ClientConfig.fpsColon = !ClientConfig.fpsColon; break;
         default: break;
      }
   }

   /**
    * 拖动中的预览文本：UI 窗口尺寸松手才提交，但数字必须跟着滑块实时变，
    * 否则用户没法知道自己正在调到多少。
    */
   public static String previewText(int key, float norm) {
      if (key == SettingsSpec.UI_SCALE) {
         float v = minOf(key) + norm * (maxOf(key) - minOf(key));
         return String.format(java.util.Locale.US, "%.2fx", v);
      }
      return valueText(key);
   }

   public static String valueText(int key) {
      switch (key) {
         case SettingsSpec.FOV_GLOBAL: return String.format(java.util.Locale.US, "%.0f%%", ClientConfig.fovGlobal * 100f);
         case SettingsSpec.FOV_SPRINT: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovSprint);
         case SettingsSpec.FOV_SPEED: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovSpeed);
         case SettingsSpec.FOV_SLOW: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovSlow);
         case SettingsSpec.FOV_FLY: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovFly);
         case SettingsSpec.FOV_AIM: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovAim);
         case SettingsSpec.FOV_WATER: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovWater);
         case SettingsSpec.FOV_BASE: return String.format(java.util.Locale.US, "%.0f", ClientConfig.fovBase);
         case SettingsSpec.FOG_DENSITY: return String.format(java.util.Locale.US, "%.2f", ClientConfig.fogDensity);
         case SettingsSpec.TIME_TICKS: return ticksToClock(ClientConfig.timeTicks);
         case SettingsSpec.BLUR_AMOUNT: return String.format(java.util.Locale.US, "%.0f%%", ClientConfig.blurAmount * 100f);
         case SettingsSpec.SCREEN_DIM: return com.amethyst.blur.Blur.radiusValue() + "%";
         case SettingsSpec.PANEL_OPACITY: return ClientConfig.panelOpacity + "%";
         case SettingsSpec.UI_SCALE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.uiScale);
         case SettingsSpec.FADE_TIME: return com.amethyst.blur.Blur.fadeTimeValue() + " ms";
         case SettingsSpec.AF_LIFE: return ClientConfig.afterimageLife + " ms";
         case SettingsSpec.AF_STR: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.afterimageStrength);
         case SettingsSpec.AF_LAYERS: return Integer.toString(ClientConfig.afterimageLayers);
         case SettingsSpec.CHAT_HUD_SCALE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.chatHudScale);
         case SettingsSpec.SCORE_HUD_SCALE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.scoreHudScale);
         case SettingsSpec.POTION_HUD_SCALE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.potionHudScale);
         case SettingsSpec.COMBO_SIZE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.comboHudScale);
         case SettingsSpec.CPS_SIZE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.cpsHudScale);
         case SettingsSpec.COMPASS_SIZE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.compassHudScale);
         case SettingsSpec.KEYS_SIZE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.keysHudScale);
         case SettingsSpec.ARMOR_SIZE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.armorHudScale);
         case SettingsSpec.FPS_SIZE: return String.format(java.util.Locale.US, "%.2fx", ClientConfig.fpsHudScale);
         case SettingsSpec.FPS_SPOOF_MULT: return spoofText(ClientConfig.fpsSpoofMult);
         case SettingsSpec.FIRE_HEIGHT: return ClientConfig.fireHeight + "%";
         case SettingsSpec.HAND_FWD: return handText(ClientConfig.handForward);
         case SettingsSpec.HAND_RIGHT: return handText(ClientConfig.handRight);
         case SettingsSpec.HAND_UP: return handText(ClientConfig.handUp);
         case SettingsSpec.CRIT_MULT: return String.format(java.util.Locale.US, "%.1fx", ClientConfig.critParticleMultiplier);
         case SettingsSpec.SHARP_MULT: return String.format(java.util.Locale.US, "%.1fx", ClientConfig.sharpParticleMultiplier);
         case SettingsSpec.BREAD_TIME: return ClientConfig.breadcrumbTime + " s";
         case SettingsSpec.KILL_MULT: return String.format(java.util.Locale.US, "%.1fx", (float)ClientConfig.killEffectMultiplier);
         case SettingsSpec.SLOW_SWING_DELAY: return String.format(java.util.Locale.US, "%.0f tick", (float)ClientConfig.slowSwingDelay);
         case SettingsSpec.HL_FILL_ALPHA: return String.format(java.util.Locale.US, "%.0f%%", ClientConfig.hlFillAlpha * 100f);
         case SettingsSpec.HL_OUTLINE_ALPHA: return String.format(java.util.Locale.US, "%.0f%%", ClientConfig.hlOutlineAlpha * 100f);
         case SettingsSpec.HL_WIDTH: return String.format(java.util.Locale.US, "%.1f", ClientConfig.hlWidth);
         case SettingsSpec.BREAD_SPACING: return String.format(java.util.Locale.US, "%.1f", ClientConfig.breadcrumbSpacing);
         case SettingsSpec.BLOOD_MULT: return Integer.toString(ClientConfig.bloodMultiplier);
         default: return "";
      }
   }

   /** 伪装倍率：1.00x 是原样，其余显示两位小数。 */
   public static String spoofText(float v) {
      return String.format(java.util.Locale.US, "%.2fx", v);
   }

   public static String handText(float v) {
      return Math.abs(v) < 0.001f ? "0.00" : String.format(java.util.Locale.US, "%+.2f", v);
   }

   public static float minOf(int key) {
      switch (key) {
         case SettingsSpec.FOV_GLOBAL: return 0.5f;
         case SettingsSpec.FOV_SPRINT: case SettingsSpec.FOV_SPEED: case SettingsSpec.FOV_SLOW: case SettingsSpec.FOV_FLY: case SettingsSpec.FOV_AIM: case SettingsSpec.FOV_WATER: return 10f;
         case SettingsSpec.FOV_BASE: return 30f;
         case SettingsSpec.FOG_DENSITY: return 0.5f;
         case SettingsSpec.TIME_TICKS: return 0f;
         case SettingsSpec.BLUR_AMOUNT: return 0.0f;
         case SettingsSpec.SCREEN_DIM: return 0f;
         case SettingsSpec.PANEL_OPACITY: return 0f;
         case SettingsSpec.UI_SCALE: return 0.1f;
         case SettingsSpec.FADE_TIME: return 0f;
         case SettingsSpec.AF_LIFE: return 200f;
         case SettingsSpec.AF_STR: return 0.2f;
         case SettingsSpec.AF_LAYERS: return 0f;
         case SettingsSpec.FIRE_HEIGHT: return 0f;
         case SettingsSpec.HAND_FWD: case SettingsSpec.HAND_RIGHT: case SettingsSpec.HAND_UP: return -2f;
         case SettingsSpec.CRIT_MULT: case SettingsSpec.SHARP_MULT: return 0f;
         case SettingsSpec.BREAD_TIME: return 1f;
         case SettingsSpec.KILL_MULT: return 1f;
         case SettingsSpec.SLOW_SWING_DELAY: return 2f;
         case SettingsSpec.HL_FILL_ALPHA: case SettingsSpec.HL_OUTLINE_ALPHA: return 0f;
         case SettingsSpec.HL_WIDTH: return 1f;
         case SettingsSpec.BREAD_SPACING: return 0.1f;
         case SettingsSpec.BLOOD_MULT: return 1f;
         case SettingsSpec.CHAT_HUD_SCALE: case SettingsSpec.SCORE_HUD_SCALE: case SettingsSpec.POTION_HUD_SCALE: return 0.01f;
         case SettingsSpec.COMBO_SIZE: case SettingsSpec.CPS_SIZE:
         case SettingsSpec.COMPASS_SIZE: case SettingsSpec.KEYS_SIZE: return 0.01f;
         case SettingsSpec.ARMOR_SIZE: case SettingsSpec.FPS_SIZE: return 0.01f;
         case SettingsSpec.FPS_SPOOF_MULT: return 0.5f;
         default: return 0f;
      }
   }

   public static float maxOf(int key) {
      switch (key) {
         case SettingsSpec.FOV_GLOBAL: return 1.5f;
         case SettingsSpec.FOV_SPRINT: case SettingsSpec.FOV_SPEED: case SettingsSpec.FOV_SLOW: case SettingsSpec.FOV_FLY: case SettingsSpec.FOV_AIM: case SettingsSpec.FOV_WATER: return 160f;
         case SettingsSpec.FOV_BASE: return 110f;
         case SettingsSpec.FOG_DENSITY: return 30f;
         case SettingsSpec.TIME_TICKS: return 23999f;
         case SettingsSpec.BLUR_AMOUNT: return 1f;
         case SettingsSpec.SCREEN_DIM: return 1f;
         case SettingsSpec.PANEL_OPACITY: return 100f;
         case SettingsSpec.UI_SCALE: return 2f;
         case SettingsSpec.FADE_TIME: return 800f;
         case SettingsSpec.AF_LIFE: return 4000f;
         case SettingsSpec.AF_STR: return 2f;
         case SettingsSpec.AF_LAYERS: return 10f;
         case SettingsSpec.FIRE_HEIGHT: return 100f;
         case SettingsSpec.HAND_FWD: case SettingsSpec.HAND_RIGHT: case SettingsSpec.HAND_UP: return 2f;
         case SettingsSpec.CRIT_MULT: case SettingsSpec.SHARP_MULT: return 5f;
         case SettingsSpec.BREAD_TIME: return 150f;
         case SettingsSpec.KILL_MULT: return 10f;
         case SettingsSpec.SLOW_SWING_DELAY: return 20f;
         case SettingsSpec.HL_FILL_ALPHA: case SettingsSpec.HL_OUTLINE_ALPHA: return 1f;
         case SettingsSpec.HL_WIDTH: return 10f;
         case SettingsSpec.BREAD_SPACING: return 8f;
         case SettingsSpec.BLOOD_MULT: return 10f;
         case SettingsSpec.CHAT_HUD_SCALE: case SettingsSpec.SCORE_HUD_SCALE: case SettingsSpec.POTION_HUD_SCALE: return 2f;
         case SettingsSpec.COMBO_SIZE: case SettingsSpec.CPS_SIZE:
         case SettingsSpec.COMPASS_SIZE: case SettingsSpec.KEYS_SIZE: return 2f;
         case SettingsSpec.ARMOR_SIZE: case SettingsSpec.FPS_SIZE: return 2f;
         case SettingsSpec.FPS_SPOOF_MULT: return 10f;
         default: return 1f;
      }
   }

   public static float stepOf(int key) {
      switch (key) {
         case SettingsSpec.FOV_GLOBAL: case SettingsSpec.BLUR_AMOUNT: case SettingsSpec.SCREEN_DIM: return 0.01f;
         case SettingsSpec.FOG_DENSITY: return 0.1f;
         case SettingsSpec.TIME_TICKS: return 100f;
         case SettingsSpec.AF_LIFE: return 10f;
         case SettingsSpec.PANEL_OPACITY: return 1f;
         case SettingsSpec.UI_SCALE: return 0.05f;
         case SettingsSpec.FADE_TIME: return 10f;
         case SettingsSpec.FIRE_HEIGHT: return 1f;
         case SettingsSpec.AF_STR: case SettingsSpec.CRIT_MULT: case SettingsSpec.SHARP_MULT: return 0.01f;
         case SettingsSpec.HAND_FWD: case SettingsSpec.HAND_RIGHT: case SettingsSpec.HAND_UP: return 0.01f;
         case SettingsSpec.BREAD_TIME: case SettingsSpec.KILL_MULT: return 1f;
         case SettingsSpec.SLOW_SWING_DELAY: return 1f;
         case SettingsSpec.HL_FILL_ALPHA: case SettingsSpec.HL_OUTLINE_ALPHA: return 0.01f;
         case SettingsSpec.HL_WIDTH: return 0.1f;
         case SettingsSpec.BREAD_SPACING: return 0.1f;
         case SettingsSpec.BLOOD_MULT: return 1f;
         case SettingsSpec.COMBO_SIZE: case SettingsSpec.CPS_SIZE:
         case SettingsSpec.COMPASS_SIZE: case SettingsSpec.KEYS_SIZE: return 0.01f;
         case SettingsSpec.CHAT_HUD_SCALE: case SettingsSpec.SCORE_HUD_SCALE: case SettingsSpec.POTION_HUD_SCALE: return 0.01f;
         case SettingsSpec.ARMOR_SIZE: case SettingsSpec.FPS_SIZE: return 0.01f;
         case SettingsSpec.FPS_SPOOF_MULT: return 0.01f;
         default: return 1f;
      }
   }

   public static float valueOf(int key) {
      switch (key) {
         case SettingsSpec.FOV_GLOBAL: return ClientConfig.fovGlobal;
         case SettingsSpec.FOV_SPRINT: return ClientConfig.fovSprint;
         case SettingsSpec.FOV_SPEED: return ClientConfig.fovSpeed;
         case SettingsSpec.FOV_SLOW: return ClientConfig.fovSlow;
         case SettingsSpec.FOV_FLY: return ClientConfig.fovFly;
         case SettingsSpec.FOV_AIM: return ClientConfig.fovAim;
         case SettingsSpec.FOV_WATER: return ClientConfig.fovWater;
         case SettingsSpec.FOV_BASE: return ClientConfig.fovBase;
         case SettingsSpec.FOG_DENSITY: return ClientConfig.fogDensity;
         case SettingsSpec.TIME_TICKS: return ClientConfig.timeTicks;
         case SettingsSpec.BLUR_AMOUNT: return ClientConfig.blurAmount;
         case SettingsSpec.SCREEN_DIM: return com.amethyst.blur.Blur.radiusValue() / 100f;
         case SettingsSpec.PANEL_OPACITY: return ClientConfig.panelOpacity;
         case SettingsSpec.UI_SCALE: return ClientConfig.uiScale;
         case SettingsSpec.FADE_TIME: return com.amethyst.blur.Blur.fadeTimeValue();
         case SettingsSpec.AF_LIFE: return ClientConfig.afterimageLife;
         case SettingsSpec.AF_STR: return ClientConfig.afterimageStrength;
         case SettingsSpec.AF_LAYERS: return ClientConfig.afterimageLayers;
         case SettingsSpec.FIRE_HEIGHT: return ClientConfig.fireHeight;
         case SettingsSpec.HAND_FWD: return ClientConfig.handForward;
         case SettingsSpec.HAND_RIGHT: return ClientConfig.handRight;
         case SettingsSpec.HAND_UP: return ClientConfig.handUp;
         case SettingsSpec.CRIT_MULT: return ClientConfig.critParticleMultiplier;
         case SettingsSpec.SHARP_MULT: return ClientConfig.sharpParticleMultiplier;
         case SettingsSpec.BREAD_TIME: return ClientConfig.breadcrumbTime;
         case SettingsSpec.KILL_MULT: return ClientConfig.killEffectMultiplier;
         case SettingsSpec.SLOW_SWING_DELAY: return ClientConfig.slowSwingDelay;
         case SettingsSpec.HL_FILL_ALPHA: return ClientConfig.hlFillAlpha;
         case SettingsSpec.HL_OUTLINE_ALPHA: return ClientConfig.hlOutlineAlpha;
         case SettingsSpec.HL_WIDTH: return ClientConfig.hlWidth;
         case SettingsSpec.BREAD_SPACING: return ClientConfig.breadcrumbSpacing;
         case SettingsSpec.BLOOD_MULT: return (float)ClientConfig.bloodMultiplier;
         case SettingsSpec.CHAT_HUD_SCALE: return ClientConfig.chatHudScale;
         case SettingsSpec.SCORE_HUD_SCALE: return ClientConfig.scoreHudScale;
         case SettingsSpec.POTION_HUD_SCALE: return ClientConfig.potionHudScale;
         case SettingsSpec.COMBO_SIZE: return ClientConfig.comboHudScale;
         case SettingsSpec.CPS_SIZE: return ClientConfig.cpsHudScale;
         case SettingsSpec.COMPASS_SIZE: return ClientConfig.compassHudScale;
         case SettingsSpec.KEYS_SIZE: return ClientConfig.keysHudScale;
         case SettingsSpec.ARMOR_SIZE: return ClientConfig.armorHudScale;
         case SettingsSpec.FPS_SIZE: return ClientConfig.fpsHudScale;
         case SettingsSpec.FPS_SPOOF_MULT: return ClientConfig.fpsSpoofMult;
         default: return 0f;
      }
   }

   public static void setValue(int key, float v) {
      switch (key) {
         case SettingsSpec.FOV_GLOBAL: ClientConfig.fovGlobal = clampF(v, 0.5f, 1.5f); break;
         case SettingsSpec.FOV_SPRINT: ClientConfig.fovSprint = clampF(v, 10f, 160f); break;
         case SettingsSpec.FOV_SPEED: ClientConfig.fovSpeed = clampF(v, 10f, 160f); break;
         case SettingsSpec.FOV_SLOW: ClientConfig.fovSlow = clampF(v, 10f, 160f); break;
         case SettingsSpec.FOV_FLY: ClientConfig.fovFly = clampF(v, 10f, 160f); break;
         case SettingsSpec.FOV_AIM: ClientConfig.fovAim = clampF(v, 10f, 160f); break;
         case SettingsSpec.FOV_WATER: ClientConfig.fovWater = clampF(v, 10f, 160f); break;
         case SettingsSpec.FOV_BASE: ClientConfig.fovBase = clampF(v, 30f, 110f); break;
         case SettingsSpec.FOG_DENSITY: ClientConfig.fogDensity = clampF(v, 0.5f, 30f); break;
         case SettingsSpec.TIME_TICKS: ClientConfig.timeTicks = (int) clampF(v, 0f, 23999f); break;
         case SettingsSpec.BLUR_AMOUNT: ClientConfig.blurAmount = clampF(v, 0.0f, 1f); break;
         // 1.0.2_1：0% 就是关闭（不再强制最低 1%）。
         case SettingsSpec.SCREEN_DIM: com.amethyst.blur.Blur.setRadiusValue(Math.round(clampF(v, 0f, 1f) * 100f)); break;
         case SettingsSpec.PANEL_OPACITY: ClientConfig.panelOpacity = Math.round(clampF(v, 0f, 100f)); break;
         case SettingsSpec.UI_SCALE: ClientConfig.uiScale = clampF(v, 0.1f, 2.0f); break;
         case SettingsSpec.FADE_TIME: com.amethyst.blur.Blur.setFadeTimeValue((int) clampF(v, 0f, 800f)); break;
         case SettingsSpec.AF_LIFE: ClientConfig.afterimageLife = (int) clampF(v, 200f, 4000f); break;
         case SettingsSpec.AF_STR: ClientConfig.afterimageStrength = clampF(v, 0.2f, 2f); break;
         case SettingsSpec.AF_LAYERS: ClientConfig.afterimageLayers = (int) clampF(v, 0f, 10f); break;
         case SettingsSpec.FIRE_HEIGHT: ClientConfig.fireHeight = (int) clampF(v, 0f, 100f); break;
         case SettingsSpec.HAND_FWD: ClientConfig.handForward = clampF(v, -2f, 2f); break;
         case SettingsSpec.HAND_RIGHT: ClientConfig.handRight = clampF(v, -2f, 2f); break;
         case SettingsSpec.HAND_UP: ClientConfig.handUp = clampF(v, -2f, 2f); break;
         case SettingsSpec.CRIT_MULT: ClientConfig.critParticleMultiplier = clampF(v, 0f, 5f); break;
         case SettingsSpec.SHARP_MULT: ClientConfig.sharpParticleMultiplier = clampF(v, 0f, 5f); break;
         case SettingsSpec.BREAD_TIME: ClientConfig.breadcrumbTime = (int)clampF(v, 1f, 150f); break;
         case SettingsSpec.KILL_MULT: ClientConfig.killEffectMultiplier = (int)clampF(v, 1f, 10f); break;
         case SettingsSpec.SLOW_SWING_DELAY: ClientConfig.slowSwingDelay = (int)clampF(v, 2f, 20f); break;
         case SettingsSpec.HL_FILL_ALPHA: ClientConfig.hlFillAlpha = clampF(v, 0f, 1f); break;
         case SettingsSpec.HL_OUTLINE_ALPHA: ClientConfig.hlOutlineAlpha = clampF(v, 0f, 1f); break;
         case SettingsSpec.HL_WIDTH: ClientConfig.hlWidth = clampF(v, 1f, 10f); break;
         case SettingsSpec.BREAD_SPACING: ClientConfig.breadcrumbSpacing = clampF(v, 0.1f, 8f); break;
         case SettingsSpec.BLOOD_MULT: ClientConfig.bloodMultiplier = (int)clampF(v, 1f, 10f); break;
         case SettingsSpec.CHAT_HUD_SCALE: ClientConfig.chatHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.SCORE_HUD_SCALE: ClientConfig.scoreHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.POTION_HUD_SCALE: ClientConfig.potionHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.COMBO_SIZE: ClientConfig.comboHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.CPS_SIZE: ClientConfig.cpsHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.COMPASS_SIZE: ClientConfig.compassHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.KEYS_SIZE: ClientConfig.keysHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.ARMOR_SIZE: ClientConfig.armorHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.FPS_SIZE: ClientConfig.fpsHudScale = clampF(v, 0.01f, 2f); break;
         case SettingsSpec.FPS_SPOOF_MULT: ClientConfig.fpsSpoofMult = clampF(v, 0.5f, 10f); break;
         default: break;
      }
   }

   public static float normOf(int key) {
      float min = minOf(key);
      return (valueOf(key) - min) / (maxOf(key) - min);
   }

   public static void applyNorm(int key, float norm) {
      float min = minOf(key);
      float max = maxOf(key);
      float step = stepOf(key);
      float raw = min + norm * (max - min);
      float snapped = min + Math.round((raw - min) / step) * step;
      setValue(key, snapped);
      ClientConfig.saveSoon();
   }

   public static int colorOf(int key) {
      switch (key) {
         case SettingsSpec.GLINT_COLOR: return ClientConfig.glintColor;
         case SettingsSpec.FOG_COLOR: return ClientConfig.fogColor;
         case SettingsSpec.HL_FILL: return ClientConfig.highlightFill;
         case SettingsSpec.HL_OUTLINE: return ClientConfig.highlightOutline;
         case SettingsSpec.NAME_BG: return ClientConfig.nameBgColor;
         case SettingsSpec.NAME_TEXT: return ClientConfig.nameTextColor;
         case SettingsSpec.CHAT_COLOR: return ClientConfig.chatBgColor;
         case SettingsSpec.SB_COLOR: return ClientConfig.scoreboardBgColor;
         case SettingsSpec.HURT_COLOR: return ClientConfig.hurtColor;
         case SettingsSpec.CROSSHAIR_COLOR: return ClientConfig.crosshairColor;
         case SettingsSpec.AF_COLOR: return ClientConfig.afterimageColor;
         case SettingsSpec.THEME_COLOR: return ClientConfig.themeColor;
         case SettingsSpec.BREAD_COLOR: return ClientConfig.breadcrumbColor;
         case SettingsSpec.JUMP_COLOR: return ClientConfig.jumpCircleColor;
         case SettingsSpec.POTION_BG: return ClientConfig.potionBgColor;
         case SettingsSpec.COMBO_BG: return ClientConfig.comboBgColor;
         case SettingsSpec.CPS_BG: return ClientConfig.cpsBgColor;
         case SettingsSpec.COMPASS_BG: return ClientConfig.compassBgColor;
         case SettingsSpec.KEYS_BG: return ClientConfig.keysBgColor;
         case SettingsSpec.ARMOR_BG: return ClientConfig.armorBgColor;
         case SettingsSpec.FPS_BG: return ClientConfig.fpsBgColor;
         case SettingsSpec.GRADIENT_START: return com.amethyst.blur.Blur.gradientStartValue(false);
         case SettingsSpec.GRADIENT_END: return com.amethyst.blur.Blur.gradientStartValue(true);
         default: return -16777216;
      }
   }

   public static void setColor(int key, int argb) {
      switch (key) {
         case SettingsSpec.GLINT_COLOR: ClientConfig.glintColor = argb; break;
         case SettingsSpec.FOG_COLOR: ClientConfig.fogColor = argb; break;
         case SettingsSpec.HL_FILL: ClientConfig.highlightFill = argb; break;
         case SettingsSpec.HL_OUTLINE: ClientConfig.highlightOutline = argb; break;
         case SettingsSpec.NAME_BG: ClientConfig.nameBgColor = argb; break;
         case SettingsSpec.NAME_TEXT: ClientConfig.nameTextColor = argb; break;
         case SettingsSpec.CHAT_COLOR: ClientConfig.chatBgColor = argb; break;
         case SettingsSpec.SB_COLOR: ClientConfig.scoreboardBgColor = argb; break;
         case SettingsSpec.HURT_COLOR: ClientConfig.hurtColor = argb; break;
         case SettingsSpec.CROSSHAIR_COLOR: ClientConfig.crosshairColor = argb; break;
         case SettingsSpec.AF_COLOR: ClientConfig.afterimageColor = argb; break;
         case SettingsSpec.THEME_COLOR: ClientConfig.themeColor = 0xFF000000 | (argb & 0x00FFFFFF); break;
         case SettingsSpec.BREAD_COLOR: ClientConfig.breadcrumbColor = argb; break;
         case SettingsSpec.JUMP_COLOR: ClientConfig.jumpCircleColor = 0xFF000000 | (argb & 0x00FFFFFF); break;
         case SettingsSpec.POTION_BG: ClientConfig.potionBgColor = argb; break;
         case SettingsSpec.COMBO_BG: ClientConfig.comboBgColor = argb; break;
         case SettingsSpec.CPS_BG: ClientConfig.cpsBgColor = argb; break;
         case SettingsSpec.COMPASS_BG: ClientConfig.compassBgColor = argb; break;
         case SettingsSpec.KEYS_BG: ClientConfig.keysBgColor = argb; break;
         case SettingsSpec.ARMOR_BG: ClientConfig.armorBgColor = argb; break;
         case SettingsSpec.FPS_BG: ClientConfig.fpsBgColor = argb; break;
         case SettingsSpec.GRADIENT_START: com.amethyst.blur.Blur.setGradientColor(false, argb); break;
         case SettingsSpec.GRADIENT_END: com.amethyst.blur.Blur.setGradientColor(true, argb); break;
         default: break;
      }
   }

   private static String[][] cycleTable(int key) {
      switch (key) {
         case SettingsSpec.WEATHER: return SettingsSpec.WEATHER_NAMES;
         case SettingsSpec.BLUR_STYLE: return SettingsSpec.BLUR_STYLE_NAMES;
         case SettingsSpec.GLASS_MODE: return SettingsSpec.GLASS_MODE_NAMES;
         case SettingsSpec.KILL_TYPE: return SettingsSpec.KILL_EFFECT_NAMES;
         case SettingsSpec.HOTBAR_DESIGN: return SettingsSpec.HOTBAR_DESIGN_NAMES;
         case SettingsSpec.BRAND_MODE: return SettingsSpec.BRAND_NAMES;
         case SettingsSpec.INV_ANIM_TYPE: return SettingsSpec.INV_ANIM_NAMES;
         case SettingsSpec.CHAT_THEME: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.SCORE_THEME: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.HOTBAR_THEME: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.POTION_THEME: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.COMBO_FORMAT: return SettingsSpec.COMBO_FORMAT_NAMES;
         case SettingsSpec.COMBO_STYLE: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.CPS_MODE: return SettingsSpec.CPS_SIDE_NAMES;
         case SettingsSpec.CPS_FORMAT: return SettingsSpec.CPS_FORMAT_NAMES;
         case SettingsSpec.CPS_STYLE: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.COMPASS_STYLE: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.KEYS_STYLE: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.ARMOR_STYLE: return SettingsSpec.PANEL_STYLE_NAMES;
         case SettingsSpec.FPS_FORMAT: return SettingsSpec.FPS_FORMAT_NAMES;
         case SettingsSpec.FPS_STYLE: return SettingsSpec.PANEL_STYLE_NAMES;
         default: return null;
      }
   }

   public static String[] cycleNames(int key) {
      String[][] table = cycleTable(key);
      if (table == null) {
         return new String[0];
      }
      int lang = ClientConfig.langIndex();
      String[] out = new String[table.length];
      for (int i = 0; i < out.length; i++) {
         out[i] = table[i][lang];
      }
      return out;
   }

   public static String cycleText(int key) {
      String[][] table = cycleTable(key);
      if (table == null) {
         return "";
      }
      int i = idx(cycleIndex(key), table.length);
      return table[i][ClientConfig.langIndex()];
   }

   public static int cycleIndex(int key) {
      String[][] table = cycleTable(key);
      switch (key) {
         case SettingsSpec.WEATHER: return idx(ClientConfig.weatherMode, table.length);
         case SettingsSpec.BLUR_STYLE: return idx(ClientConfig.blurStyle, table.length);
         case SettingsSpec.GLASS_MODE: return idx(ClientConfig.glassMode, table.length);
         case SettingsSpec.KILL_TYPE: return idx(ClientConfig.killEffectType, table.length);
         case SettingsSpec.HOTBAR_DESIGN: return idx(ClientConfig.hotbarDesign, table.length);
         case SettingsSpec.BRAND_MODE: return idx(ClientConfig.brandMode, table.length);
         case SettingsSpec.INV_ANIM_TYPE: return idx(ClientConfig.invAnimationType, table.length);
         case SettingsSpec.CHAT_THEME: return idx(ClientConfig.chatPanelStyle, table.length);
         case SettingsSpec.SCORE_THEME: return idx(ClientConfig.scorePanelStyle, table.length);
         case SettingsSpec.HOTBAR_THEME: return idx(ClientConfig.hotbarPanelStyle, table.length);
         case SettingsSpec.POTION_THEME: return idx(ClientConfig.potionPanelStyle, table.length);
         case SettingsSpec.COMBO_FORMAT: return idx(ClientConfig.comboFormat, table.length);
         case SettingsSpec.COMBO_STYLE: return idx(ClientConfig.comboStyle, table.length);
         case SettingsSpec.CPS_MODE: return idx(ClientConfig.cpsMode, table.length);
         case SettingsSpec.CPS_FORMAT: return idx(ClientConfig.cpsFormat, table.length);
         case SettingsSpec.CPS_STYLE: return idx(ClientConfig.cpsStyle, table.length);
         case SettingsSpec.COMPASS_STYLE: return idx(ClientConfig.compassStyle, table.length);
         case SettingsSpec.KEYS_STYLE: return idx(ClientConfig.keysStyle, table.length);
         case SettingsSpec.ARMOR_STYLE: return idx(ClientConfig.armorStyle, table.length);
         case SettingsSpec.FPS_FORMAT: return idx(ClientConfig.fpsFormat, table.length);
         case SettingsSpec.FPS_STYLE: return idx(ClientConfig.fpsStyle, table.length);
         default: return 0;
      }
   }

   public static void setCycle(int key, int index) {
      String[][] table = cycleTable(key);
      if (table == null) {
         return;
      }
      int v = index % table.length;
      switch (key) {
         case SettingsSpec.WEATHER: ClientConfig.weatherMode = v; break;
         case SettingsSpec.BLUR_STYLE: ClientConfig.blurStyle = v; break;
         case SettingsSpec.GLASS_MODE: ClientConfig.glassMode = v; break;
         case SettingsSpec.KILL_TYPE: ClientConfig.killEffectType = v; break;
         case SettingsSpec.HOTBAR_DESIGN: ClientConfig.hotbarDesign = v; break;
         case SettingsSpec.BRAND_MODE: ClientConfig.brandMode = v; break;
         case SettingsSpec.INV_ANIM_TYPE: ClientConfig.invAnimationType = v; break;
         case SettingsSpec.CHAT_THEME: ClientConfig.chatPanelStyle = v; break;
         case SettingsSpec.SCORE_THEME: ClientConfig.scorePanelStyle = v; break;
         case SettingsSpec.HOTBAR_THEME: ClientConfig.hotbarPanelStyle = v; break;
         case SettingsSpec.POTION_THEME: ClientConfig.potionPanelStyle = v; break;
         case SettingsSpec.COMBO_FORMAT: ClientConfig.comboFormat = v; break;
         case SettingsSpec.COMBO_STYLE: ClientConfig.comboStyle = v; break;
         case SettingsSpec.CPS_MODE: ClientConfig.cpsMode = v; break;
         case SettingsSpec.CPS_FORMAT: ClientConfig.cpsFormat = v; break;
         case SettingsSpec.CPS_STYLE: ClientConfig.cpsStyle = v; break;
         case SettingsSpec.COMPASS_STYLE: ClientConfig.compassStyle = v; break;
         case SettingsSpec.KEYS_STYLE: ClientConfig.keysStyle = v; break;
         case SettingsSpec.ARMOR_STYLE: ClientConfig.armorStyle = v; break;
         case SettingsSpec.FPS_FORMAT: ClientConfig.fpsFormat = v; break;
         case SettingsSpec.FPS_STYLE: ClientConfig.fpsStyle = v; break;
         default: break;
      }
   }

   public static boolean maskAt(int row, int col) {
      String[] rows = ClientConfig.crosshairMask.split("/");
      return rows.length == 9 && row >= 0 && row < rows.length && col >= 0
              && col < rows[row].length() && rows[row].charAt(col) == '1';
   }

   public static void setMask(int row, int col, boolean on) {
      String[] rows = ClientConfig.crosshairMask.split("/");
      if (rows.length != 9) {
         return;
      }
      StringBuilder sb = new StringBuilder();
      for (int r = 0; r < 9; r++) {
         StringBuilder line = new StringBuilder(rows[r]);
         while (line.length() < 9) {
            line.append('0');
         }
         if (r == row) {
            line.setCharAt(col, (char) (on ? '1' : '0'));
         }
         if (r > 0) {
            sb.append('/');
         }
         sb.append(line, 0, 9);
      }
      ClientConfig.crosshairMask = sb.toString();
   }

   public static void drawChecker(Md3Canvas c, float x, float y, float w, float h, float cell) {
      int light = 0xFFE9E3EC;
      int dark = 0xFFCAC4D0;
      boolean flip = false;
      for (float yy = 0f; yy < h; yy += cell) {
         boolean rowFlip = flip;
         for (float xx = 0f; xx < w; xx += cell) {
            float cw = Math.min(cell, w - xx);
            float chh = Math.min(cell, h - yy);
            c.fill(x + xx, y + yy, cw, chh, rowFlip ? dark : light);
            rowFlip = !rowFlip;
         }
         flip = !flip;
      }
   }

   public static String ticksToClock(int ticks) {
      int totalMin = ticks % 24000 * 1440 / 24000;
      int hh = 6 + totalMin / 60;
      int mm = totalMin % 60;
      return String.format("%02d:%02d", hh % 24, mm);
   }

   public static int idx(int value, int len) {
      return value >= 0 && value < len ? value : 0;
   }

   public static float clampF(float v, float min, float max) {
      return v < min ? min : (v > max ? max : v);
   }

   public static float clamp01(float v) {
      return v < 0f ? 0f : (v > 1f ? 1f : v);
   }

   public static float[] argbToHsv(int argb) {
      float r = (argb >> 16 & 0xFF) / 255f;
      float g = (argb >> 8 & 0xFF) / 255f;
      float b = (argb & 0xFF) / 255f;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float delta = max - min;
      float h;
      // 先判断灰度：max == min 时下面的 (max - min) 除法是 0/0，
      // 会先算出 NaN 再被后面的灰度分支覆盖，边界颜色上不可靠。
      if (delta < 1f / 100000f || max <= 0f) {
         h = 0f;
      } else if (max == r) {
         h = ((g - b) / delta / 6f + 1f) % 1f;
      } else if (max == g) {
         h = ((b - r) / delta + 2f) / 6f;
      } else {
         h = ((r - g) / delta + 4f) / 6f;
      }
      float s = max <= 0f ? 0f : delta / max;
      return new float[]{h, s, max};
   }

   public static int hsvToArgb(float h, float s, float v, int a) {
      float hh = (h - (float) Math.floor(h)) * 6f;
      int i = (int) hh;
      float f = hh - i;
      float p = v * (1f - s);
      float q = v * (1f - s * f);
      float t = v * (1f - s * (1f - f));
      float r;
      float g;
      float b;
      switch (i % 6) {
         case 0: r = v; g = t; b = p; break;
         case 1: r = q; g = v; b = p; break;
         case 2: r = p; g = v; b = t; break;
         case 3: r = p; g = q; b = v; break;
         case 4: r = t; g = p; b = v; break;
         default: r = v; g = p; b = q; break;
      }
      return (a & 0xFF) << 24
              | (Math.round(r * 255f) & 0xFF) << 16
              | (Math.round(g * 255f) & 0xFF) << 8
              | (Math.round(b * 255f) & 0xFF);
   }
}
