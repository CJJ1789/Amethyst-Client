package net.client.settings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SettingsSpec {
   public static final int K_HEADER = -1;
   public static final int K_TOGGLE = 0;
   public static final int K_VALUE = 1;
   public static final int K_COLOR = 2;
   public static final int K_CYCLE = 3;
   /** 1.0.1_3：危险动作（重置设置）单独一种行类型，别再和 K_CYCLE 抢 3。 */
   public static final int K_RESET = 4;
   public static final int K_ACTION = 5;
   /** 1.0.3_10：卡片内的第二枚开关（不单独成卡）。用于把两个同类开关并进同一张卡片。 */
   public static final int K_TOGGLE_INLINE = 6;
   public static final int FOV_ON = 6;
   public static final int FOV_BASE = 7;
   /** 1.0.2：FOV 子项的键值以前散在 ClientScreen 里当裸数字用，这里补成具名常量。 */
   public static final int FOV_SMOOTH = 84;
   public static final int FOV_GLOBAL = 85;
   public static final int FOV_SPRINT_ON = 86;
   public static final int FOV_SPRINT = 87;
   public static final int FOV_SPEED_ON = 88;
   public static final int FOV_SPEED = 89;
   public static final int FOV_SLOW_ON = 90;
   public static final int FOV_SLOW = 91;
   public static final int FOV_FLY_ON = 92;
   public static final int FOV_FLY = 93;
   public static final int FOV_AIM_ON = 94;
   public static final int FOV_AIM = 95;
   public static final int FOV_WATER_ON = 96;
   public static final int FOV_WATER = 97;
   public static final int GLINT_ON = 14;
   public static final int GLINT_COLOR = 15;
   public static final int FOG_ON = 16;
   public static final int FOG_COLOR = 17;
   public static final int FOG_DENSITY = 19;
   public static final int HL_ON = 20;
   public static final int HL_FILL = 21;
   public static final int HL_OUTLINE = 22;
   public static final int NAME_ON = 23;
   public static final int NAME_BG = 24;
   public static final int NAME_TEXT = 25;
   public static final int CHAT_COLOR = 27;
   public static final int SB_COLOR = 29;
   public static final int WEATHER = 30;
   public static final int WEATHER_ROOF = 31;
   public static final int RAW_INPUT = 32;
   public static final int TIME_ON = 35;
   public static final int TIME_TICKS = 36;
   public static final int BLUR_ON = 37;
   public static final int BLUR_AMOUNT = 38;
   public static final int HURT_ON = 39;
   public static final int HURT_COLOR = 40;
   public static final int DROP_ON = 42;
   public static final int CROSSHAIR_ON = 43;
   public static final int CROSSHAIR_COLOR = 44;
   public static final int CROSSHAIR_EDIT = 45;
   public static final int NO_HURT = 46;
   public static final int FULLBRIGHT = 47;
   public static final int MIN_BOB = 48;
   public static final int AUTO_SPRINT = 49;
   public static final int FREELOOK_ON = 63;
   public static final int FREELOOK_KEY = 64;
   public static final int DROP_REST = 65;
   public static final int UI_OVERRIDE = 66;
   public static final int THEME_COLOR = 103;
   public static final int MODERN_FONT = 104;
   /** 1.0.1：玻璃显示模式（关闭 / 全部玻璃 / 仅未染色玻璃）。 */
   public static final int GLASS_MODE = 110;
   public static final int HIDE_PARTICLES = 71;
   public static final int FIRE_HEIGHT = 72;
   public static final int SCREEN_DIM = 50;
   public static final int CHAT_VISIBLE = 52;
   public static final int SCORE_VISIBLE = 53;
   public static final int SCORE_NO_NUMBERS = 54;
   /** 1.0.1：自定义计分板内容开关 + 编辑入口。 */
   public static final int SCORE_CUSTOM = 105;
   public static final int SCORE_EDIT = 106;
   public static final int HAND_FWD = 73;
   public static final int HAND_RIGHT = 74;
   public static final int HAND_UP = 75;
   /** 1.0.1：第一人称左手主手（仅视觉）。 */
   public static final int LEFT_HANDED = 109;
   public static final int PARTICLE_ON = 76;
   public static final int CRIT_MULT = 77;
   public static final int SHARP_MULT = 78;
   /** 1.0.1 新增：中文输入法修复开关（Windows / IMM32）。 */
   public static final int IME_FIX = 80;
   /** 1.0.1_9 新增：挖掘粒子 / 脚步粒子开关。 */
   public static final int MINING_PARTICLES = 82;
   public static final int SPRINT_PARTICLES = 83;
   // 1.0.1_29：attack-feel（原 98）不再是设置项——后台常开，界面上已无开关，key 98 空出来不再使用。
   public static final int BLUR_STYLE = 102;
   public static final int BLOCKHIT_ON = 55;
   /** 1.0.1：受击时血条闪烁（默认关闭，血条不再抖动/闪烁）。 */
   public static final int HEART_BLINK = 111;
   // ---- 1.0.2_1：设置面板不透明度 ----
   // 1.0.2_2：key 112–115 重新接回面板（淡入时长 / 渐变起止色 / 模糊聊天）。
   // 之前当成「Blur 配置页已经能改的重复项」删掉了，用户要求 Blur 的选项在客户端里改全。
   public static final int FADE_TIME = 112;
   public static final int GRADIENT_START = 113;
   public static final int GRADIENT_END = 114;
   public static final int BLUR_CHAT = 115;
   public static final int PANEL_OPACITY = 116;
   // ---- 1.0.3：Soar 功能移植 ----
   public static final int APPLE_ON = 117;
   public static final int BLOOD_ON = 118;
   public static final int BLOOD_SOUND = 119;
   public static final int BREAD_ON = 120;
   public static final int BREAD_COLOR = 121;
   public static final int BREAD_TIME = 122;
   public static final int JUMP_ON = 123;
   public static final int KILL_ON = 124;
   public static final int KILL_TYPE = 125;
   public static final int KILL_MULT = 126;
   public static final int KILL_SOUND = 127;
   public static final int HOTBAR_ON = 130;
   public static final int HOTBAR_DESIGN = 131;
   public static final int HOTBAR_SMOOTH = 132;
   public static final int BRAND_MODE = 135;
   public static final int INV_ANIM = 139;
   public static final int INV_ANIM_TYPE = 140;
   public static final int INV_POTION = 141;
   public static final int INV_PARTICLE = 142;
   public static final int OLD_ROD = 143;
   public static final int OLD_SNEAK = 144;
   public static final int OLD_ARMOR = 145;
   public static final int OLD_PUSH = 146;
   public static final int CHAT_THEME = 152;
   public static final int SCORE_THEME = 153;
   /** 1.0.3_26：Soar 渐变主题选择（对话框入口）。 */
   /** 1.0.3_27：热键栏 / 名字标签的 Soar 面板样式（0=原版，1..9 见 PANEL_STYLE_NAMES）。 */
   public static final int HOTBAR_THEME = 173;
   /** 1.0.3_30：客户端设置页暂停单人游戏。 */
   public static final int PAUSE_GAME = 177;
   /** 1.0.3：客户端 MD3 界面的整体尺寸（0.1x–2.0x，1.0x 为原始大小，小于 1 即整体缩小）。 */
   public static final int UI_SCALE = 178;
   // ---- 1.0.5：HUD 位置自定义 + 药水效果 HUD ----
   /** 自定义聊天栏位置（关 = 原版 2,20）。 */
   public static final int CHAT_POS_CUSTOM = 179;
   /** 自定义计分板位置（关 = 原版右上角）。 */
   public static final int SCORE_POS_CUSTOM = 180;
   /** 药水效果 HUD 总开关。 */
   public static final int POTION_HUD = 181;
   /** 药水面板样式（-1 跟随聊天栏 / 0..9 HudTheme 样式）。 */
   public static final int POTION_THEME = 182;
   /** 打开 HUD 位置编辑页（拖动三块面板）。 */
   public static final int HUD_LAYOUT_EDIT = 183;
   /** 三块 HUD 的缩放（0.01–2.00）。 */
   public static final int CHAT_HUD_SCALE = 184;
   public static final int SCORE_HUD_SCALE = 185;
   public static final int POTION_HUD_SCALE = 186;
   /** 药水面板「默认」样式的底色。 */
   public static final int POTION_BG = 187;
   // ---- 1.0.7：连击 / CPS / 指南针 / 按键显示 ----
   public static final int COMBO_HUD = 188;
   /** 连击文字（点开是文字输入页，可填中文，默认 Combo）。 */
   public static final int COMBO_TEXT = 189;
   public static final int COMBO_FORMAT = 190;
   public static final int COMBO_STYLE = 191;
   public static final int COMBO_SIZE = 192;
   public static final int CPS_HUD = 193;
   public static final int CPS_MODE = 194;
   public static final int CPS_FORMAT = 195;
   public static final int CPS_STYLE = 196;
   public static final int CPS_SIZE = 197;
   public static final int COMPASS_HUD = 198;
   public static final int COMPASS_STYLE = 199;
   public static final int COMPASS_SIZE = 200;
   public static final int KEYS_HUD = 201;
   public static final int KEYS_STYLE = 202;
   public static final int KEYS_SIZE = 203;
   /** 四块 HUD 在「默认」样式下的底色 / 透明度。 */
   public static final int COMBO_BG = 204;
   public static final int CPS_BG = 205;
   public static final int COMPASS_BG = 206;
   public static final int KEYS_BG = 207;
   /** 26.12.06：护甲/手持物品耐久 + FPS。 */
   public static final int ARMOR_HUD = 208;
   public static final int ARMOR_STYLE = 209;
   public static final int ARMOR_BG = 210;
   public static final int ARMOR_SIZE = 211;
   public static final int FPS_HUD = 212;
   public static final int FPS_FORMAT = 213;
   public static final int FPS_STYLE = 214;
   public static final int FPS_BG = 215;
   public static final int FPS_SIZE = 216;
   public static final int FPS_SPOOF = 217;
   public static final int FPS_SPOOF_MULT = 218;
   /** 「/」后面那一位是否显示（单独开关）。 */
   public static final int FPS_DUAL = 219;
   /** FPS / CPS 的自定义标签文字（编辑页与连击共用）。 */
   public static final int FPS_TEXT = 220;
   public static final int CPS_TEXT = 221;
   /** 「样式冒号」开关：打开后模板里标签和数字之间用 ":" 连接。 */
   public static final int COMBO_COLON = 222;
   public static final int CPS_COLON = 223;
   public static final int FPS_COLON = 224;

   /** 26.12.06_5：热键栏分类下的「状态条显示」卡片与五个子开关。 */
   public static final int STATUS_ON = 225;
   public static final int STATUS_ARMOR = 226;
   public static final int STATUS_EXP = 227;
   public static final int STATUS_HEALTH = 228;
   public static final int STATUS_FOOD = 229;
   public static final int STATUS_AIR = 230;
   public static final int HL_ANIM = 154;
   public static final int BREAD_SPACING = 155;
   public static final int BLOOD_MULT = 156;
   public static final int CHAT_HEIGHT_FIX = 158;
   public static final int FONT_SHADOW = 159;
   public static final int CUSTOM_SELF_NAME = 160;
   public static final int CUSTOM_SELF_NAME_EDIT = 161;
   // ---- 1.0.4：Soar 的慢速挥动 / 点击特效 ----
   public static final int SLOW_SWING = 162;
   public static final int SLOW_SWING_DELAY = 163;
   public static final int CLICK_EFFECT = 164;
   // ---- 1.0.3_10：跳跃圆环独立配色 ----
   public static final int JUMP_COLOR = 165;
   // 166..171（挥手残影 / 层数 / 强度 / 自定义颜色 / 手部发光描边 / 发光预设）1.0.3_17 整体删除：
   // 固定管线只能靠「同一只手多画几遍」来做描边/光晕/拖影，观感就是一堆剑叠在一起，做不到就撤掉。
   public static final int HL_FILL_ALPHA = 148;
   public static final int HL_OUTLINE_ALPHA = 149;
   public static final int HL_WIDTH = 150;
   public static final int HL_DEPTH = 151;
   public static final int AF_ON = 56;
   public static final int AF_COLOR = 57;
   public static final int AF_LIFE = 58;
   public static final int AF_STR = 59;
   public static final int AF_LAYERS = 60;
   public static final int AF_SELF = 61;
   public static final int G_SCREEN = 220;
   public static final int G_HAND = 223;
   public static final int G_PARTICLES = 225;
   public static final int G_GLASS = 226;
   public static final int G_SWING = 200;
   public static final int G_HURT = 201;
   public static final int G_GAMMA = 202;
   public static final int G_BOB = 203;
   public static final int G_SPRINT = 204;
   public static final int G_FOV = 205;
   public static final int G_GLINT = 206;
   public static final int G_FOG = 207;
   public static final int G_HL = 208;
   public static final int G_NAME = 209;
   public static final int G_CHAT = 210;
   public static final int G_SB = 211;
   public static final int G_WEATHER = 212;
   public static final int G_TIME = 213;
   public static final int G_BLUR = 215;
   public static final int G_MOUSE = 214;
   public static final int G_DROP = 218;
   public static final int G_CROSSHAIR = 219;
   public static final int G_BLOCKHIT = 221;
   public static final int G_AFTERIMAGE = 222;
   public static final int G_FREELOOK = 224;
   public static final int G_APPLESKIN = 227;
   public static final int G_BREAD = 228;
   public static final int G_JUMP = 229;
   public static final int G_KILLFX = 230;
   public static final int G_HOTBAR = 232;
   public static final int G_BRAND = 234;
   public static final int G_INV = 235;
   public static final int G_HUD = 236;
   // 216 = ESP、217 = 饰品 是运行时 addon 占用的 id，这里改用 240..243 避免撞车。
   public static final int G_COMBO = 240;
   public static final int G_CPS = 241;
   public static final int G_COMPASS = 242;
   public static final int G_KEYS = 243;
   public static final int G_ARMOR = 244;
   public static final int G_FPS = 245;
   public static final int G_COMBAT = 237;
   public static final int G_FONT = 238;
   /** 1.0.3：背景模糊与渐变色从「客户端设置」中独立出来。 */
   public static final int G_BACKGROUND = 239;
   public static final int GROUPS = 36;
   public static final int[][] ROWS = new int[][]{
      {-1, -1, 221},
      {0, 221, 55},
      {6, 221, 143},
      {6, 221, 144},
      {6, 221, 145},
      {6, 221, 146},
      {0, 221, 111},
      {1, 221, 72},
      {-1, -1, 222},
      {0, 222, 56},
      {2, 222, 57},
      {1, 222, 58},
      {1, 222, 59},
      {1, 222, 60},
      {0, 222, 61},
      {-1, -1, 201},
      {0, 201, 39},
      {2, 201, 40},
      {-1, -1, 202},
      {0, 202, 47},
      {-1, -1, 214},
      {0, 214, 32},
      {-1, -1, 204},
      {0, 204, 49},
      {-1, -1, 203},
      {0, 203, 46},
      {0, 203, 48},
      {-1, -1, 205},
      {0, 205, 6},
      {1, 205, 7},
      {0, 205, 84},
      {1, 205, 85},
      {0, 205, 86},
      {1, 205, 87},
      {0, 205, 88},
      {1, 205, 89},
      {0, 205, 90},
      {1, 205, 91},
      {0, 205, 92},
      {1, 205, 93},
      {0, 205, 94},
      {1, 205, 95},
      {0, 205, 96},
      {1, 205, 97},
      {-1, -1, 206},
      {0, 206, 14},
      {2, 206, 15},
      {-1, -1, 207},
      {0, 207, 16},
      {2, 207, 17},
      {1, 207, 19},
      {-1, -1, 208},
      {0, 208, 20},
      {2, 208, 21},
      {2, 208, 22},
      // 26.12.06_2：高亮填充/描边透明度两项已删（颜色自带 alpha，重复了）。
      {1, 208, 150},
      {0, 208, 151},
      {0, 208, 154},
      {-1, -1, 209},
      {0, 209, 23},
      {2, 209, 24},
      {2, 209, 25},
      {0, 209, 160},
      {5, 209, 161},
      {-1, -1, 210},
      {1, 210, 184},
      {0, 210, 52},
      {0, 210, 80},
      {3, 210, 152},
      {2, 210, 27},
      {0, 210, 158},
      {-1, -1, 211},
      {1, 211, 185},
      {0, 211, 53},
      {0, 211, 54},
      {3, 211, 153},
      {2, 211, 29},
      {0, 211, 105},
      {5, 211, 106},
      {-1, -1, 236},
      {1, 236, 186},
      {0, 236, 181},
      {3, 236, 182},
      {2, 236, 187},
      {-1, -1, 212},
      {3, 212, 30},
      {0, 212, 31},
      {-1, -1, 213},
      {0, 213, 35},
      {1, 213, 36},
      {-1, -1, 215},
      {0, 215, 37},
      {1, 215, 38},
      {3, 215, 102},
      {-1, -1, 218},
      {0, 218, 42},
      {0, 218, 65},
      {-1, -1, 220},
      {5, 220, 103},
      {1, 220, 116},
      {1, 220, 178},
      {0, 220, 66},
      {0, 220, 142},
      {0, 220, 104},
      {0, 220, 159},
      {0, 220, 177},
      {0, 220, 164},
      {-1, -1, 239},
      {1, 239, 50},
      {1, 239, 112},
      {2, 239, 113},
      {2, 239, 114},
      {0, 239, 115},
      {-1, -1, 219},
      {0, 219, 43},
      {2, 219, 44},
      {5, 219, 45},
      {-1, -1, 223},
      {0, 223, 109},
      {1, 223, 73},
      {1, 223, 74},
      {1, 223, 75},
      {0, 223, 162},
      {1, 223, 163},
      {-1, -1, 224},
      {0, 224, 63},
      {5, 224, 64},
      {-1, -1, 225},
      {0, 225, 76},
      {1, 225, 77},
      {1, 225, 78},
      {0, 225, 71},
      {0, 225, 82},
      {0, 225, 83},
      {0, 225, 118},
      // 26.12.06_2：血液音效改成「启用血液粒子」卡片里的内联副开关，倍率跟在它后面。
      {6, 225, 119},
      {1, 225, 156},
      {-1, -1, 227},
      // 「启用苹果皮」是 APPLE SKIN 分类自己的开关，之前误挂到热键栏(232)，
      // 导致 227 分类没有条目、设置页显示 “APPLE SKIN / 0 settings”。
      {0, 227, 117},
      {-1, -1, 228},
      {0, 228, 120},
      {2, 228, 121},
      {1, 228, 122},
      {1, 228, 155},
      {-1, -1, 229},
      {0, 229, 123},
      {2, 229, 165},
      {-1, -1, 230},
      {0, 230, 124},
      {3, 230, 125},
      {1, 230, 126},
      {0, 230, 127},
      {-1, -1, 232},
      {0, 232, 130},
      {6, 232, 132},
      {3, 232, 173},
      {3, 232, 131},
      {0, 232, 226},
      {0, 232, 227},
      {0, 232, 228},
      {0, 232, 229},
      {0, 232, 230},
      {-1, -1, 234},
      {3, 234, 135},
      {-1, -1, 235},
      {0, 235, 139},
      {3, 235, 140},
      {0, 235, 141},
      {-1, -1, 226},
      {3, 226, 110},
      {-1, -1, 240},
      {0, 240, 188},
      {5, 240, 189},
      {3, 240, 190},
      {3, 240, 191},
      {2, 240, 204},
      {1, 240, 192},
      {0, 240, 222},
      {-1, -1, 241},
      {0, 241, 193},
      {3, 241, 194},
      {3, 241, 195},
      {5, 241, 221},
      {3, 241, 196},
      {2, 241, 205},
      {1, 241, 197},
      {0, 241, 223},
      {-1, -1, 242},
      {0, 242, 198},
      {3, 242, 199},
      {2, 242, 206},
      {1, 242, 200},
      {-1, -1, 243},
      {0, 243, 201},
      {3, 243, 202},
      {2, 243, 207},
      {1, 243, 203},
      {-1, -1, 244},
      {0, 244, 208},
      {3, 244, 209},
      {2, 244, 210},
      {1, 244, 211},
      {-1, -1, 245},
      {0, 245, 212},
      {3, 245, 213},
      {5, 245, 220},
      {3, 245, 214},
      {2, 245, 215},
      {1, 245, 216},
      {0, 245, 219},
      {0, 245, 224},
      {0, 245, 217},
      {1, 245, 218},
   };
   /**
    * 1.0.2_2：ROWS 里每一行是不是「一个设置项的第一行」。
    * 排序会把行按英文名重排，重排后「紧跟上一个开关」这种位置判断会误把两个无关的项
    * 粘成一张卡（比如 模糊聊天界面 + 模糊渐入时长）。这里在切分阶段就把结果记下来，
    * 界面按标记切，不再靠位置猜。
    */
   public static final boolean[] UNIT_HEAD = new boolean[ROWS.length];
   public static final String[] GROUP_NAME_ZH = new String[46];
   public static final String[] GROUP_NAME_EN = new String[46];
   public static final String[][] LABELS = new String[][]{
      {"", ""},
      {"受击无抖动", "No hurt shake"},
      {"伽马满亮度", "Gamma fullbright"},
      {"最小视角摇晃", "Minimal bobbing"},
      {"自动疾跑", "Auto sprint"},
      {"客户端 FOV", "Client FOV"},
      {"默认 FOV", "Default FOV"},
      {"疾跑强度", "Sprint strength"},
      {"速度药水强度", "Speed strength"},
      {"迟缓强度", "Slowness strength"},
      {"飞行强度", "Flying strength"},
      {"拉弓强度", "Aiming strength"},
      {"水下强度", "Submerged strength"},
      {"自定义附魔光效", "Custom glint"},
      {"光效颜色", "Glint color"},
      {"自定义迷雾", "Custom fog"},
      {"迷雾颜色", "Fog color"},
      {"", ""},
      {"迷雾浓度", "Fog density"},
      {"准星方块高亮", "Block highlight"},
      {"高亮填充色", "Highlight fill"},
      {"高亮描边色", "Highlight outline"},
      {"自己名字标签", "Self name tag"},
      {"名字背景色", "Name background"},
      {"名字文字色", "Name text"},
      {"", ""},
      {"聊天框颜色", "Chat color"},
      {"", ""},
      {"计分板颜色", "Score color"},
      {"天气", "Weather"},
      {"天气可穿过头顶方块", "Weather through roofs"},
      {"原始鼠标输入（仅限电脑端）", "Raw mouse input (desktop only)"},
      {"", ""},
      {"界面语言", "Language"},
      {"覆盖世界时间（仅画面）", "Override world time (visual)"},
      {"时间点", "Time of day "},
      {"动态模糊", "Motion blur"},
      {"模糊强度", "Blur strength"},
      {"自定义受击颜色", "Custom hurt color"},
      {"受击颜色", "Hurt color"},
      {"", ""},
      {"真实掉落物", "Realistic 3D item drops"},
      {"自定义准星", "Custom crosshair"},
      {"准星颜色", "Crosshair color"},
      {"编辑准星", "Edit crosshair "},
      {"受击无抖动", "No hurt camera shake"},
      {"伽马满亮度", "Gamma fullbright"},
      {"最小视角摇晃", "Minimal view bobbing"},
      {"自动疾跑", "Auto sprint"},
      {"背景模糊强度", "Backdrop blur strength"},
      {"", ""},
      {"隐藏聊天栏", "Hide chat"},
      {"隐藏计分板", "Hide scoreboard"},
      {"隐藏计分板红色数字", "Hide red score numbers"},
      {"旧动画", "Old animations"},
      {"受击残影", "Hit afterimage"},
      {"残影颜色", "Afterimage color"},
      {"残影持续时间", "Afterimage duration "},
      {"残影不透明度", "Afterimage opacity"},
      {"柔光层数", "Glow layers"},
      {"自己也留下残影", "Include yourself"},
      {"", ""},
      {"自由视角", "Freelook "},
      {"绑定按键", "Bind key "},
      {"落地后完全静止", "Rest fixed on ground "},
      {"接管原版界面", "Override vanilla UI"},
      {"", ""}, // key 67 was the old smooth-font pack; removed in the MD3 rebuild.
      {"", ""}, // theme is controlled by the app-bar toggle now.
      {"已安装模组", "Installed mods"},
      {"", ""},
      {"隐藏自身粒子", "Hide own particles"},
      {"火焰高度", "Fire height"},
      {"前后偏移", "Forward / back offset"},
      {"左右偏移", "Left / right offset"},
      {"上下偏移", "Up / down offset"},
      {"自定义粒子", "Custom particles"},
      {"暴击粒子倍率", "Crit particle multiplier"},
      {"锋利粒子倍率", "Sharpness particle multiplier"},
      {"", ""},
      {"中文输入法修复（仅限电脑端）", "Chinese IME fix (desktop only)"},
      {"重置所有设置", "Reset all settings"},
      {"隐藏挖掘粒子", "Hide mining particles"},
      {"隐藏脚下粒子", "Hide footstep particles"},
      {"平滑过渡", "Smooth transition"},
      {"整体倍率", "Overall multiplier"},
      {"疾跑 FOV 开关", "Sprint FOV"},
      {"疾跑 FOV", "Sprint FOV value"},
      {"速度 FOV 开关", "Speed FOV"},
      {"速度 FOV", "Speed FOV value"},
      {"迟缓 FOV 开关", "Slowness FOV"},
      {"迟缓 FOV", "Slowness FOV value"},
      {"飞行 FOV 开关", "Flying FOV"},
      {"飞行 FOV", "Flying FOV value"},
      {"瞄准 FOV 开关", "Aiming FOV"},
      {"瞄准 FOV", "Aiming FOV value"},
      {"水下 FOV 开关", "Underwater FOV"},
      {"水下 FOV", "Underwater FOV value"},
      // 1.0.1_29：key 98（攻击手感优化）的界面开关已移除，这条文案保留占位以维持
      // LABELS 与 key 的一一对应（LABELS[key - 1]），后续 key 不要再往前挪。
      {"攻击手感优化", "Attack feel"},
      {"", ""},
      {"", ""},
      {"", ""},
      {"动态模糊样式", "Blur style"},
      {"主题色", "Theme color"},
      {"现代化字体", "Modern font"}, // 104
      {"自定义计分板内容", "Custom scoreboard content"},
      {"编辑计分板内容", "Edit scoreboard content"},
      {"", ""},
      {"", ""},
      {"左手模式", "Left hand"},
      {"隐藏玻璃", "Hide glass"},
      // key 111
      {"关闭受击闪烁", "No hurt blink"},
      // key 112~115：Blur 自己的参数，1.0.2_2 起接回客户端设置。
      {"模糊渐入时长", "Blur fade time"},
      {"渐变起始色", "Gradient start"},
      {"渐变结束色", "Gradient end"},
      {"模糊聊天界面", "Blur chat"},
      // key 116：客户端设置自己的背景不透明度
      {"背景不透明度", "Panel opacity"},
      // ---- 1.0.3：Soar 功能移植 ----
      {"启用苹果皮", "Apple skin"}, // 117
      {"启用血液粒子", "Blood particles"}, // 118
      {"血液音效", "Blood sound"}, // 119
      {"面包屑", "Breadcrumbs"}, // 120
      {"面包屑颜色", "Breadcrumb color"}, // 121
      {"面包屑保留时长", "Breadcrumb lifetime"}, // 122
      {"跳跃圆环", "Jump circle"}, // 123
      {"启用击杀特效", "Kill effects"}, // 124
      {"击杀特效类型", "Kill effect type"}, // 125
      {"击杀特效倍率", "Kill effect multiplier"}, // 126
      {"击杀特效音效", "Kill effect sound"}, // 127
      {"", ""}, // 128 已移除：击杀音效没有任何作用
      {"", ""}, // 129 已移除：同上
      {"soar热键栏", "soar hotbar"}, // 130
      {"热键栏样式", "Hotbar design"}, // 131
      {"选中框平滑", "Smooth selection"}, // 132
      {"启用攻击范围圈", "Reach circles"}, // 133
      {"范围圈线宽", "Reach circle width"}, // 134
      {"伪装", "Spoof"}, // 135
      {"攻击延迟修复", "Hit delay fix"}, // 136
      {"", ""}, // 137 已移除：物品栏功能常开
      {"", ""}, // 138 已移除：背景由动态模糊接管
      {"物品栏动画", "Inventory animation"}, // 139
      {"物品栏动画样式", "Inventory animation style"}, // 140
      {"阻止药水效果移屏", "Prevent potion shift"}, // 141
      {"客户端UI粒子", "UI particles"}, // 142
      {"旧版鱼竿动画", "Old rod animation"}, // 143
      {"旧版潜行动画", "Old sneak animation"}, // 144
      {"旧版盔甲损坏", "Old armor damage"}, // 145
      {"旧版推挤挥臂", "Old pushing swing"}, // 146
      {"HUD 主题（原版风格）", "HUD Theme Vanilla"}, // 147
      {"高亮填充透明度", "Highlight fill alpha"}, // 148
      {"高亮描边透明度", "Highlight outline alpha"}, // 149
      {"高亮描边宽度", "Highlight outline width"}, // 150
      {"高亮穿透方块", "Highlight through blocks"}, // 151
      {"聊天框面板", "Chat panel"}, // 152
      {"计分板面板", "Score panel"}, // 153
      {"方块高亮动画", "Highlight animation"}, // 154
      {"面包屑间距", "Breadcrumb spacing"}, // 155
      {"血液粒子倍率", "Blood particle multiplier"}, // 156
      {"", ""}, // 157（血液音效触发模式已删除，1.0.3_24）
      {"聊天框高度修复", "Chat height fix"}, // 158
      {"字体阴影", "Font shadow"}, // 159
      {"自定义自身名称", "Custom own name"}, // 160
      {"编辑自身名称", "Edit own name"}, // 161
      {"慢速挥动", "Slow swing"}, // 162
      {"挥动时长", "Swing duration"}, // 163
      {"点击特效", "Click effect"}, // 164
      {"跳跃圆环颜色", "Jump circle color"}, // 165
      // 166..171 已随手部残影/发光一起删除（1.0.3_17），占位补空以保持下标对齐。
      {"", ""}, // 166
      {"", ""}, // 167
      {"", ""}, // 168
      {"", ""}, // 169
      {"", ""}, // 170
      {"", ""}, // 171
      {"", ""}, // 172 已移除：主题色入口直接打开渐变色板
      {"热键栏面板", "Hotbar panel"}, // 173
      {"", ""}, // 174 已移除：名字标签保留原版背景
      {"", ""}, // 175 已移除
      {"", ""}, // 176 已移除
      {"暂停游戏", "Pause game"}, // 177
      {"UI 窗口尺寸", "UI window size"}, // 178
      // ---- 1.0.5：HUD 位置 + 药水效果 ----
      {"自定义聊天栏位置", "Custom chat position"}, // 179
      {"自定义计分板位置", "Custom scoreboard position"}, // 180
      {"药水效果显示", "Potion effects HUD"}, // 181
      {"药水面板样式", "Potion panel style"}, // 182
      {"编辑 HUD 位置", "Edit HUD layout"}, // 183
      {"聊天栏大小", "Chat size"}, // 184
      {"计分板大小", "Scoreboard size"}, // 185
      {"药水面板大小", "Potion panel size"}, // 186
      {"药水背景颜色", "Potion background"}, // 187
      // ---- 1.0.7：连击 / CPS / 指南针 / 按键显示 ----
      {"连击计数器", "Combo counter"}, // 188
      {"连击文字", "Combo label"}, // 189
      {"连击显示格式", "Combo layout"}, // 190
      {"连击背景样式", "Combo background"}, // 191
      {"连击面板大小", "Combo panel size"}, // 192
      {"CPS 显示", "CPS display"}, // 193
      {"CPS 显示哪一侧", "CPS side"}, // 194
      {"CPS 显示格式", "CPS layout"}, // 195
      {"CPS 背景样式", "CPS background"}, // 196
      {"CPS 面板大小", "CPS panel size"}, // 197
      {"指南针", "Compass"}, // 198
      {"指南针背景样式", "Compass background"}, // 199
      {"指南针大小", "Compass size"}, // 200
      {"按键显示", "Keystrokes"}, // 201
      {"按键背景样式", "Keystrokes background"}, // 202
      {"按键显示大小", "Keystrokes size"}, // 203
      {"连击背景颜色", "Combo background color"}, // 204
      {"CPS 背景颜色", "CPS background color"}, // 205
      {"指南针背景颜色", "Compass background color"}, // 206
      {"按键背景颜色", "Keystrokes background color"}, // 207
      {"护甲与手持耐久", "Armor & held durability"}, // 208
      {"耐久背景样式", "Durability background"}, // 209
      {"耐久背景颜色", "Durability background color"}, // 210
      {"耐久面板大小", "Durability panel size"}, // 211
      {"FPS 显示", "FPS display"}, // 212
      {"FPS 显示格式", "FPS layout"}, // 213
      {"FPS 背景样式", "FPS background"}, // 214
      {"FPS 背景颜色", "FPS background color"}, // 215
      {"FPS 面板大小", "FPS panel size"}, // 216
      {"FPS 伪装", "FPS spoof"}, // 217
      {"FPS 伪装倍率", "FPS spoof multiplier"}, // 218
      {"FPS 双值显示", "FPS dual value"}, // 219
      {"FPS 文字", "FPS label"}, // 220
      {"CPS 文字", "CPS label"}, // 221
      {"连击样式冒号", "Combo colon"}, // 222
      {"CPS 样式冒号", "CPS colon"}, // 223
      {"FPS 样式冒号", "FPS colon"}, // 224
      {"状态条隐藏", "Hide status bars"}, // 225
      {"隐藏护甲条", "Hide armor bar"}, // 226
      {"隐藏经验条", "Hide experience bar"}, // 227
      {"隐藏血条", "Hide health bar"}, // 228
      {"隐藏饥饿条", "Hide hunger bar"}, // 229
      {"隐藏氧气条", "Hide oxygen bar"} // 230
   };
   public static final String[][] WEATHER_NAMES = new String[][]{{"跟随", "Follow"}, {"晴", "Clear"}, {"雨", "Rain"}, {"雷暴", "Storm"}, {"雪", "Snow"}};

   public static final String[][] GLASS_MODE_NAMES = new String[][]{
      {"关闭", "Off"},
      {"全部玻璃", "All glass"},
      {"仅未染色玻璃", "Clear glass only"}
   };

   /**
    * 动态模糊的两种实现（1.0.3 起完全换成 Soar 的 MotionBlurMod）：
    * 0 = 累积缓冲（固定管线 glAccum），1 = 着色器（motion_blur.json 双趟混合）。
    */
   public static final String[][] BLUR_STYLE_NAMES = new String[][]{
      {"累积缓冲", "Accum"},
      {"着色器", "Shader"}
   };

   /** 1.0.3：Soar 击杀特效的四种。 */
   public static final String[][] KILL_EFFECT_NAMES = new String[][]{
      {"闪电", "Lightning"},
      {"火焰", "Flames"},
      {"云", "Cloud"},
      {"血液", "Blood"}
   };

   public static final String[][] HOTBAR_DESIGN_NAMES = new String[][]{
      {"普通", "Normal"},
      {"Soar", "Soar"},
      {"Chill", "Chill"}
   };

   
   public static final String[][] BRAND_NAMES = new String[][]{
      {"Vanilla", "Vanilla"},
      {"Forge", "Forge"},
      {"Legacy Fabric（不伪装）", "Legacy Fabric (none)"}
   };

   public static final String[][] INV_ANIM_NAMES = new String[][]{
      {"缩放", "Normal"},
      {"回弹", "BackIn"}
   };

   /**
    * 1.0.3_26：HUD 背景样式 —— 原版 + Soar {@code HUDMod.drawBackground} 的九种 Mod Theme。
    * 下标与 {@code net.client.util.HudTheme} 的 STYLE_* 常量一一对应。
    */
   /** 连击用的八种排版（顺序即 {@code HudExtras.format} 的下标），示例值统一用 0。 */
   public static final String[][] COMBO_FORMAT_NAMES = new String[][]{
      {"Combo 0", "Combo 0"},
      {"0 Combo", "0 Combo"},
      {"[Combo 0]", "[Combo 0]"},
      {"[0 Combo]", "[0 Combo]"},
      {"<Combo 0>", "<Combo 0>"},
      {"<0 Combo>", "<0 Combo>"},
      {"<Combo> 0", "<Combo> 0"},
      {"0 <Combo>", "0 <Combo>"}
   };

   /** CPS 用的八种排版，和连击同一套模板，只是标签换成 CPS。 */
   public static final String[][] CPS_FORMAT_NAMES = new String[][]{
      {"CPS 0", "CPS 0"},
      {"0 CPS", "0 CPS"},
      {"[CPS 0]", "[CPS 0]"},
      {"[0 CPS]", "[0 CPS]"},
      {"<CPS 0>", "<CPS 0>"},
      {"<0 CPS>", "<0 CPS>"},
      {"<CPS> 0", "<CPS> 0"},
      {"0 <CPS>", "0 <CPS>"}
   };

   /** CPS 显示哪一侧。 */
   public static final String[][] CPS_SIDE_NAMES = new String[][]{
      {"左键", "Left"},
      {"右键", "Right"},
      {"左右", "Both"}
   };

   /** FPS 排版：当前/上限、只显示当前、无空格。 */
   public static final String[][] FPS_FORMAT_NAMES = new String[][]{
      {"FPS 0", "FPS 0"},
      {"0 FPS", "0 FPS"},
      {"[FPS 0]", "[FPS 0]"},
      {"[0 FPS]", "[0 FPS]"},
      {"<FPS 0>", "<FPS 0>"},
      {"<0 FPS>", "<0 FPS>"},
      {"<FPS> 0", "<FPS> 0"},
      {"0 <FPS>", "0 <FPS>"}
   };

   public static final String[][] PANEL_STYLE_NAMES = new String[][]{
      {"默认", "Default"},
      {"渐变", "Gradient"},
      {"发光", "Glow"},
      {"描边", "Outline"},
      {"原版黑", "Vanilla"},
      {"描边发光", "Outline Glow"},
      {"原版黑发光", "Vanilla Glow"},
      {"阴影", "Shadow"},
      {"深色", "Dark"},
      {"浅色", "Light"}
   };


   public static List<String> validate() {
      List<String> problems = new ArrayList<>();
      Set<Integer> groups = new HashSet<>();
      Set<Integer> keys = new HashSet<>();

      for (int[] row : ROWS) {
         if (row[0] == -1 && row[2] > 0 && !groups.add(row[2])) {
            problems.add("分组 id 重复: " + row[2]);
         }
      }

      for (int[] rowx : ROWS) {
         int kind = rowx[0];
         int parent = rowx[1];
         int key = rowx[2];
         if (kind != -1) {
            if (parent > 0 && !groups.contains(parent)) {
               problems.add("分组未定义: " + parent + "（key " + key + "）");
            }

            if (key > 0) {
               if (!keys.add(key)) {
                  problems.add("功能 key 重复: " + key);
               }

               if (key > LABELS.length) {
                  problems.add("key " + key + " 超出 LABELS 范围(" + LABELS.length + ")");
               } else if (LABELS[key - 1][0].trim().isEmpty() && LABELS[key - 1][1].trim().isEmpty()) {
                  problems.add("key " + key + " 没有文案（行表/文案表错位）");
               }
            }
         }
      }

      // 1.0.1_31：顺带自检排序结果——分类 A→Z、分类内条目 A→Z、同一分类的行必须连续，
      // 后续加设置时如果忘了给英文名或者把行插错位置，启动日志会直接报出来，不会静默乱序。
      List<int[]> strayRows = new ArrayList<>();
      List<SettingGroup> ordered = parseGroups(strayRows);

      String lastGroupKey = null;
      String lastGroupName = null;

      for (SettingGroup group : ordered) {
         String groupKey = group.key();

         if (lastGroupKey != null && groupKey.compareTo(lastGroupKey) < 0) {
            problems.add("分类顺序不是 A→Z: " + lastGroupName + " 之后出现 " + group.name());
         }

         lastGroupKey = groupKey;
         lastGroupName = group.name();

         if (group.units.isEmpty()) {
            problems.add("分类 " + group.id + " 没有任何条目");
         }

         String lastUnitKey = null;
         String lastUnitName = null;
         int start = group.units.isEmpty() ? 0 : 1;

         if (group.id == G_FOV) {
            if (group.units.isEmpty() || group.units.get(0).head[2] != FOV_ON) {
               problems.add("FOV 分类没有把客户端 FOV 开关置顶");
            } else {
               // 置顶项不参与后面的 A→Z 比较，否则第二项必然小于 Client FOV。
               lastUnitKey = null;
               lastUnitName = null;
               start = 1;
            }
         }

         for (int ui = start; ui < group.units.size(); ui++) {
            SettingUnit unit = group.units.get(ui);
            String unitKey = unit.key();

            if (lastUnitKey != null && unitKey.compareTo(lastUnitKey) < 0) {
               problems.add("分类 " + group.id + " 内条目顺序不是 A→Z: " + lastUnitName + " 之后出现 " + unit.name());
            }

            lastUnitKey = unitKey;
            lastUnitName = unit.name();
         }
      }

      for (int[] stray : strayRows) {
         if (stray[1] > 0) {
            problems.add("分类内的行被别的行隔开（parent " + stray[1] + "，key " + stray[2] + "），会从界面上消失");
         }
      }

      return problems;
   }

   /**
    * 1.0.3_27：聊天 / 计分板的原版背景颜色挂在面板样式下面，只有「默认」时显示；
    * 切到渐变/发光等面板后子行折叠，不再出现单独的背景开关或透明度。
    */
   public static boolean unitVisible(int headKey) {
      if (headKey == CHAT_COLOR) {
         return net.client.ClientConfig.chatPanelStyle == 0;
      }
      if (headKey == SB_COLOR) {
         return net.client.ClientConfig.scorePanelStyle == 0;
      }
      // 26.12.06_9：只有热键栏自己的样式/面板/平滑挂在 soar热键栏 总开关下；
      // 护甲/经验/血条/饥饿/氧气是独立 HUD 元素，不跟热键栏开关联动。
      if (isHotbarDependent(headKey)) {
         return net.client.ClientConfig.modernHotbar;
      }
      if (isBgColor(headKey)) {
         return styleOf(headKey) == 0;
      }
      return true;
   }

   /** 子行跟随所属面板样式：样式不是「默认」时，背景颜色子行不渲染。 */
   public static boolean unitChildVisible(int headKey, int childKey) {
      if (childKey == CHAT_COLOR) {
         return net.client.ClientConfig.chatPanelStyle == 0;
      }
      if (childKey == SB_COLOR) {
         return net.client.ClientConfig.scorePanelStyle == 0;
      }
      if (isHotbarDependent(childKey)) {
         return net.client.ClientConfig.modernHotbar;
      }
      // 药水面板的「默认」样式才有单独的背景色，切到其它样式时收起。
      if (childKey == POTION_BG) {
         return net.client.ClientConfig.potionPanelStyle == 0;
      }
      // 26.12.06_2：连击 / CPS / 指南针 / 按键 / 护甲 / FPS 六块的背景色同理——
      // 只有样式停在「默认」时才显示「背景颜色」，切到任何一种自绘样式都收起。
      if (isBgColor(childKey)) {
         return styleOf(childKey) == 0;
      }
      return true;
   }

   /** 这些背景色行只服务「默认」样式。 */
   private static boolean isBgColor(int key) {
      return key == COMBO_BG || key == CPS_BG || key == COMPASS_BG
            || key == KEYS_BG || key == ARMOR_BG || key == FPS_BG;
   }

   /** 挂在「soar热键栏」总开关下的设置；总开关关闭时整组隐藏。 */
   private static boolean isHotbarDependent(int key) {
      return key == HOTBAR_DESIGN || key == HOTBAR_THEME || key == HOTBAR_SMOOTH;
   }

   /** 背景色行对应的样式项当前值（0 = 默认）。 */
   private static int styleOf(int key) {
      switch (key) {
         case COMBO_BG: return net.client.ClientConfig.comboStyle;
         case CPS_BG: return net.client.ClientConfig.cpsStyle;
         case COMPASS_BG: return net.client.ClientConfig.compassStyle;
         case KEYS_BG: return net.client.ClientConfig.keysStyle;
         case ARMOR_BG: return net.client.ClientConfig.armorStyle;
         case FPS_BG: return net.client.ClientConfig.fpsStyle;
         default: return 0;
      }
   }

   /** 改这些样式项会增减卡片行，选完要重建详情页。 */
   public static boolean styleAffectsLayout(int key) {
      return key == CHAT_THEME || key == SCORE_THEME || key == POTION_THEME
            || key == COMBO_STYLE || key == CPS_STYLE || key == COMPASS_STYLE
            || key == KEYS_STYLE || key == ARMOR_STYLE || key == FPS_STYLE
            || key == HOTBAR_ON;
   }

   private static void gname(int id, String zh, String en) {
      GROUP_NAME_ZH[id - 200] = zh;
      GROUP_NAME_EN[id - 200] = en;
   }

   // ---- 1.0.1_29：设置界面按英文名 A→Z 排列 ----

   /**
    * 一项设置 = 首行（开关 / 多值胶囊 / 标题）+ 跟在它后面的子行（数值、颜色、样式、编辑按钮）。
    * 子行跟着首行走，不单独参与排序，否则「动态模糊」的滑块会被字母顺序甩到别的开关下面。
    */
   private static final class SettingUnit {
      final int[] head;
      final List<int[]> rows = new ArrayList<>();

      SettingUnit(int[] head) {
         this.head = head;
         this.rows.add(head);
      }

      /** 排序键：英文文案的小写形式（不区分大小写）。 */
      String key() {
         return this.name().toLowerCase(java.util.Locale.ROOT);
      }

      /** 英文名原文，用于自检信息。 */
      String name() {
         int i = this.head[2] - 1;
         String en = i >= 0 && i < LABELS.length ? LABELS[i][1] : "";
         return en == null ? "" : en;
      }
   }

   /** 左栏的一个分类及其条目。 */
   private static final class SettingGroup {
      final int id;
      final int[] header;
      final List<SettingUnit> units = new ArrayList<>();

      SettingGroup(int id, int[] header) {
         this.id = id;
         this.header = header;
      }

      String key() {
         return this.name().toLowerCase(java.util.Locale.ROOT);
      }

      /** 分类英文名原文，用于自检信息。 */
      String name() {
         int i = this.id - 200;
         String en = i >= 0 && i < GROUP_NAME_EN.length ? GROUP_NAME_EN[i] : "";
         return en == null ? "" : en;
      }
   }

   private static final java.util.Comparator<SettingGroup> BY_GROUP_NAME = new java.util.Comparator<SettingGroup>() {
      public int compare(SettingGroup a, SettingGroup b) {
         return a.key().compareTo(b.key());
      }
   };

   private static final java.util.Comparator<SettingUnit> BY_SETTING_NAME = new java.util.Comparator<SettingUnit>() {
      public int compare(SettingUnit a, SettingUnit b) {
         return a.key().compareTo(b.key());
      }
   };

   /**
    * 按当前 ROWS 的排布切出「分类 → 设置项」结构。
    * 1.0.1_31：切分规则改成——行首是开关就开新的一项；行首不是开关（数值/颜色/样式）时，
    * 只有紧跟在开关后面才算它的子行，否则自己就是独立一项（比如第一人称手臂三个偏移量互不从属，
    * 各自参与排序，不会被粘成一块）。
    */
   private static List<SettingGroup> parseGroups(List<int[]> looseOut) {
      List<SettingGroup> groups = new ArrayList<>();
      int i = 0;

      while (i < ROWS.length) {
         int[] row = ROWS[i];

         if (row[0] == K_HEADER) {
            SettingGroup group = new SettingGroup(row[2], row);
            i++;

            while (i < ROWS.length && ROWS[i][0] != K_HEADER && ROWS[i][1] == row[2]) {
               int[] member = ROWS[i];

               if (startsNewUnit(group, member)) {
                  group.units.add(new SettingUnit(member));
               } else {
                  group.units.get(group.units.size() - 1).rows.add(member);
               }

               i++;
            }

            groups.add(group);
         } else {
            if (looseOut != null) {
               looseOut.add(row);
            }
            i++;
         }
      }

      return groups;
   }

   private static boolean startsNewUnit(SettingGroup group, int[] member) {
      if (group.units.isEmpty() || member[0] == K_TOGGLE) {
         return true;
      }
      // 这两项看着像上面开关的子行，其实是独立设置，各自成卡。
      if (member[2] == FIRE_HEIGHT || member[2] == PANEL_OPACITY) {
         return true;
      }
      // 1.0.3_26：聊天/计分板的背景样式是独立下拉选择，不能挂到上一个开关卡片下面。
      if (member[2] == CHAT_THEME || member[2] == SCORE_THEME) {
         return true;
      }
      // 1.0.5：「编辑 HUD 位置」是独立入口，排序后可能紧跟在某个开关后面，
      // 不能因此被当成那个开关的子行。
      if (member[2] == HUD_LAYOUT_EDIT) {
         return true;
      }
      // 1.0.3_28：聊天/计分板背景颜色是面板样式卡片的子行，紧跟在样式后面。
      int lastHead = group.units.get(group.units.size() - 1).head[2];
      if ((member[2] == CHAT_COLOR && lastHead == CHAT_THEME)
            || (member[2] == SB_COLOR && lastHead == SCORE_THEME)) {
         return false;
      }
      // 上一项的头不是开关，说明它是独立滑块，当前行不能挂在它下面
      return group.units.get(group.units.size() - 1).head[0] != K_TOGGLE;
   }

   /**
    * 把 ROWS 原地重排成「分类按英文名 A→Z，分类内的设置项也按英文名 A→Z」。
    * 就地重排（System.arraycopy 回写）是因为 ROWS 是 public static final，引用不能被替换；
    * 界面的渲染、滚动、点击全部按 ROWS 的顺序工作，排好之后不用再改 ClientScreen。
    */
   private static void sortAlphabetically() {
      List<int[]> loose = new ArrayList<>();
      List<SettingGroup> groups = parseGroups(loose);

      java.util.Collections.sort(groups, BY_GROUP_NAME);

      for (SettingGroup group : groups) {
         // 组内第一行是开关时把它当「总开关」钉在最上面，其余设置项按英文名 A→Z。
         SettingUnit master = null;
         if (!group.units.isEmpty() && group.units.get(0).head[0] == K_TOGGLE) {
            master = group.units.remove(0);
         }
         java.util.Collections.sort(group.units, BY_SETTING_NAME);
         if (master != null) {
            group.units.add(0, master);
         }

         if (group.id == G_FOV) {
            // FOV 组按产品要求把「客户端 FOV」开关置顶，其余仍按英文名 A→Z。
            for (int i = 0; i < group.units.size(); i++) {
               if (group.units.get(i).head[2] == FOV_ON) {
                  SettingUnit first = group.units.remove(i);
                  group.units.add(0, first);
                  break;
               }
            }
            for (int i = 1; i < group.units.size(); i++) {
               // 从第二个开始排序，避免把置顶开关又排回去。
               java.util.List<SettingUnit> rest = group.units.subList(1, group.units.size());
               java.util.Collections.sort(rest, BY_SETTING_NAME);
               break;
            }
         }
      }

      int n = 0;

      for (SettingGroup group : groups) {
         ROWS[n] = group.header;
         UNIT_HEAD[n] = true;
         n++;

         for (SettingUnit unit : group.units) {
            int j = 0;
            for (int[] row : unit.rows) {
               ROWS[n] = row;
               UNIT_HEAD[n] = (j == 0);
               n++;
               j++;
            }
         }
      }

      for (int[] row : loose) {
         ROWS[n] = row;
         UNIT_HEAD[n] = true;
         n++;
      }

      if (n != ROWS.length) {
         throw new IllegalStateException("设置表重排后行数不一致: " + n + " != " + ROWS.length);
      }
   }

   private SettingsSpec() {
   }

   static {
      gname(200, "旧动画", "Old Animations");
      gname(201, "受击反馈", "HURT FEEDBACK");
      gname(202, "亮度", "BRIGHTNESS");
      gname(203, "视角摇晃", "VIEW BOBBING");
      gname(204, "疾跑", "SPRINT");
      gname(205, "FOV / 视场角", "FIELD OF VIEW");
      gname(206, "附魔光效", "ENCHANT GLINT");
      gname(207, "迷雾", "FOG");
      gname(208, "方块高亮", "BLOCK HIGHLIGHT");
      gname(209, "名字标签", "NAME TAG");
      gname(210, "聊天框", "CHAT");
      gname(211, "计分板", "SCOREBOARD");
      gname(212, "天气", "WEATHER");
      gname(213, "世界时间", "WORLD TIME");
      gname(214, "鼠标灵敏度", "MOUSE");
      gname(215, "动态模糊", "MOTION BLUR");
      gname(218, "真实掉落物", "REALISTIC DROPS");
      gname(219, "准星", "CROSSHAIR");
      gname(220, "客户端设置", "CLIENT SETTINGS");
      gname(221, "动画", "ANIMATIONS");
      gname(222, "受击残影", "HIT AFTERIMAGE");
      gname(223, "第一人称手臂", "FIRST PERSON HAND");
      gname(224, "自由视角", "FREELOOK");
      gname(225, "粒子", "PARTICLES");
      gname(226, "玻璃", "GLASS");
      gname(227, "苹果皮", "APPLE SKIN");
      gname(228, "面包屑", "BREADCRUMBS");
      gname(229, "跳跃圆环", "JUMP CIRCLE");
      gname(230, "击杀特效", "KILL EFFECTS");
      gname(232, "热键栏", "Hotbar");
      gname(234, "客户端伪装", "CLIENT SPOOF");
      gname(235, "物品栏设置", "INVENTORY SETTINGS");
      gname(236, "药水效果显示", "POTION EFFECTS");
      gname(240, "连击计数器", "COMBO COUNTER");
      gname(241, "CPS 显示", "CPS");
      gname(242, "指南针", "COMPASS");
      gname(243, "按键显示", "KEYSTROKES");
      gname(244, "护甲与手持物品", "ARMOR & HELD");
      gname(245, "FPS 显示", "FPS");
      gname(237, "战斗", "COMBAT");
      gname(238, "字体", "FONTS");
      gname(239, "页面背景设置", "PAGE BACKGROUND");
      // 1.0.1_29：分类与条目统一按英文名 A→Z 排序（显示文案仍跟随游戏语言，排序只看英文名；必须在 gname 初始化完之后做）
      sortAlphabetically();
   }
}
