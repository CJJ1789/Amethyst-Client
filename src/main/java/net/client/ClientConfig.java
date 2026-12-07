package net.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.io.FileOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Properties;
import net.client.util.ClientLog;
import net.minecraft.client.MinecraftClient;

public final class ClientConfig {
   public static boolean hurtColorOn = false;
   public static boolean realDrops = false;
   public static boolean uiOverride = false;
   /** 1.0.3：客户端 MD3 界面整体缩放，1.0 为原始大小，范围 0.1–2.0。 */
   public static float uiScale = 1.0F;
   public static boolean lightTheme = false;
   /** 自定义主题色（ARGB），默认 M3 baseline 紫。 */
   public static int themeColor = 0xFF9D50BB;
   /**
    * 1.0.3_26：Soar 的渐变调色方案开关。关闭时完全沿用原来的单色 themeColor；
    * 打开后主色改用 {@link net.client.ui.SoarAccents} 里的一组渐变。
    */
   public static boolean gradientTheme = true;
   /** Soar 渐变预设下标（0..30，见 SoarAccents.LIST）。 */
   public static int gradientPreset = net.client.ui.SoarAccents.DEFAULT_PRESET;
   /** 用 MD3 预烘焙字体覆盖原版界面字体。 */
   /** 1.0.2_1：客户端设置面板的背景不透明度（0=全透明，100=不透明）。 */
   public static int panelOpacity = 100;
   /** 现代字体：接管原版 TextRenderer（菜单/HUD/聊天/名牌/F3）。 */
   public static boolean modernFont = false;
   /** 字体阴影：现代字体和 MD3 界面文字统一加一层暗色投影。 */
   public static boolean fontShadow = false;
   /** 1.0.3_30：打开客户端设置页时是否暂停单人游戏。 */
   public static boolean pauseGameInSettings = true;
   /** 0=显示玻璃，1=隐藏全部玻璃，2=只隐藏未染色玻璃。 */
   public static int glassMode = 0;
   public static boolean dropRest = false;
   /** 原版受击覆盖色：(1.0, 0.0, 0.0, 0.30) 的 ARGB。 */
   public static int hurtColor = 1308557312;
   public static boolean noHurtCam = false;
   public static boolean blockHitAnim = false;
   /** 「关闭受击闪烁」：开启后受击/回血时血条（心形）不再闪烁抖动；默认关闭=保持原版闪烁。 */
   public static boolean hurtBlinkOff = false;
   public static boolean afterimage = false;
   public static int afterimageColor = -1;
   public static int afterimageLife = 1380;
   public static float afterimageStrength = 1.0F;
   public static boolean freelook = false;
   public static int freelookKey = 56;
   public static int afterimageLayers = 10;
   public static boolean afterimageSelf = false;
   public static boolean fullbright = false;
   public static boolean minimalBobbing = false;
   public static boolean autoSprint = false;
   /**
    * 1.0.1_13：FOV 改成「客户端 FOV」——总开关 + 默认值 + 六个条件各自的目标视野（Badlion 式）。
    *
    * 总开关 fovClient 打开时由客户端接管 getFov：默认值 = fovBase × fovGlobal，
    * 疾跑 / 速度药水 / 迟缓 / 飞行 / 瞄准 / 水下 各自有开关和目标值，命中条件时把视野过渡到该值。
    * 总开关关闭时客户端完全不参与，原版 FOV（含 OptiFine 的缩放）逐位照旧。
    */
   /** 1.0.1_17：默认改成关闭（新装不再接管原版视野），老配置会一次性迁到关闭。 */
   public static boolean fovClient = false;
   public static float fovBase = 70.0F;
   /** 条件切换时是否做平滑过渡（Badlion 的 SMOOTH）；关闭则瞬时切换。 */
   public static boolean fovSmooth = false;
   /** 整体倍率：乘在默认视野上，50%–150%。 */
   public static float fovGlobal = 1.0F;
   /** 最终视野上下限（内部兜底，不再单独做成设置项）。 */
   public static float fovMin = 10.0F;
   public static float fovMax = 160.0F;
   public static boolean fovSprintOn = false;
   public static float fovSprint = 80.0F;
   public static boolean fovSpeedOn = false;
   public static float fovSpeed = 80.0F;
   public static boolean fovSlowOn = false;
   public static float fovSlow = 65.0F;
   public static boolean fovFlyOn = false;
   public static float fovFly = 77.0F;
   public static boolean fovAimOn = false;
   public static float fovAim = 60.0F;
   public static boolean fovWaterOn = false;
   public static float fovWater = 60.0F;
   public static boolean customGlint = false;
   public static int glintColor = -6606593;
   public static boolean fogModify = false;
   public static int fogColor = -9535576;
   public static float fogDensity = 1.0F;
   public static boolean highlightBlock = false;
   public static int highlightFill = 1344470920;
   public static int highlightOutline = -16711800;
   public static boolean selfNameTag = false;
   /** 自定义自身名称：只改本地客户端看到的名牌，不发给服务器。 */
   public static boolean customSelfName = false;
   public static String customSelfNameText = "";
   /** 原版玩家名牌底板色：纯黑 + 25% 透明度（1.8.9 EntityRenderer.renderLabelIfPresent 的 0x40000000）。 */
   public static int nameBgColor = 1073741824;
   /** 1.0.3_27：0=原版黑底板，1..9=Soar 面板样式（见 HudTheme）。 */
   public static boolean customCrosshair = false;
   public static int crosshairColor = -1;
   public static String crosshairMask = "000010000/000010000/000010000/000010000/111111111/000010000/000010000/000010000/000010000";
   public static int nameTextColor = -1;
   /** 世界内菜单背景模糊强度，0=关闭，1=最强；默认 50%。 */
   /** 原版聊天框底色：纯黑 + 原版透明度（0x80000000，由 ChatHudMixin 按原版淡出比例换算）。 */
   public static int chatBgColor = -2147483648;
   /** 隐藏计分板（默认关 = 保持原版显示）。 */
   public static boolean hideScoreboard = false;
   /** 原版计分板底色：0x50000000（1.8.9 InGameHud.renderScoreboardObjective 的 fill 常量）。 */
   public static int scoreboardBgColor = 1342177280;
   /** 仅原版计分板背景生效：0..100。 */
   public static boolean chatVisible = true;
   
   public static boolean hideScoreNumbers = false;
   // ---- 1.0.1 自定义计分板内容 ----
   /** 开启后由 Client 接管侧边栏计分板渲染，下面的字段才生效。 */
   public static boolean scoreboardCustom = false;
   /** 自定义标题，空字符串 = 沿用服务器下发的 objective 标题。 */
   public static String scoreboardTitle = "";
   /** 自定义计分板正文，一行一条；"名字:分数" 会拆成左右两列。空 = 回退服务端条目。 */
   public static String scoreboardText = "";
   public static boolean scoreboardShowTitle = true;
   public static boolean scoreboardShowNames = true;
   public static boolean scoreboardShowScores = true;
   /** 最多显示多少行（1-15，和原版上限一致）。 */
   public static int scoreboardMaxLines = 15;
   public static int weatherMode = 0;
   public static boolean weatherThroughBlocks = false;
   public static float handForward = 0.0F;
   public static float handRight = 0.0F;
   public static float handUp = 0.0F;
   public static boolean timeOverride = false;
   public static int timeTicks = 6000;
   public static boolean motionBlur = false;
   public static float blurAmount = 0.0F;
   public static boolean hideOwnParticles = false;
   /** 原始鼠标输入：Windows 上用 JInput 直读设备增量（移植自 awruff/RawMouseInput），
    * 平台不支持时退回线性灵敏度曲线（g = f * 2）。默认关闭=原版手感。 */
   public static boolean rawInput = false;
   /** 一次性迁移标记：1.0.1_17 把客户端 FOV 总开关默认改成关闭。 */
   public static boolean fovDefaultOffMigrated = false;
   /** 1.0.4 收尾：首次加载把全部功能开关恢复为关闭，仅执行一次。 */
   public static boolean defaultsOffApplied = false;
   /** 26.12.06_4：所有 HUD 一次性归零到左上角（0%,0%），之后由玩家自己拖。 */
   public static boolean hudOriginApplied = false;
   /** 26.12.06_5：只有聊天栏和计分板除外，其余 7 块归零到左上角。 */
   public static boolean hudOriginAppliedV2 = false;
   /**
    * 玩家是否亲手在编辑页挪过 HUD。
    *
    * <p>这是「默认 0,0」的硬保证：只要这个标记还是 false，每次启动都会把那 7 块
    * 压回 (0,0)，不管配置文件里残留了什么旧坐标。玩家一旦拖动/缩放，标记置 true，
    * 之后才按他拖的位置记。</p>
    */
   public static boolean hudPosUserSet = false;
   public static boolean customParticles = false;
   /** 1.0.1_14：挖掘方块粒子 / 疾跑脚步粒子改成「隐藏」语义，默认关闭（=原版照常显示）。 */
   /** 一次性迁移标记：1.0.1_14 把聊天框 / 计分板 / 受击色的自定义默认值对齐原版。 */
   public static boolean colorDefaultsMigrated = false;
   /** 一次性迁移标记：1.0.1_19 把名牌底色默认值对齐原版 0x40000000。 */
   public static boolean nameBgMigrated = false;
   public static boolean hideMiningParticles = false;
   public static boolean hideSprintParticles = false;
   public static float critParticleMultiplier = 1.0F;
   public static float sharpParticleMultiplier = 1.0F;
   public static boolean imeFix = false;
   public static int fireHeight = 100;
   /** 1.0.1：第一人称主手改为左手外观（仅视觉，服务端无感知）。 */
   public static boolean leftHanded = false;
   public static String msClientId = "";
   // ---- 攻击手感（1.0.1_29：改成后台常开、界面上不再保留开关）----
   // 旧版「无点击冷却 / 命中后重置冷却 / 攻击节奏平滑」三项已合并进 MinecraftClientMixin 的
   // attackGuard + hitDelayFix 两处注入，不再有配置字段：每次点击前清攻击冷却，命中实体后再清一次。
   // ---- 动态模糊样式（Soar 移植版：见 MotionBlur）----
   // 0 = 累积缓冲（ACCUM），1 = 着色器（SHADER）
   public static int blurStyle = 1;

