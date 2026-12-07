package net.amethystcos;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * 把「饰品」分类接进 Amethyst Client 1.0.3 的设置界面。
 *
 * <p>沿用客户端自带 esp-addon 示例对这套界面的做法，不动客户端定长的 {@code SettingsSpec.ROWS} /
 * {@code LABELS}（它们有 A→Z 重排和行数自检，往里加行会直接炸），而是：
 * <ul>
 *   <li>{@code ClientScreen#buildGroups} 的 TAIL 注入：往 {@code groups} 里插一个
 *       id=217 的分类，行 key 用 300+ 这段客户端自身不占用的独立编号；</li>
 *   <li>{@code label(int)} 的 HEAD 注入：给这些行提供中英文案；</li>
 *   <li>{@code SettingsValues#isOn / toggle} 的 HEAD 注入：开关的绘制状态与点击翻转。</li>
 * </ul>
 *
 * <p>客户端 1.0.3 自身的分组 id 已用到 239（{@code SettingsSpec.G_BACKGROUND}），名字表按
 * 200+ 长度 40 开；200–239 里空闲的 id 只有 216 / 217 / 231 / 233，esp-addon 示例占用 216，
 * 本模组用 217。客户端自身设置 key 最大到 178（{@code SettingsSpec.UI_SCALE}），esp-addon 示例
 * 占用 300–322，本模组用 323–327（饰品 323–325、YSM 326–327），两段都不与现成设置撞车。
 */
public final class AmethystSettings {

    /** 分类 id。217 = 名字表（200–239）里未被客户端与 esp-addon 占用的空闲格。 */
    public static final int GROUP_ID = 217;

    /** 动作行：打开饰品面板（key 名沿用自早期的总开关，现不再承担开关语义）。 */
    public static final int KEY_ENABLED = 323;
    /** 开关：是否把本机这套饰品也套到其他玩家身上。 */
    public static final int KEY_SHOW_OTHERS = 324;
    /** 动作行：打开饰品面板。 */
    public static final int KEY_OPEN_PANEL = 325;
    /** 开关：YSM 总开关（关掉后 YSM 停渲染/动画/加载并释放缓存）。 */
    public static final int KEY_YSM_ENABLED = 326;
    /** 动作行：打开 YSM 模型面板（客户端自带的 CB 风格界面）。 */
    public static final int KEY_YSM_PANEL = 327;

    /** 行类型，和客户端 {@code SettingsSpec} 一致。 */
    private static final int KIND_TOGGLE = 0;
    private static final int KIND_ACTION = 5;

    /** 下标 = key - KEY_ENABLED；[0] 中文、[1] 英文。 */
    private static final String[][] LABELS = {
            {"CheatBreaker 饰品面板", "CheatBreaker cosmetics"},
            {"显示他人饰品", "Show cosmetics on others"},
            {"打开饰品面板", "Open cosmetics panel"},
            {"YSM 模型", "YSM models"},
            {"打开 YSM 模型面板", "Open YSM model panel"}
    };

    private static boolean resolved;
    private static boolean failedLogged;

    private static Field groupsField;
    private static Field groupUnitsField;
    private static Field groupIdField;
    private static Field unitRowsField;
    private static Constructor<?> groupCtor;
    private static Constructor<?> unitCtor;
    private static Constructor<?> rowCtor;
    private static Method groupNameEn;
    private static Method groupNameZh;

    private AmethystSettings() {
    }

    /** 是不是本模组的开关 key（不是返回 null，让客户端走自己的逻辑）。 */
    public static Boolean toggleState(int key) {
        if (key == KEY_SHOW_OTHERS) {
            return Boolean.valueOf(CosmeticsConfig.showOthers);
        }
        if (key == KEY_YSM_ENABLED) {
            return Boolean.valueOf(ysmEnabled());
        }
        return null;
    }

    /** 翻转本模组的开关；不是本模组的 key 返回 false。 */
    public static boolean toggle(int key) {
        if (key == KEY_SHOW_OTHERS) {
            CosmeticsConfig.showOthers = !CosmeticsConfig.showOthers;
            CosmeticsConfig.save();
            return true;
        }
        if (key == KEY_YSM_ENABLED) {
            setYsmEnabled(!ysmEnabled());
            return true;
        }
        return false;
    }

    /** 行文案；不是本模组的 key 返回 null。 */
    public static String labelFor(int key) {
        int index = key - KEY_ENABLED;
        if (index < 0 || index >= LABELS.length) {
            return null;
        }
        return LABELS[index][ClientLang.index()];
    }

    /** 是否本模组的动作行（点它要打开饰品面板）。 */
    public static boolean isOpenPanelKey(int key) {
        // 323 现在是「打开 CheatBreaker 饰品面板」这一行动作（原来那个总开关已删）。
        return key == KEY_ENABLED || key == KEY_OPEN_PANEL;
    }

    /** 是不是「打开 YSM 模型面板」那一行动作。 */
    public static boolean isYsmPanelKey(int key) {
        return key == KEY_YSM_PANEL;
    }

    /** 由 {@code ClientScreen#buildGroups} 的 TAIL 注入调用。 */
    public static void addGroup(Object screen) {
        try {
            if (!resolve()) {
                return;
            }
            installGroupName();
            List<Object> groups = castList(groupsField.get(screen));
            if (groups == null) {
                return;
            }
            for (Object existing : groups) {
                if (groupId(existing) == GROUP_ID) {
                    return;
                }
            }
            Object group = groupCtor.newInstance(GROUP_ID);
            List<Object> units = castList(groupUnitsField.get(group));
            if (units == null) {
                return;
            }
            units.add(makeUnit(KIND_ACTION, KEY_ENABLED));
            // YSM 的开关全部收进模型面板里的「YSM 设置」页，这里只留打开面板的入口
            units.add(makeUnit(KIND_ACTION, KEY_YSM_PANEL));
            groups.add(insertIndex(groups), group);
        } catch (Throwable t) {
            logOnce("failed to attach cosmetics group to client settings", t);
        }
    }

    /**
     * 一张卡 = 一个 {@code Unit}，{@code rows} 只放「跟随在开关下面的子行」。
     * 客户端的 {@code renderUnit} 遇到 {@code head.kind == K_TOGGLE} 时先画 head 本身，
     * 再把 {@code rows} 画成卡内的小号副行——若把 head 也塞进 rows，开关会画两遍、点两次。
     */
    private static Object makeUnit(int kind, int key) throws Exception {
        Object head = rowCtor.newInstance(kind, key);
        return unitCtor.newInstance(head);
    }

    /**
     * 客户端把分类按英文名 A→Z 排好了，插到 COSMETICS 该在的位置，
     * 免得列表里凭空多出一张乱序的卡片。
     */
    private static int insertIndex(List<Object> groups) {
        for (int i = 0; i < groups.size(); i++) {
            try {
                Object name = groupNameEn.invoke(groups.get(i));
                if (name instanceof String && ((String) name).compareToIgnoreCase("MODELS") > 0) {
                    return i;
                }
            } catch (Throwable ignored) {
                // 读不到名字就当它排在后面
            }
        }
        return groups.size();
    }

    private static int groupId(Object group) {
        try {
            return ((Integer) groupIdField.get(group)).intValue();
        } catch (Throwable t) {
            return -1;
        }
    }

    /**
     * 分类名存在 {@code SettingsSpec.GROUP_NAME_ZH / EN} 两个定长数组里（下标 = gid - 200）。
     * 字段是 static final 不能替换，但数组元素可写，所以直接写 217 那一格。
     */
    private static void installGroupName() {
        try {
            Class<?> spec = Class.forName("net.client.settings.SettingsSpec");
            String[] zh = (String[]) spec.getField("GROUP_NAME_ZH").get(null);
            String[] en = (String[]) spec.getField("GROUP_NAME_EN").get(null);
            int index = GROUP_ID - 200;
            if (zh != null && index >= 0 && index < zh.length) {
                zh[index] = "模型";
            }
            if (en != null && index >= 0 && index < en.length) {
                en[index] = "MODELS";
            }
        } catch (Throwable t) {
            logOnce("failed to install cosmetics category name", t);
        }
    }

    private static boolean resolve() {
        if (resolved) {
            return true;
        }
        try {
            Class<?> screen = Class.forName("net.client.ClientScreen");
            Class<?> group = Class.forName("net.client.ClientScreen$Group");
            Class<?> unit = Class.forName("net.client.ClientScreen$Unit");
            Class<?> row = Class.forName("net.client.ClientScreen$Row");

            groupsField = accessible(screen.getDeclaredField("groups"));
            groupUnitsField = accessible(group.getDeclaredField("units"));
            groupIdField = accessible(group.getDeclaredField("id"));
            unitRowsField = accessible(unit.getDeclaredField("rows"));

            groupNameEn = accessible(group.getDeclaredMethod("nameEn"));
            try {
                groupNameZh = accessible(group.getDeclaredMethod("nameZh"));
            } catch (Throwable ignored) {
                // 老版本可能只有 nameEn，读不到就算了
            }

            groupCtor = accessible(group.getDeclaredConstructor(int.class));
            unitCtor = accessible(unit.getDeclaredConstructor(row));
            rowCtor = accessible(row.getDeclaredConstructor(int.class, int.class));

            resolved = true;
            return true;
        } catch (Throwable t) {
            logOnce("client settings layout not resolvable", t);
            return false;
        }
    }

    private static void logOnce(String message, Throwable t) {
        if (!failedLogged) {
            failedLogged = true;
            CosmeticsAddon.LOGGER.error("[CheatBreakerCosmetics] " + message, t);
        }
    }

    private static Field accessible(Field field) {
        field.setAccessible(true);
        return field;
    }

    private static Method accessible(Method method) {
        method.setAccessible(true);
        return method;
    }

    private static Constructor<?> accessible(Constructor<?> ctor) {
        ctor.setAccessible(true);
        return ctor;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> castList(Object value) {
        return value instanceof List ? (List<Object>) value : null;
    }

    // ---- YSM 总开关：客户端不硬依赖 YSM，走反射调一只稳定的入口 ----

    private static final String YSM_RUNTIME = "com.elfmcys.yesstevemodel.YsmRuntime";

    private static Method ysmIsEnabled;
    private static Method ysmSetEnabled;
    private static boolean ysmLookupDone;

    private static void resolveYsm() {
        if (ysmLookupDone) {
            return;
        }
        ysmLookupDone = true;
        try {
            Class<?> runtime = Class.forName(YSM_RUNTIME);
            ysmIsEnabled = runtime.getMethod("isEnabled");
            ysmSetEnabled = runtime.getMethod("setEnabled", boolean.class);
        } catch (Throwable t) {
            ysmIsEnabled = null;
            ysmSetEnabled = null;
        }
    }

    /** YSM 是否启用；没装 YSM 时当作关闭。 */
    private static boolean ysmEnabled() {
        resolveYsm();
        if (ysmIsEnabled == null) {
            return false;
        }
        try {
            Object value = ysmIsEnabled.invoke(null);
            return value instanceof Boolean && ((Boolean) value).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    /** 切 YSM 总开关：关 = 释放模型/贴图缓存并停掉后台加载，开 = 重新加载。 */
    private static void setYsmEnabled(boolean enabled) {
        resolveYsm();
        if (ysmSetEnabled == null) {
            return;
        }
        try {
            ysmSetEnabled.invoke(null, Boolean.valueOf(enabled));
        } catch (Throwable t) {
            logOnce("failed to toggle YSM", t);
        }
    }
}