   // ---- Soar 功能移植（1.0.3）----
   /** 苹果皮肤：手持食物时在饥饿条/饱和条上叠加「吃下去后」的预览。 */
   public static boolean appleSkin = false;
   /** 血液粒子：攻击命中时在目标身上爆红石色碎屑。 */
   public static boolean bloodParticles = false;
   public static int bloodMultiplier = 1;
   /** 0 = 仅命中实体时播血液音效；1 = 每次攻击都播。 */
   /** 血液粒子附带的受击音效（单独开关）。 */
   public static boolean bloodSound = false;
   public static boolean breadcrumbs = false;
   public static int breadcrumbColor = -10085084;
   public static int breadcrumbTime = 15;
   public static float breadcrumbSpacing = 1.5F;
   public static boolean jumpCircle = false;
   /** 跳跃圆环自己的颜色（不再跟主题色绑定）。 */
   public static int jumpCircleColor = 0xFF6750A4;
   /** 挥手残影：手/手持物品在挥动、右键使用、格挡时留下发光拖影。 */
   /** 手部发光描边：在残影之外再叠一圈放大一点的加色轮廓。 */
   public static boolean killEffects = false;
   /** 0 = 闪电，1 = 火焰，2 = 云，3 = 血液（Soar 的四种击杀特效）。 */
   public static int killEffectType = 3;
   public static int killEffectMultiplier = 1;
   public static boolean killEffectSound = false;
   /** Soar 的 SlowSwing：把自己手臂的挥动时长拉长（2~20 tick，原版 6）。 */
   public static boolean slowSwing = false;
   public static int slowSwingDelay = 14;
   /** Soar 的 ClickEffect：界面里点击时扩散一圈主题色圆环。 */
   public static boolean clickEffect = false;
   public static boolean modernHotbar = false;
   /** 0 = 普通，1 = Soar，2 = Chill。 */
   public static int hotbarDesign = 0;
   /** 1.0.3_27：0=沿用 hotbarDesign，1..9=Soar 面板样式。 */
   public static int hotbarPanelStyle = 0;
   public static boolean hotbarSmooth = false;
   /** 0 = 伪装成 Vanilla，1 = 伪装成 Forge，2 = Legacy Fabric（不伪装）。 */
   public static int brandMode = 2;
   /** 攻击延迟修复：命中实体后立刻清掉 10 tick 攻击冷却。 */
   public static boolean hitDelayFix = false;
   public static boolean invAnimation = false;
   /** 0 = 缩放（Normal），1 = 回弹（BackIn）。 */
   public static int invAnimationType = 0;
   public static boolean invPreventPotion = false;
   public static boolean uiParticles = false;
   public static boolean oldRod = false;
   public static boolean oldSneak = false;
   public static boolean oldArmor = false;
   public static boolean oldPush = false;
   /** HUD 背景样式（聊天框 / 计分板）：0=原版，1..9 = Soar 的九种面板样式。 */
   public static int chatPanelStyle = 0;
   /** Lunar 的 Chat Height Fix：未聚焦聊天框上移 12px，不挡血量条。 */
   public static boolean chatHeightFix = false;
   public static int scorePanelStyle = 0;
   public static float hlFillAlpha = 0.15F;
   public static float hlOutlineAlpha = 0.15F;
   public static float hlWidth = 4.0F;
   public static boolean hlDepth = false;
   /** 方块覆盖的滑入动画（Soar BlockOverlay 的动画开关）。 */
   public static boolean hlAnim = false;

   /* ---------------- 1.0.5：HUD 位置自定义 + 药水效果 HUD ---------------- */

   /**
    * 聊天栏位置：百分比是「面板在可移动范围里的位置」，0 = 贴左/贴底，0.5 = 正中，
    * 1 = 贴右/贴顶（换算见 {@code HudLayout}）。默认值正好还原成原版的 (2, 20)。
    *
    * <p>1.0.5：不再有「自定义位置」开关——位置统一由「编辑 HUD 位置」页面调，
    * 默认值就是原版位置，所以不需要再用开关切来切去。</p>
    */
   public static float chatPosX = 0.004F;
   public static float chatPosY = 0.100F;
   public static float scorePosX = 0.980F;
   public static float scorePosY = 0.450F;
   /** 药水效果 HUD（1.8.9 原版只有物品栏里有效果列表，HUD 上没有）。 */
   public static boolean potionHud = true;
   public static float potionPosX = 0.0F;
   public static float potionPosY = 0.0F;
   /** 药水面板样式：0 = 原版黑色半透明（颜色见 potionBgColor），1..9 = HudTheme.STYLE_*。 */
   public static int potionPanelStyle = 0;
   /** 药水面板「默认」样式的底色，默认取聊天栏默认底色（0x80000000）。 */
   public static int potionBgColor = 0x80000000;
   /** 三块 HUD 的缩放，0.01–2.00（1.00 = 原始大小）。 */
   public static float chatHudScale = 1.0F;
   public static float scoreHudScale = 1.0F;
   public static float potionHudScale = 1.0F;

   /* ---------------- 1.0.7：连击 / CPS / 指南针 / 按键显示 ---------------- */

   /** 连击计数：文字可自定义（默认 Combo），排版 0..6，背景 0..9。 */
   public static boolean comboHud = false;
   public static String comboText = "Combo";
   public static int comboFormat = 0;
   public static int comboStyle = 0;
   /** 默认样式（0）的底色 + 透明度。 */
   public static int comboBgColor = 0x80000000;
   public static float comboPosX = 0.0F;
   public static float comboPosY = 0.0F;
   public static float comboHudScale = 1.0F;

   /** CPS：0 = 左键、1 = 右键、2 = 左右各一个。 */
   public static boolean cpsHud = false;
   public static int cpsMode = 2;
   public static int cpsFormat = 0;
   public static int cpsStyle = 0;
   public static int cpsBgColor = 0x80000000;
   public static float cpsPosX = 0.0F;
   public static float cpsPosY = 0.0F;
   public static float cpsHudScale = 1.0F;

   /** 指南针条：朝向按玩家 yaw 实时滚动。 */
   public static boolean compassHud = false;
   public static int compassStyle = 0;
   public static int compassBgColor = 0x80000000;
   public static float compassPosX = 0.0F;
   public static float compassPosY = 0.0F;
   public static float compassHudScale = 1.0F;

   /** 按键显示：W / A S D / LMB RMB。 */
   public static boolean keysHud = false;
   public static int keysStyle = 0;
   public static int keysBgColor = 0x80000000;
   public static float keysPosX = 0.0F;
   public static float keysPosY = 0.0F;
   public static float keysHudScale = 1.0F;

   /** 护甲 / 手持物品耐久（默认关）。 */
   public static boolean armorHud = false;
   public static int armorStyle = 0;
   public static int armorBgColor = 0x80000000;
   public static float armorPosX = 0.0F;
   public static float armorPosY = 0.0F;
   public static float armorHudScale = 1.0F;

   /** FPS（默认关）；伪装倍率只影响显示。 */
   public static boolean fpsHud = false;
   public static int fpsFormat = 0;
   public static int fpsStyle = 0;
   public static int fpsBgColor = 0x80000000;
   public static float fpsPosX = 0.0F;
   public static float fpsPosY = 0.0F;
   /** 26.12.06_5：热键栏分类下的状态条显示开关（默认显示，和原版一致）。 */
   public static boolean statusBarsOn = true;
   public static boolean statusArmor = true;
   public static boolean statusExp = true;
   public static boolean statusHealth = true;
   public static boolean statusFood = true;
   public static boolean statusAir = true;
   public static float fpsHudScale = 1.0F;
   public static boolean fpsSpoof = false;
   public static float fpsSpoofMult = 1.0F;
   /** 「/」后面那个「实际可显示帧率」是否一起显示。 */
   public static boolean fpsDual = false;
   /** 三块文字 HUD 的自定义标签。 */
   public static String cpsText = "CPS";
   public static String fpsText = "FPS";
   /** 样式冒号：打开后标签和数字之间用 ":" 连接。 */
   public static boolean comboColon = false;
   public static boolean cpsColon = false;
   public static boolean fpsColon = false;

   private static boolean loaded = false;
   private static boolean dirty = false;
   private static long lastFlush = 0L;

   public static int langIndex() {
      try {
         MinecraftClient mc = MinecraftClient.getInstance();
         return mc != null && mc.options != null && mc.options.language != null && mc.options.language.toLowerCase(Locale.ROOT).startsWith("zh") ? 0 : 1;
      } catch (Exception var1) {
         return 1;
      }
   }

   private ClientConfig() {
   }

   private static File configFile() {
      return new File(MinecraftClient.getInstance().runDirectory, "config/client.properties");
   }

   public static synchronized void ensureLoaded() {
      if (!loaded) {
         loaded = true;
         File file = configFile();
         if (file.isFile()) {
            Properties props = new Properties();
            // 1.0.2：迁移标记必须在迁移完立刻写回。原来只有 nameBgMigrated 调了
            // saveSoon()，fovDefaultOffMigrated / colorDefaultsMigrated 只改了内存，
            // 只要玩家这一局没动过任何设置，下次启动就会重新把 fovClient 关掉、
            // 把聊天框/计分板/受击色覆盖回默认值 —— 表现为「改了的颜色每次重启都丢」。
            boolean migrated = false;

            try {
               InputStreamReader in = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);

               try {
                  props.load(in);
               } catch (Throwable var6) {
                  try {
                     in.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }

                  throw var6;
               }

               in.close();
            } catch (Exception readFailure) {
               // 读失败时保留默认值，但先把原文件留一份；否则下一次自动保存会把
               // 用户原有配置直接覆盖成默认值。
               File backup = new File(file.getParentFile(), file.getName() + ".corrupt-" + System.currentTimeMillis());
               try {
                  Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
                  ClientLog.warn("读取客户端配置失败，原文件已备份到 " + backup.getName(), readFailure);
               } catch (Exception backupFailure) {
                  ClientLog.warn("读取客户端配置失败，且无法备份原文件", readFailure);
               }
               resetAllOptions();
               defaultsOffApplied = true;
               validate();
               return;
            }

            hurtColorOn = readBool(props, "hurtColorOn", hurtColorOn);
            realDrops = readBool(props, "realDrops", realDrops);
            uiOverride = readBool(props, "uiOverride", uiOverride);
            uiScale = readFloat(props, "uiScale", uiScale);
            // 1.0.3_29：字体与阴影重新变成两个独立开关；字体图集已换成高清 Noto MD3。
            modernFont = readBool(props, "modernFontFullV2", modernFont);
            fontShadow = readBool(props, "fontShadowOn", fontShadow);
            pauseGameInSettings = readBool(props, "pauseGameInSettings", pauseGameInSettings);
            lightTheme = readBool(props, "lightTheme", lightTheme);
            themeColor = readColor(props, "themeColor", themeColor);
            gradientTheme = readBool(props, "gradientTheme", gradientTheme);
            gradientPreset = readInt(props, "gradientPreset", gradientPreset);
            panelOpacity = readInt(props, "panelOpacity", panelOpacity);
            glassMode = readInt(props, "glassMode", glassMode);
            dropRest = readBool(props, "dropRest", readBool(props, "dropNoSpin", dropRest));
            hurtColor = readInt(props, "hurtColor", hurtColor);
            noHurtCam = readBool(props, "noHurtCam", noHurtCam);
            blockHitAnim = readBool(props, "blockHitAnim", blockHitAnim);
            hurtBlinkOff = readBool(props, "hurtBlinkOff", hurtBlinkOff);
            afterimage = readBool(props, "afterimage", afterimage);
            freelook = readBool(props, "freelook", freelook);
            freelookKey = readInt(props, "freelookKey", freelookKey);
            afterimageColor = readColor(props, "afterimageColor", afterimageColor);
            afterimageLife = readInt(props, "afterimageLife", afterimageLife);
            afterimageStrength = readFloat(props, "afterimageStrength", afterimageStrength);
            afterimageLayers = readInt(props, "afterimageLayers", afterimageLayers);
            afterimageSelf = readBool(props, "afterimageSelf", afterimageSelf);
            fullbright = readBool(props, "fullbright", fullbright);
            minimalBobbing = readBool(props, "minimalBobbing", minimalBobbing);
            autoSprint = readBool(props, "autoSprint", autoSprint);
            fovBase = readFloat(props, "fovBase", fovBase);
            fovClient = readBool(props, "fovClient", fovClient);
            fovDefaultOffMigrated = readBool(props, "fovDefaultOffMigrated", fovDefaultOffMigrated);
            if (!fovDefaultOffMigrated) {
               // 1.0.1_17：客户端 FOV 的默认状态改成关闭，老配置一次性迁过来
               fovClient = false;
               fovDefaultOffMigrated = true;
               migrated = true;
            }
            fovSmooth = readBool(props, "fovSmooth", fovSmooth);
            fovGlobal = readFloat(props, "fovGlobal", fovGlobal);
            fovMin = readFloat(props, "fovMin", fovMin);
            fovMax = readFloat(props, "fovMax", fovMax);
            fovSprintOn = readBool(props, "fovSprintOn", fovSprintOn);
            fovSprint = readFloat(props, "fovSprint", fovSprint);
            fovSpeedOn = readBool(props, "fovSpeedOn", fovSpeedOn);
            fovSpeed = readFloat(props, "fovSpeed", fovSpeed);
            fovSlowOn = readBool(props, "fovSlowOn", fovSlowOn);
            fovSlow = readFloat(props, "fovSlow", fovSlow);
            fovFlyOn = readBool(props, "fovFlyOn", fovFlyOn);
            fovFly = readFloat(props, "fovFly", fovFly);
            fovAimOn = readBool(props, "fovAimOn", fovAimOn);
            fovAim = readFloat(props, "fovAim", fovAim);
            fovWaterOn = readBool(props, "fovWaterOn", fovWaterOn);
            fovWater = readFloat(props, "fovWater", fovWater);
            customGlint = readBool(props, "customGlint", customGlint);
            glintColor = readColor(props, "glintColor", glintColor);
            fogModify = readBool(props, "fogModify", fogModify);
            fogColor = readColor(props, "fogColor", fogColor);
            fogDensity = readFloat(props, "fogDensity", fogDensity);
            highlightBlock = readBool(props, "highlightBlock", highlightBlock);
            highlightFill = readColor(props, "highlightFill", highlightFill);
            highlightOutline = readColor(props, "highlightOutline", highlightOutline);
            selfNameTag = readBool(props, "selfNameTag", selfNameTag);
            customSelfName = readBool(props, "customSelfName", customSelfName);
            customSelfNameText = readString(props, "customSelfNameText", customSelfNameText);
            nameBgColor = readColor(props, "nameBgColor", nameBgColor);
            customCrosshair = readBool(props, "customCrosshair", customCrosshair);
            crosshairColor = readColor(props, "crosshairColor", crosshairColor);
            crosshairMask = props.getProperty("crosshairMask", crosshairMask);
            nameTextColor = readColor(props, "nameTextColor", nameTextColor);
            chatBgColor = readColor(props, "chatBgColor", chatBgColor);
            chatVisible = readBool(props, "chatVisible", chatVisible);
            hideScoreboard = readBool(props, "hideScoreboard", hideScoreboard);
            hideScoreNumbers = readBool(props, "hideScoreNumbers", hideScoreNumbers);
            scoreboardBgColor = readColor(props, "scoreboardBgColor", scoreboardBgColor);
            scoreboardCustom = readBool(props, "scoreboardCustom", scoreboardCustom);
            scoreboardTitle = props.getProperty("scoreboardTitle", scoreboardTitle);
            scoreboardText = props.getProperty("scoreboardText", scoreboardText);
            scoreboardShowTitle = readBool(props, "scoreboardShowTitle", scoreboardShowTitle);
            scoreboardShowNames = readBool(props, "scoreboardShowNames", scoreboardShowNames);
            scoreboardShowScores = readBool(props, "scoreboardShowScores", scoreboardShowScores);
            scoreboardMaxLines = readInt(props, "scoreboardMaxLines", scoreboardMaxLines);
            weatherMode = readInt(props, "weatherMode", weatherMode);
            weatherThroughBlocks = readBool(props, "weatherThroughBlocks", weatherThroughBlocks);
            handForward = readFloat(props, "handForward", handForward);
            handRight = readFloat(props, "handRight", handRight);
            handUp = readFloat(props, "handUp", handUp);
            timeOverride = readBool(props, "timeOverride", timeOverride);
            timeTicks = readInt(props, "timeTicks", timeTicks);
            motionBlur = readBool(props, "motionBlur", motionBlur);
            blurAmount = readFloat(props, "blurAmount", blurAmount);
            hideOwnParticles = readBool(props, "hideOwnParticles", hideOwnParticles);
            rawInput = readBool(props, "rawInput", rawInput);
            customParticles = readBool(props, "customParticles", customParticles);
            colorDefaultsMigrated = readBool(props, "colorDefaultsMigrated", colorDefaultsMigrated);
            nameBgMigrated = readBool(props, "nameBgMigrated", nameBgMigrated);
            if (!colorDefaultsMigrated) {
               // 旧版这三项默认值不是原版色（受击色还被 validate 剥掉了 alpha），一次性对齐：
               // 聊天框 #80000000（纯黑）、计分板 #50000000、受击 #4DFF0000（红 30%）
               chatBgColor = -2147483648;
               scoreboardBgColor = 1342177280;
               hurtColor = 1308557312;
               colorDefaultsMigrated = true;
               migrated = true;
            }
            if (!nameBgMigrated) {
               // 旧版默认是 0x80000000（50% 黑），比原版名牌底 0x40000000（25% 黑）暗一倍，一次性对齐
               nameBgColor = 1073741824;
               nameBgMigrated = true;
               migrated = true;
            }
            hideMiningParticles = readBool(props, "hideMiningParticles", hideMiningParticles);
            hideSprintParticles = readBool(props, "hideSprintParticles", hideSprintParticles);
            critParticleMultiplier = readFloat(props, "critParticleMultiplier", critParticleMultiplier);
            sharpParticleMultiplier = readFloat(props, "sharpParticleMultiplier", sharpParticleMultiplier);
            imeFix = readBool(props, "imeFix", imeFix);
            fireHeight = readInt(props, "fireHeight", fireHeight);
            leftHanded = readBool(props, "leftHanded", leftHanded);
            msClientId = props.getProperty("msClientId", msClientId);
            // 1.0.1_29：攻击手感优化已改成后台常开（不再有开关），旧配置里的
            // attackTuning / noClickDelay / hitDelayFix / stableAttackTiming 一律忽略。
            blurStyle = readInt(props, "blurStyle", blurStyle);
            appleSkin = readBool(props, "appleSkin", appleSkin);
            bloodParticles = readBool(props, "bloodParticles", bloodParticles);
            bloodSound = readBool(props, "bloodSound", bloodSound);
            bloodMultiplier = readInt(props, "bloodMultiplier", bloodMultiplier);
            breadcrumbs = readBool(props, "breadcrumbs", breadcrumbs);
            breadcrumbColor = readColor(props, "breadcrumbColor", breadcrumbColor);
            breadcrumbTime = readInt(props, "breadcrumbTime", breadcrumbTime);
            breadcrumbSpacing = readFloat(props, "breadcrumbSpacing", breadcrumbSpacing);
            jumpCircle = readBool(props, "jumpCircle", jumpCircle);
            jumpCircleColor = readColor(props, "jumpCircleColor", jumpCircleColor);
            killEffects = readBool(props, "killEffects", killEffects);
            killEffectType = readInt(props, "killEffectType", killEffectType);
            killEffectMultiplier = readInt(props, "killEffectMultiplier", killEffectMultiplier);
            killEffectSound = readBool(props, "killEffectSound", killEffectSound);
            slowSwing = readBool(props, "slowSwing", slowSwing);
            slowSwingDelay = readInt(props, "slowSwingDelay", slowSwingDelay);
            clickEffect = readBool(props, "clickEffect", clickEffect);
            modernHotbar = readBool(props, "modernHotbar", modernHotbar);
            hotbarDesign = readInt(props, "hotbarDesign", hotbarDesign);
            hotbarPanelStyle = readInt(props, "hotbarPanelStyle", hotbarPanelStyle);
            hotbarSmooth = readBool(props, "hotbarSmooth", hotbarSmooth);
            brandMode = readInt(props, "brandMode", brandMode);
            hitDelayFix = readBool(props, "hitDelayFix", hitDelayFix);
            invAnimation = readBool(props, "invAnimation", invAnimation);
            invAnimationType = readInt(props, "invAnimationType", invAnimationType);
            invPreventPotion = readBool(props, "invPreventPotion", invPreventPotion);
            uiParticles = readBool(props, "uiParticles", uiParticles);
            oldRod = readBool(props, "oldRod", oldRod);
            oldSneak = readBool(props, "oldSneak", oldSneak);
            oldArmor = readBool(props, "oldArmor", oldArmor);
            oldPush = readBool(props, "oldPush", oldPush);
            // 1.0.3_26：旧的「现代化聊天框/积分栏背景」布尔升级成样式下标。
            // 老配置里开着现代化的，迁移到 Soar 的渐变（Normal）样式，视觉上就是
            // 用户要的「把现代化背景换成 Soar 背景」；新配置没有这个键则保持原版。
            if (props.getProperty("chatPanelStyle") != null) {
               chatPanelStyle = readInt(props, "chatPanelStyle", chatPanelStyle);
            } else {
               chatPanelStyle = readBool(props, "chatTheme", false) ? 1 : 0;
            }
            chatHeightFix = readBool(props, "chatHeightFix", chatHeightFix);
            if (props.getProperty("scorePanelStyle") != null) {
               scorePanelStyle = readInt(props, "scorePanelStyle", scorePanelStyle);
            } else {
               scorePanelStyle = readBool(props, "scoreTheme", false) ? 1 : 0;
            }
            chatPosX = readFloat(props, "chatPosX", chatPosX);
            chatPosY = readFloat(props, "chatPosY", chatPosY);
            scorePosX = readFloat(props, "scorePosX", scorePosX);
            scorePosY = readFloat(props, "scorePosY", scorePosY);
            potionHud = readBool(props, "potionHud", potionHud);
            potionPosX = readFloat(props, "potionPosX", potionPosX);
            potionPosY = readFloat(props, "potionPosY", potionPosY);
            potionPanelStyle = readInt(props, "potionPanelStyle", potionPanelStyle);
            // 1.0.5：首次升级没有这个键时，用「聊天栏的默认底色」(0x80000000)，
            // 而不是用户当前自定义过的聊天栏颜色——药水面板的默认就是原版那种
            // 黑色半透明，之后想改可以单独给它选颜色。
            if (props.getProperty("potionBgColor") != null) {
               potionBgColor = readColor(props, "potionBgColor", potionBgColor);
            } else {
               potionBgColor = -2147483648;
            }
            chatHudScale = readFloat(props, "chatHudScale", chatHudScale);
            scoreHudScale = readFloat(props, "scoreHudScale", scoreHudScale);
            potionHudScale = readFloat(props, "potionHudScale", potionHudScale);
            comboHud = readBool(props, "comboHud", comboHud);
            comboText = props.getProperty("comboText", comboText);
            cpsText = props.getProperty("cpsText", cpsText);
            fpsText = props.getProperty("fpsText", fpsText);
            comboColon = readBool(props, "comboColon", comboColon);
            cpsColon = readBool(props, "cpsColon", cpsColon);
            fpsColon = readBool(props, "fpsColon", fpsColon);
            comboFormat = readInt(props, "comboFormat", comboFormat);
            comboStyle = readInt(props, "comboStyle", comboStyle);
            comboBgColor = readInt(props, "comboBgColor", comboBgColor);
            comboPosX = readFloat(props, "comboPosX", comboPosX);
            comboPosY = readFloat(props, "comboPosY", comboPosY);
            comboHudScale = readFloat(props, "comboHudScale", comboHudScale);
            cpsHud = readBool(props, "cpsHud", cpsHud);
            cpsMode = readInt(props, "cpsMode", cpsMode);
            cpsFormat = readInt(props, "cpsFormat", cpsFormat);
            cpsStyle = readInt(props, "cpsStyle", cpsStyle);
            cpsBgColor = readInt(props, "cpsBgColor", cpsBgColor);
            cpsPosX = readFloat(props, "cpsPosX", cpsPosX);
            cpsPosY = readFloat(props, "cpsPosY", cpsPosY);
            cpsHudScale = readFloat(props, "cpsHudScale", cpsHudScale);
            compassHud = readBool(props, "compassHud", compassHud);
            compassStyle = readInt(props, "compassStyle", compassStyle);
            compassBgColor = readInt(props, "compassBgColor", compassBgColor);
            compassPosX = readFloat(props, "compassPosX", compassPosX);
            compassPosY = readFloat(props, "compassPosY", compassPosY);
            compassHudScale = readFloat(props, "compassHudScale", compassHudScale);
            keysHud = readBool(props, "keysHud", keysHud);
            keysStyle = readInt(props, "keysStyle", keysStyle);
            keysBgColor = readInt(props, "keysBgColor", keysBgColor);
            keysPosX = readFloat(props, "keysPosX", keysPosX);
            keysPosY = readFloat(props, "keysPosY", keysPosY);
            keysHudScale = readFloat(props, "keysHudScale", keysHudScale);
            armorHud = readBool(props, "armorHud", armorHud);
            armorStyle = readInt(props, "armorStyle", armorStyle);
            armorBgColor = readInt(props, "armorBgColor", armorBgColor);
            armorPosX = readFloat(props, "armorPosX", armorPosX);
            armorPosY = readFloat(props, "armorPosY", armorPosY);
            armorHudScale = readFloat(props, "armorHudScale", armorHudScale);
            fpsHud = readBool(props, "fpsHud", fpsHud);
            fpsFormat = readInt(props, "fpsFormat", fpsFormat);
            fpsStyle = readInt(props, "fpsStyle", fpsStyle);
            fpsBgColor = readInt(props, "fpsBgColor", fpsBgColor);
            fpsPosX = readFloat(props, "fpsPosX", fpsPosX);
            fpsPosY = readFloat(props, "fpsPosY", fpsPosY);
            fpsHudScale = readFloat(props, "fpsHudScale", fpsHudScale);
            fpsSpoof = readBool(props, "fpsSpoof", fpsSpoof);
            fpsSpoofMult = readFloat(props, "fpsSpoofMult", fpsSpoofMult);
            fpsDual = readBool(props, "fpsDual", fpsDual);
            hlFillAlpha = readFloat(props, "hlFillAlpha", hlFillAlpha);
            hlOutlineAlpha = readFloat(props, "hlOutlineAlpha", hlOutlineAlpha);
            hlWidth = readFloat(props, "hlWidth", hlWidth);
            hlDepth = readBool(props, "hlDepth", hlDepth);
            hlAnim = readBool(props, "hlAnim", hlAnim);
            defaultsOffApplied = readBool(props, "defaultsOffApplied", defaultsOffApplied);
            hudOriginAppliedV2 = readBool(props, "hudOriginAppliedV2", hudOriginAppliedV2);
            hudPosUserSet = readBool(props, "hudPosUserSet", hudPosUserSet);
            statusBarsOn = readBool(props, "statusBarsOn", statusBarsOn);
            statusArmor = readBool(props, "statusArmor", statusArmor);
            statusExp = readBool(props, "statusExp", statusExp);
            statusHealth = readBool(props, "statusHealth", statusHealth);
            statusFood = readBool(props, "statusFood", statusFood);
            statusAir = readBool(props, "statusAir", statusAir);
            if (!hudPosUserSet && !hudOriginAppliedV2) {
               // 26.12.06_5：除聊天栏 / 计分板以外的 7 块 HUD 归零到左上角，玩家自己拖。
               // 聊天栏和计分板保持各自的原版默认位置。
               potionPosX = 0.0F;
               potionPosY = 0.0F;
               comboPosX = 0.0F;
               comboPosY = 0.0F;
               cpsPosX = 0.0F;
               cpsPosY = 0.0F;
               compassPosX = 0.0F;
               compassPosY = 0.0F;
               keysPosX = 0.0F;
               keysPosY = 0.0F;
               armorPosX = 0.0F;
               armorPosY = 0.0F;
               fpsPosX = 0.0F;
               fpsPosY = 0.0F;
               hudOriginAppliedV2 = true;
               migrated = true;
            }
            if (!hudPosUserSet) {
               // 硬归零：没有「玩家挪过」标记时，每局启动都把这 7 块压到左上角。
               // 不再依赖一次性迁移标记，配置里残留的任何旧坐标都会被覆盖。
               potionPosX = 0.0F;
               potionPosY = 0.0F;
               comboPosX = 0.0F;
               comboPosY = 0.0F;
               cpsPosX = 0.0F;
               cpsPosY = 0.0F;
               compassPosX = 0.0F;
               compassPosY = 0.0F;
               keysPosX = 0.0F;
               keysPosY = 0.0F;
               armorPosX = 0.0F;
               armorPosY = 0.0F;
               fpsPosX = 0.0F;
               fpsPosY = 0.0F;
               hudOriginAppliedV2 = true;
            }
            if (!defaultsOffApplied) {
               // 26.12.02 修正：这里以前无条件 resetAllOptions()，老配置（1.0.2 及更早）
               // 升级上来第一次启动会把用户的全部开关清空、界面尺寸也被打回 1.0。
               // 该标记的真实用途只是「新装时把默认值落一次盘」，升级不应改用户设置，
               // 所以只补标记，不动任何选项。
               defaultsOffApplied = true;
               migrated = true;
            }
            validate();
            if (migrated) {
               saveSoon();
            }
         } else {
            // 1.0.2：没有配置文件时原来直接跳过 validate()，默认值不经过收敛。
            // 正常默认值都在范围内，但这让「首次启动」和「读配置失败」两条路径的
            // 不变量不一致；统一收敛一次。
            // 1.0.4：新装同样标记默认值已应用，否则首次保存后下次启动会把用户刚打开的
            // 开关再次重置。
            resetAllOptions();
            defaultsOffApplied = true;
            validate();
         }
      }
   }

   /** 所有「功能开关」回到关闭，聊天和自定义计分板的内容子项保持正常显示。 */
   private static void resetAllOptions() {
      hurtColorOn = false;
      realDrops = false;
      uiOverride = false;
      uiScale = 1.0F;
      modernFont = false;
      fontShadow = false;
      pauseGameInSettings = true;
      noHurtCam = false;
      blockHitAnim = false;
      hurtBlinkOff = false;
      afterimage = false;
      afterimageSelf = false;
      freelook = false;
      fullbright = false;
      minimalBobbing = false;
      autoSprint = false;
      fovClient = false;
      fovSmooth = false;
      fovSprintOn = false;
      fovSpeedOn = false;
      fovSlowOn = false;
      fovFlyOn = false;
      fovAimOn = false;
      fovWaterOn = false;
      customGlint = false;
      fogModify = false;
      highlightBlock = false;
      selfNameTag = false;
      customSelfName = false;
      customCrosshair = false;
      hideScoreboard = false;
      hideScoreNumbers = false;
      scoreboardCustom = false;
      weatherThroughBlocks = false;
      timeOverride = false;
      motionBlur = false;
      blurAmount = 0.0F;
      hideOwnParticles = false;
      rawInput = false;
      customParticles = false;
      hideMiningParticles = false;
      hideSprintParticles = false;
      imeFix = false;
      leftHanded = false;
      appleSkin = false;
      bloodParticles = false;
      bloodSound = false;
      breadcrumbs = false;
      jumpCircle = false;
      killEffects = false;
      killEffectSound = false;
      slowSwingDelay = 14;
      slowSwing = false;
      clickEffect = false;
      modernHotbar = false;
      hotbarPanelStyle = 0;
      hotbarSmooth = false;
      hitDelayFix = false;
      invAnimation = false;
      invPreventPotion = false;
      uiParticles = false;
      oldRod = false;
      oldSneak = false;
      oldArmor = false;
      oldPush = false;
      chatPanelStyle = 0;
      chatHeightFix = false;
      scorePanelStyle = 0;
      gradientTheme = true;
      gradientPreset = net.client.ui.SoarAccents.DEFAULT_PRESET;
      hlDepth = false;
      hlAnim = false;
      // 隐藏聊天栏/隐藏计分板这类反向开关保持「不隐藏」，文字内容子项保持可读。
      chatVisible = true;
      scoreboardShowTitle = true;
      scoreboardShowNames = true;
      scoreboardShowScores = true;
   }

   public static synchronized void save() {
      File file = configFile();
      File dir = file.getParentFile();
      if (dir != null && !dir.isDirectory()) {
         dir.mkdirs();
      }

      Properties props = new Properties();
      props.setProperty("hurtColorOn", Boolean.toString(hurtColorOn));
      props.setProperty("realDrops", Boolean.toString(realDrops));
      props.setProperty("uiOverride", Boolean.toString(uiOverride));
      props.setProperty("uiScale", Float.toString(uiScale));
      props.setProperty("modernFontFullV2", Boolean.toString(modernFont));
      props.setProperty("fontShadowOn", Boolean.toString(fontShadow));
      props.setProperty("pauseGameInSettings", Boolean.toString(pauseGameInSettings));
      props.setProperty("lightTheme", Boolean.toString(lightTheme));
      props.setProperty("themeColor", toHex(themeColor));
      props.setProperty("gradientTheme", Boolean.toString(gradientTheme));
      props.setProperty("gradientPreset", Integer.toString(gradientPreset));
      props.setProperty("panelOpacity", Integer.toString(panelOpacity));
      props.setProperty("glassMode", Integer.toString(glassMode));
      props.setProperty("dropRest", Boolean.toString(dropRest));
      props.setProperty("hurtColor", Integer.toString(hurtColor));
      props.setProperty("noHurtCam", Boolean.toString(noHurtCam));
      props.setProperty("blockHitAnim", Boolean.toString(blockHitAnim));
      props.setProperty("hurtBlinkOff", Boolean.toString(hurtBlinkOff));
      props.setProperty("afterimage", Boolean.toString(afterimage));
      props.setProperty("freelook", Boolean.toString(freelook));
      props.setProperty("freelookKey", Integer.toString(freelookKey));
      props.setProperty("jumpCircleColor", toHex(jumpCircleColor));
      props.setProperty("afterimageColor", toHex(afterimageColor));
      props.setProperty("afterimageLife", Integer.toString(afterimageLife));
      props.setProperty("afterimageStrength", Float.toString(afterimageStrength));
      props.setProperty("afterimageLayers", Integer.toString(afterimageLayers));
      props.setProperty("afterimageSelf", Boolean.toString(afterimageSelf));
      props.setProperty("fullbright", Boolean.toString(fullbright));
      props.setProperty("minimalBobbing", Boolean.toString(minimalBobbing));
      props.setProperty("autoSprint", Boolean.toString(autoSprint));
      props.setProperty("fovBase", Float.toString(fovBase));
      props.setProperty("fovClient", Boolean.toString(fovClient));
      props.setProperty("fovSmooth", Boolean.toString(fovSmooth));
      props.setProperty("fovGlobal", Float.toString(fovGlobal));
      props.setProperty("fovMin", Float.toString(fovMin));
      props.setProperty("fovMax", Float.toString(fovMax));
      props.setProperty("fovSprintOn", Boolean.toString(fovSprintOn));
      props.setProperty("fovSprint", Float.toString(fovSprint));
      props.setProperty("fovSpeedOn", Boolean.toString(fovSpeedOn));
      props.setProperty("fovSpeed", Float.toString(fovSpeed));
      props.setProperty("fovSlowOn", Boolean.toString(fovSlowOn));
      props.setProperty("fovSlow", Float.toString(fovSlow));
      props.setProperty("fovFlyOn", Boolean.toString(fovFlyOn));
      props.setProperty("fovFly", Float.toString(fovFly));
      props.setProperty("fovAimOn", Boolean.toString(fovAimOn));
      props.setProperty("fovAim", Float.toString(fovAim));
      props.setProperty("fovWaterOn", Boolean.toString(fovWaterOn));
      props.setProperty("fovWater", Float.toString(fovWater));
      props.setProperty("customGlint", Boolean.toString(customGlint));
      props.setProperty("glintColor", toHex(glintColor));
      props.setProperty("fogModify", Boolean.toString(fogModify));
      props.setProperty("fogColor", toHex(fogColor));
      props.setProperty("fogDensity", Float.toString(fogDensity));
      props.setProperty("highlightBlock", Boolean.toString(highlightBlock));
      props.setProperty("highlightFill", toHex(highlightFill));
      props.setProperty("highlightOutline", toHex(highlightOutline));
      props.setProperty("selfNameTag", Boolean.toString(selfNameTag));
      props.setProperty("customSelfName", Boolean.toString(customSelfName));
      props.setProperty("customSelfNameText", customSelfNameText == null ? "" : customSelfNameText);
      props.setProperty("nameBgColor", toHex(nameBgColor));
      props.setProperty("customCrosshair", Boolean.toString(customCrosshair));
      props.setProperty("crosshairColor", toHex(crosshairColor));
      props.setProperty("crosshairMask", crosshairMask);
      props.setProperty("nameTextColor", toHex(nameTextColor));
      props.setProperty("chatBgColor", toHex(chatBgColor));
      props.setProperty("chatVisible", Boolean.toString(chatVisible));
      props.setProperty("hideScoreboard", Boolean.toString(hideScoreboard));
      props.setProperty("hideScoreNumbers", Boolean.toString(hideScoreNumbers));
      props.setProperty("scoreboardBgColor", toHex(scoreboardBgColor));
      props.setProperty("scoreboardCustom", Boolean.toString(scoreboardCustom));
      props.setProperty("scoreboardTitle", scoreboardTitle == null ? "" : scoreboardTitle);
      props.setProperty("scoreboardText", scoreboardText == null ? "" : scoreboardText);
      props.setProperty("scoreboardShowTitle", Boolean.toString(scoreboardShowTitle));
      props.setProperty("scoreboardShowNames", Boolean.toString(scoreboardShowNames));
      props.setProperty("scoreboardShowScores", Boolean.toString(scoreboardShowScores));
      props.setProperty("scoreboardMaxLines", Integer.toString(scoreboardMaxLines));
      props.setProperty("weatherMode", Integer.toString(weatherMode));
      props.setProperty("weatherThroughBlocks", Boolean.toString(weatherThroughBlocks));
      props.setProperty("handForward", Float.toString(handForward));
      props.setProperty("handRight", Float.toString(handRight));
      props.setProperty("handUp", Float.toString(handUp));
      props.setProperty("timeOverride", Boolean.toString(timeOverride));
      props.setProperty("timeTicks", Integer.toString(timeTicks));
      props.setProperty("motionBlur", Boolean.toString(motionBlur));
      props.setProperty("blurAmount", Float.toString(blurAmount));
      props.setProperty("nameBgMigrated", Boolean.toString(nameBgMigrated));
      props.setProperty("hideOwnParticles", Boolean.toString(hideOwnParticles));
      props.setProperty("customParticles", Boolean.toString(customParticles));
      props.setProperty("colorDefaultsMigrated", Boolean.toString(colorDefaultsMigrated));
      props.setProperty("fovDefaultOffMigrated", Boolean.toString(fovDefaultOffMigrated));
      props.setProperty("defaultsOffApplied", Boolean.toString(defaultsOffApplied));
      props.setProperty("hudOriginAppliedV2", Boolean.toString(hudOriginAppliedV2));
      props.setProperty("hudPosUserSet", Boolean.toString(hudPosUserSet));
      props.setProperty("statusBarsOn", Boolean.toString(statusBarsOn));
      props.setProperty("statusArmor", Boolean.toString(statusArmor));
      props.setProperty("statusExp", Boolean.toString(statusExp));
      props.setProperty("statusHealth", Boolean.toString(statusHealth));
      props.setProperty("statusFood", Boolean.toString(statusFood));
      props.setProperty("statusAir", Boolean.toString(statusAir));
      props.setProperty("rawInput", Boolean.toString(rawInput));
      props.setProperty("hideMiningParticles", Boolean.toString(hideMiningParticles));
      props.setProperty("hideSprintParticles", Boolean.toString(hideSprintParticles));
      props.setProperty("critParticleMultiplier", Float.toString(critParticleMultiplier));
      props.setProperty("sharpParticleMultiplier", Float.toString(sharpParticleMultiplier));
      props.setProperty("imeFix", Boolean.toString(imeFix));
      props.setProperty("fireHeight", Integer.toString(fireHeight));
      props.setProperty("leftHanded", Boolean.toString(leftHanded));
      props.setProperty("msClientId", msClientId == null ? "" : msClientId);
      props.setProperty("blurStyle", Integer.toString(blurStyle));
      props.setProperty("appleSkin", Boolean.toString(appleSkin));
      props.setProperty("bloodParticles", Boolean.toString(bloodParticles));
      props.setProperty("bloodSound", Boolean.toString(bloodSound));
      props.setProperty("bloodMultiplier", Integer.toString(bloodMultiplier));
      props.setProperty("breadcrumbs", Boolean.toString(breadcrumbs));
      props.setProperty("breadcrumbColor", toHex(breadcrumbColor));
      props.setProperty("breadcrumbTime", Integer.toString(breadcrumbTime));
      props.setProperty("breadcrumbSpacing", Float.toString(breadcrumbSpacing));
      props.setProperty("jumpCircle", Boolean.toString(jumpCircle));
      props.setProperty("killEffects", Boolean.toString(killEffects));
      props.setProperty("killEffectType", Integer.toString(killEffectType));
      props.setProperty("killEffectMultiplier", Integer.toString(killEffectMultiplier));
      props.setProperty("killEffectSound", Boolean.toString(killEffectSound));
      props.setProperty("slowSwing", Boolean.toString(slowSwing));
      props.setProperty("slowSwingDelay", Integer.toString(slowSwingDelay));
      props.setProperty("clickEffect", Boolean.toString(clickEffect));
      props.setProperty("modernHotbar", Boolean.toString(modernHotbar));
      props.setProperty("hotbarDesign", Integer.toString(hotbarDesign));
      props.setProperty("hotbarPanelStyle", Integer.toString(hotbarPanelStyle));
      props.setProperty("hotbarSmooth", Boolean.toString(hotbarSmooth));
      props.setProperty("brandMode", Integer.toString(brandMode));
      props.setProperty("hitDelayFix", Boolean.toString(hitDelayFix));
      props.setProperty("invAnimation", Boolean.toString(invAnimation));
      props.setProperty("invAnimationType", Integer.toString(invAnimationType));
      props.setProperty("invPreventPotion", Boolean.toString(invPreventPotion));
      props.setProperty("uiParticles", Boolean.toString(uiParticles));
      props.setProperty("oldRod", Boolean.toString(oldRod));
      props.setProperty("oldSneak", Boolean.toString(oldSneak));
      props.setProperty("oldArmor", Boolean.toString(oldArmor));
      props.setProperty("oldPush", Boolean.toString(oldPush));
      props.setProperty("chatPanelStyle", Integer.toString(chatPanelStyle));
      props.setProperty("chatHeightFix", Boolean.toString(chatHeightFix));
      props.setProperty("scorePanelStyle", Integer.toString(scorePanelStyle));
      props.setProperty("chatPosX", Float.toString(chatPosX));
      props.setProperty("chatPosY", Float.toString(chatPosY));
      props.setProperty("scorePosX", Float.toString(scorePosX));
      props.setProperty("scorePosY", Float.toString(scorePosY));
      props.setProperty("potionHud", Boolean.toString(potionHud));
      props.setProperty("potionPosX", Float.toString(potionPosX));
      props.setProperty("potionPosY", Float.toString(potionPosY));
      props.setProperty("potionPanelStyle", Integer.toString(potionPanelStyle));
      props.setProperty("potionBgColor", Integer.toString(potionBgColor));
      props.setProperty("chatHudScale", Float.toString(chatHudScale));
      props.setProperty("scoreHudScale", Float.toString(scoreHudScale));
      props.setProperty("potionHudScale", Float.toString(potionHudScale));
      props.setProperty("comboHud", Boolean.toString(comboHud));
      props.setProperty("comboText", comboText == null ? "Combo" : comboText);
      props.setProperty("cpsText", cpsText == null ? "CPS" : cpsText);
      props.setProperty("fpsText", fpsText == null ? "FPS" : fpsText);
      props.setProperty("comboColon", Boolean.toString(comboColon));
      props.setProperty("cpsColon", Boolean.toString(cpsColon));
      props.setProperty("fpsColon", Boolean.toString(fpsColon));
      props.setProperty("comboFormat", Integer.toString(comboFormat));
      props.setProperty("comboStyle", Integer.toString(comboStyle));
      props.setProperty("comboBgColor", Integer.toString(comboBgColor));
      props.setProperty("comboPosX", Float.toString(comboPosX));
      props.setProperty("comboPosY", Float.toString(comboPosY));
      props.setProperty("comboHudScale", Float.toString(comboHudScale));
      props.setProperty("cpsHud", Boolean.toString(cpsHud));
      props.setProperty("cpsMode", Integer.toString(cpsMode));
      props.setProperty("cpsFormat", Integer.toString(cpsFormat));
      props.setProperty("cpsStyle", Integer.toString(cpsStyle));
      props.setProperty("cpsBgColor", Integer.toString(cpsBgColor));
      props.setProperty("cpsPosX", Float.toString(cpsPosX));
      props.setProperty("cpsPosY", Float.toString(cpsPosY));
      props.setProperty("cpsHudScale", Float.toString(cpsHudScale));
      props.setProperty("compassHud", Boolean.toString(compassHud));
      props.setProperty("compassStyle", Integer.toString(compassStyle));
      props.setProperty("compassBgColor", Integer.toString(compassBgColor));
      props.setProperty("compassPosX", Float.toString(compassPosX));
      props.setProperty("compassPosY", Float.toString(compassPosY));
      props.setProperty("compassHudScale", Float.toString(compassHudScale));
      props.setProperty("keysHud", Boolean.toString(keysHud));
      props.setProperty("keysStyle", Integer.toString(keysStyle));
      props.setProperty("keysBgColor", Integer.toString(keysBgColor));
      props.setProperty("keysPosX", Float.toString(keysPosX));
      props.setProperty("keysPosY", Float.toString(keysPosY));
      props.setProperty("keysHudScale", Float.toString(keysHudScale));
      props.setProperty("armorHud", Boolean.toString(armorHud));
      props.setProperty("armorStyle", Integer.toString(armorStyle));
      props.setProperty("armorBgColor", Integer.toString(armorBgColor));
      props.setProperty("armorPosX", Float.toString(armorPosX));
      props.setProperty("armorPosY", Float.toString(armorPosY));
      props.setProperty("armorHudScale", Float.toString(armorHudScale));
      props.setProperty("fpsHud", Boolean.toString(fpsHud));
      props.setProperty("fpsFormat", Integer.toString(fpsFormat));
      props.setProperty("fpsStyle", Integer.toString(fpsStyle));
      props.setProperty("fpsBgColor", Integer.toString(fpsBgColor));
      props.setProperty("fpsPosX", Float.toString(fpsPosX));
      props.setProperty("fpsPosY", Float.toString(fpsPosY));
      props.setProperty("fpsHudScale", Float.toString(fpsHudScale));
      props.setProperty("fpsSpoof", Boolean.toString(fpsSpoof));
      props.setProperty("fpsSpoofMult", Float.toString(fpsSpoofMult));
      props.setProperty("fpsDual", Boolean.toString(fpsDual));
      props.setProperty("hlFillAlpha", Float.toString(hlFillAlpha));
      props.setProperty("hlOutlineAlpha", Float.toString(hlOutlineAlpha));
      props.setProperty("hlWidth", Float.toString(hlWidth));
      props.setProperty("hlDepth", Boolean.toString(hlDepth));
      props.setProperty("hlAnim", Boolean.toString(hlAnim));
      File tmp = new File(file.getPath() + ".tmp");

      try {
         OutputStreamWriter out = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8);

         try {
            props.store(out, "Client 1.8.9 settings");
         } catch (Throwable var9) {
            try {
               out.close();
            } catch (Throwable var7) {
               var9.addSuppressed(var7);
            }

            throw var9;
         }

         out.close();

         try {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException var8) {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
         }

         dirty = false;
      } catch (Exception var10) {
         ClientLog.warn("配置写入失败: " + file, var10);
      }
   }

   public static void saveSoon() {
      dirty = true;
   }

   public static synchronized void flushIfDirty() {
      if (dirty) {
         long now = System.currentTimeMillis();
         if (now - lastFlush >= 2000L) {
            lastFlush = now;
            save();
         }
      }
   }

   public static void validate() {
      uiScale = clamp(uiScale, 0.1F, 2.0F);
      afterimageLife = clamp(afterimageLife, 200, 4000);
      jumpCircleColor = 0xFF000000 | (jumpCircleColor & 0x00FFFFFF);
      afterimageStrength = clamp(afterimageStrength, 0.2F, 2.0F);
      afterimageLayers = clamp(afterimageLayers, 0, 10);
      fireHeight = clamp(fireHeight, 0, 100);
      panelOpacity = clamp(panelOpacity, 0, 100);
      fovBase = clamp(fovBase, 30.0F, 110.0F);
      fovGlobal = clamp(fovGlobal, 0.5F, 1.5F);
      fovMin = clamp(fovMin, 10.0F, 110.0F);
      fovMax = clamp(fovMax, 30.0F, 160.0F);
      if (fovMax <= fovMin) {
         fovMax = fovMin + 10.0F;
      }
      fovSprint = clamp(fovSprint, 10.0F, 160.0F);
      fovSpeed = clamp(fovSpeed, 10.0F, 160.0F);
      fovSlow = clamp(fovSlow, 10.0F, 160.0F);
      fovFly = clamp(fovFly, 10.0F, 160.0F);
      fovAim = clamp(fovAim, 10.0F, 160.0F);
      fovWater = clamp(fovWater, 10.0F, 160.0F);
      // 1.0.1_14：不再把受击色剥成不透明（旧代码这里是 hurtColor &= 0xFFFFFF），
      // 原版受击染色的 alpha 是 0.30，剥掉 alpha 会让自定义色变成整块不透明红光。
      if (afterimageColor < 0) {
         afterimageColor = 16777215;
      }
      blurAmount = clamp(blurAmount, 0.0F, 1.0F);
      blurStyle = clamp(blurStyle, 0, 1);
      breadcrumbTime = clamp(breadcrumbTime, 1, 150);
      breadcrumbSpacing = Math.max(0.1F, Math.min(8.0F, breadcrumbSpacing));
      bloodMultiplier = clamp(bloodMultiplier, 1, 10);
      killEffectType = clamp(killEffectType, 0, 3);
      killEffectMultiplier = clamp(killEffectMultiplier, 1, 10);
      slowSwingDelay = clamp(slowSwingDelay, 2, 20);
      hotbarDesign = clamp(hotbarDesign, 0, 2);
      hotbarPanelStyle = clamp(hotbarPanelStyle, 0, 9);
      brandMode = clamp(brandMode, 0, 2);
      invAnimationType = clamp(invAnimationType, 0, 1);
      gradientPreset = clamp(gradientPreset, 0, net.client.ui.SoarAccents.count() - 1);
      chatPanelStyle = clamp(chatPanelStyle, 0, 9);
      scorePanelStyle = clamp(scorePanelStyle, 0, 9);
      chatPosX = clamp(chatPosX, 0.0F, 1.0F);
      chatPosY = clamp(chatPosY, 0.0F, 1.0F);
      scorePosX = clamp(scorePosX, 0.0F, 1.0F);
      scorePosY = clamp(scorePosY, 0.0F, 1.0F);
      potionPosX = clamp(potionPosX, 0.0F, 1.0F);
      potionPosY = clamp(potionPosY, 0.0F, 1.0F);
      potionPanelStyle = clamp(potionPanelStyle, 0, 9);
      chatHudScale = clamp(chatHudScale, 0.01F, 2.0F);
      scoreHudScale = clamp(scoreHudScale, 0.01F, 2.0F);
      potionHudScale = clamp(potionHudScale, 0.01F, 2.0F);
      if (comboText == null || comboText.trim().isEmpty()) {
         comboText = "Combo";
      }
      if (comboText.length() > 16) {
         comboText = comboText.substring(0, 16);
      }
      comboFormat = clamp(comboFormat, 0, 7);
      comboStyle = clamp(comboStyle, 0, 9);
      comboPosX = clamp(comboPosX, 0.0F, 1.0F);
      comboPosY = clamp(comboPosY, 0.0F, 1.0F);
      comboHudScale = clamp(comboHudScale, 0.01F, 2.0F);
      cpsMode = clamp(cpsMode, 0, 2);
      cpsFormat = clamp(cpsFormat, 0, 7);
      cpsStyle = clamp(cpsStyle, 0, 9);
      cpsPosX = clamp(cpsPosX, 0.0F, 1.0F);
      cpsPosY = clamp(cpsPosY, 0.0F, 1.0F);
      cpsHudScale = clamp(cpsHudScale, 0.01F, 2.0F);
      compassStyle = clamp(compassStyle, 0, 9);
      compassPosX = clamp(compassPosX, 0.0F, 1.0F);
      compassPosY = clamp(compassPosY, 0.0F, 1.0F);
      compassHudScale = clamp(compassHudScale, 0.01F, 2.0F);
      keysStyle = clamp(keysStyle, 0, 9);
      keysPosX = clamp(keysPosX, 0.0F, 1.0F);
      keysPosY = clamp(keysPosY, 0.0F, 1.0F);
      keysHudScale = clamp(keysHudScale, 0.01F, 2.0F);
      armorStyle = clamp(armorStyle, 0, 9);
      armorPosX = clamp(armorPosX, 0.0F, 1.0F);
      armorPosY = clamp(armorPosY, 0.0F, 1.0F);
      armorHudScale = clamp(armorHudScale, 0.01F, 2.0F);
      fpsFormat = clamp(fpsFormat, 0, 7);
      fpsStyle = clamp(fpsStyle, 0, 9);
      fpsPosX = clamp(fpsPosX, 0.0F, 1.0F);
      fpsPosY = clamp(fpsPosY, 0.0F, 1.0F);
      fpsHudScale = clamp(fpsHudScale, 0.01F, 2.0F);
      fpsSpoofMult = clamp(fpsSpoofMult, 0.5F, 10.0F);
      hlFillAlpha = clamp(hlFillAlpha, 0.0F, 1.0F);
      hlOutlineAlpha = clamp(hlOutlineAlpha, 0.0F, 1.0F);
      hlWidth = clamp(hlWidth, 1.0F, 10.0F);
      scoreboardMaxLines = clamp(scoreboardMaxLines, 1, 15);
      if (scoreboardTitle == null) {
         scoreboardTitle = "";
      }
      if (scoreboardTitle.length() > 48) {
         scoreboardTitle = scoreboardTitle.substring(0, 48);
      }
      if (scoreboardText == null) {
         scoreboardText = "";
      }
      // 1.0.2_18：这里原来无条件写死 scoreboardCustom / scoreboardShowTitle = true，
      // 导致设置里的开关关掉后、下次启动又被强行打开（用户配置被静默覆盖）。
      scoreboardText = scoreboardText.replace("\r", "");
      if (scoreboardText.length() > 960) {
         scoreboardText = scoreboardText.substring(0, 960);
      }
   }

   // ---- 1.0.1_2：恢复默认设置 ---- //

   /** 类加载时抓一份「字段声明时的默认值」，用于「重置所有设置」。 */
   private static final java.util.Map<String, Object> DEFAULTS = new java.util.HashMap<>();

   static {
      for (java.lang.reflect.Field f : ClientConfig.class.getDeclaredFields()) {
         int mod = f.getModifiers();
         if (!java.lang.reflect.Modifier.isStatic(mod) || java.lang.reflect.Modifier.isFinal(mod)) {
            continue;
         }
         String name = f.getName();
         // 内部状态与账号绑定信息不属于「客户端设置」，重置时保留
         if (name.equals("loaded") || name.equals("dirty") || name.equals("lastFlush") || name.equals("msClientId")
            || name.equals("DEFAULTS")) {
            continue;
         }
         try {
            f.setAccessible(true);
            Object v = f.get(null);
            if (v != null) {
               DEFAULTS.put(name, v);
            }
         } catch (Throwable ignored) {
         }
      }
   }

   /** 把除账号绑定外的所有设置恢复成默认值（不写盘，调用方决定何时保存）。 */
   public static synchronized void resetAll() {
      for (java.lang.reflect.Field f : ClientConfig.class.getDeclaredFields()) {
         Object def = DEFAULTS.get(f.getName());
         if (def == null) {
            continue;
         }
         try {
            f.setAccessible(true);
            f.set(null, def);
         } catch (Throwable ignored) {
         }
      }
      validate();
   }

   private static int clamp(int v, int lo, int hi) {
      return v < lo ? lo : (v > hi ? hi : v);
   }

   private static float clamp(float v, float lo, float hi) {
      return v < lo ? lo : (v > hi ? hi : v);
   }

   private static boolean readBool(Properties props, String key, boolean def) {
      String v = props.getProperty(key);
      return v == null ? def : Boolean.parseBoolean(v.trim());
   }

   private static String readString(Properties props, String key, String def) {
      String v = props.getProperty(key);
      return v == null ? def : v;
   }

   private static int readInt(Properties props, String key, int def) {
      try {
         String v = props.getProperty(key);
         return v == null ? def : Integer.parseInt(v.trim());
      } catch (Exception var4) {
         return def;
      }
   }

   private static float readFloat(Properties props, String key, float def) {
      try {
         String v = props.getProperty(key);
         return v == null ? def : Float.parseFloat(v.trim());
      } catch (Exception var4) {
         return def;
      }
   }

   private static int readColor(Properties props, String key, int def) {
      try {
         String v = props.getProperty(key);
         if (v == null) {
            return def;
         } else {
            v = v.trim();
            if (v.startsWith("#")) {
               v = v.substring(1);
            }

            if (v.length() == 6) {
               v = "FF" + v;
            }

            return (int)Long.parseLong(v, 16);
         }
      } catch (Exception var4) {
         return def;
      }
   }

   public static String t(String zh, String en) {
      return langIndex() == 0 ? zh : en;
   }

   public static String toHex(int argb) {
      return String.format("#%08X", argb);
   }
}
