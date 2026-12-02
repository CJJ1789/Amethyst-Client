package net.client.replay.gui;

import net.client.ClientConfig;
import net.client.ui.ClientUi;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Button;
import net.client.ui.md3.widget.Md3IconButton;
import net.client.ui.md3.widget.Md3Switch;
import net.client.ui.md3.widget.Md3Text;

import java.util.HashMap;
import java.util.Map;

/**
 * 回放三套界面共用的 M3 绘制件。
 *
 * <p>1.0.3_x：这里不再自己手写胶囊按钮和不带动画的开关，而是把调用转发到
 * {@link Md3Button} / {@link Md3IconButton} / {@link Md3Switch} —— 和客户端设置页
 * 用的是同一套组件、同一套悬停/按下/水位动画，回放页看起来才和客户端本来一致。
 * 因为回放页仍是立即模式，组件实例按「样式 + 文字 + 图标」缓存复用，位置每帧重设。</p>
 */
public final class ReplayUi {
    public enum Style {
        FILLED,
        TONAL,
        OUTLINED,
        TEXT,
        ICON,
        ICON_TONAL,
        DANGER
    }

    private static final Map<String, Md3Button> BUTTONS = new HashMap<String, Md3Button>();
    private static final Map<String, Md3IconButton> ICON_BUTTONS = new HashMap<String, Md3IconButton>();
    private static final Map<String, Md3Switch> SWITCHES = new HashMap<String, Md3Switch>();
    private static final Map<String, Boolean> SWITCH_STATE = new HashMap<String, Boolean>();
    private static final Map<String, Long> PER_WIDGET_NANOS = new HashMap<String, Long>();

    /** 当前帧的鼠标状态，由各回放界面在 render 开头转进来。 */
    private static float pointerX;
    private static float pointerY;
    private static boolean pointerDown;

    private ReplayUi() {
    }

    public static void pointer(float mx, float my, boolean down) {
        pointerX = mx;
        pointerY = my;
        pointerDown = down;
    }

    private static float dtFor(String key) {
        long now = System.nanoTime();
        Long last = PER_WIDGET_NANOS.put(key, Long.valueOf(now));
        if (last == null) {
            return 0.016f;
        }
        float dt = (now - last.longValue()) / 1.0e9f;
        return Math.max(0.001f, Math.min(0.05f, dt));
    }

    public static boolean hit(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    /** 面板不透明度 0~1（和设置页共用 ClientConfig.panelOpacity）。 */
    private static float panelOpacity() {
        return Math.max(0f, Math.min(1f, ClientConfig.panelOpacity / 100f));
    }

    private static int panelSurface(int color) {
        int opacity = ClientConfig.panelOpacity;
        if (opacity >= 100) {
            return color;
        }
        if (opacity <= 0) {
            return Md3Colors.alpha(color, 1);
        }
        return Md3Colors.alpha(color, Math.round(opacity * 255f / 100f));
    }

    private static int canvasSurface(int color) {
        int opacity = Math.max(ClientConfig.panelOpacity, 78);
        if (opacity >= 100) {
            return color;
        }
        return Md3Colors.alpha(color, Math.round(opacity * 255f / 100f));
    }

    /** 卡片/控件托底：比面板亮一档（叠 10% 白），透明模式下至少 78% 实。 */
    static int raisedSurface(Md3Theme t, float lift) {
        return canvasSurface(Md3Colors.composite(Md3Colors.alpha(0xFFFFFF, lift),
                t.colors.surfaceContainer));
    }

    /** 开关/输入框托底，跟设置页的控件同色。 */
    static int controlSurface(Md3Theme t) {
        return panelSurface(t.colors.surfaceContainerHighest);
    }

    /** 回放页对话框式的面板：24 圆角 + 两级投影 + 比 surface 压暗一档的 surfaceContainer。 */
    public static void panel(Md3Canvas c, Md3Theme t, float x, float y, float w, float h) {
        c.shadow(x, y, w, h, 24f, 2);
        float clear = 1f - panelOpacity();
        int base = Md3Colors.composite(Md3Colors.alpha(0x000000, 0.12f + 0.10f * clear),
                t.colors.surfaceContainer);
        c.roundRect(x, y, w, h, 24f, panelSurface(base));
    }

    public static void card(Md3Canvas c, Md3Theme t, float x, float y, float w, float h) {
        c.roundRect(x, y, w, h, 18f, raisedSurface(t, 0.10f));
    }

    public static void button(Md3Canvas c, Md3Theme t, float x, float y, float w, float h,
                              String label, String icon, Style style, boolean enabled,
                              boolean hovered, boolean pressed) {
        boolean iconOnly = style == Style.ICON || style == Style.ICON_TONAL;
        String key = (iconOnly ? "i:" : "b:") + style + "|" + label + "|" + icon;
        float dt = dtFor(key);

        if (iconOnly) {
            Md3IconButton b = ICON_BUTTONS.get(key);
            if (b == null) {
                b = new Md3IconButton();
                b.externalPointer = true;
                ICON_BUTTONS.put(key, b);
            }
            b.variant = style == Style.ICON_TONAL
                    ? Md3IconButton.Variant.TONAL : Md3IconButton.Variant.STANDARD;
            b.icon = icon == null ? "" : icon;
            b.enabled = enabled;
            b.surface = raisedSurface(t, 0.10f);
            b.setBounds(x, y, w, h);
            b.setHoverPress(hovered, pressed, dt);
            b.render(c, t, 0, 0, false, dt);
            return;
        }

        Md3Button b = BUTTONS.get(key);
        if (b == null) {
            b = new Md3Button();
            b.externalPointer = true;
            b.labelType = Md3Type.LABEL_MEDIUM;
            BUTTONS.put(key, b);
        }
        b.variant = style == Style.TONAL ? Md3Button.Variant.TONAL
                : style == Style.OUTLINED ? Md3Button.Variant.OUTLINED
                : style == Style.TEXT ? Md3Button.Variant.TEXT
                : style == Style.DANGER ? Md3Button.Variant.FILLED
                : Md3Button.Variant.FILLED;
        b.danger = style == Style.DANGER;
        b.label = label == null ? "" : label;
        b.icon = icon;
        b.enabled = enabled;
        b.glassStyle = false;
        b.circle = false;
        // 描边/文字按钮垫一层「卡片色」，否则 OUTLINED 会直接落在面板上，看不出控件边界。
        b.surface = (style == Style.OUTLINED || style == Style.TEXT) ? raisedSurface(t, 0.06f) : 0;
        b.setBounds(x, y, w, h);
        b.setHoverPress(hovered, pressed, dt);
        b.render(c, t, 0, 0, false, dt);
    }

    /** 开关：文字在左，右侧画一个真正的 M3 switch（带水位和悬停动画）。 */
    public static void switchRow(Md3Canvas c, Md3Theme t, float x, float y, float w, float h,
                                 String label, boolean on, boolean enabled) {
        int color = enabled ? t.colors.onSurface : Md3Colors.alpha(t.colors.onSurface, 0.38f);
        Md3Text.leftMiddle(c, label, x, y + h / 2f, Md3Type.TITLE_SMALL, color);
        boolean hovered = hit(pointerX, pointerY, x, y, w, h);
        switchAt(c, t, "sw:" + label + ":" + (int) x + ":" + (int) y, x + w, y, h,
                on, enabled, hovered);
    }

    /** 只在右侧画开关，用于自己排文字的紧凑布局。 */
    public static void switchOnly(Md3Canvas c, Md3Theme t, float x, float y, float w, float h,
                                  boolean on, boolean enabled) {
        boolean hovered = hit(pointerX, pointerY, x, y, w, h);
        switchAt(c, t, "swo:" + (int) x + ":" + (int) y + ":" + (int) w,
                x + w, y, h, on, enabled, hovered);
    }

    private static void switchAt(Md3Canvas c, Md3Theme t, String key, float rightX, float y,
                                 float rowH, boolean on, boolean enabled, boolean hovered) {
        Md3Switch sw = SWITCHES.get(key);
        boolean fresh = sw == null;
        if (fresh) {
            sw = new Md3Switch();
            sw.externalPointer = true;
            SWITCHES.put(key, sw);
        }
        Boolean last = SWITCH_STATE.get(key);
        if (fresh || last == null) {
            sw.setChecked(on);
            SWITCH_STATE.put(key, Boolean.valueOf(on));
        } else if (last.booleanValue() != on) {
            // 值被别处改掉时不要瞬移：交给 knob 动画自己滑过去。
            sw.setCheckedAnimated(on);
            SWITCH_STATE.put(key, Boolean.valueOf(on));
        }
        float dt = dtFor(key);
        sw.enabled = enabled;
        sw.surface = controlSurface(t);
        float trackW = 52f;
        float trackH = 32f;
        sw.setBounds(rightX - trackW, y + (rowH - trackH) / 2f, trackW, trackH);
        sw.setHoverPress(hovered, hovered && pointerDown, dt);
        sw.render(c, t, 0, 0, false, dt);
    }

    public static void scrollbar(Md3Canvas c, Md3Theme t, float x, float y, float h, float value,
                                 float content, float viewport, boolean dragging) {
        if (content <= viewport + 0.5f) return;
        float thumbH = Math.max(20f, h * viewport / content);
        float max = content - viewport;
        float off = max <= 0f ? 0f : (value / max) * (h - thumbH);
        c.roundRect(x, y, 4f, h, 2f, Md3Colors.alpha(t.colors.onSurface, 0.06f));
        c.roundRect(x, y + off, 4f, thumbH, 2f,
                dragging ? t.colors.primary : Md3Colors.alpha(t.colors.onSurfaceVariant, 0.55f));
    }

    /** 用于长文本的结尾省略（Md3Canvas.textWidth 按 MD3 图集计算）。 */
    public static String fit(Md3Canvas c, String text, Md3Type type, float maxWidth) {
        return ClientUi.fit(c, text, type, maxWidth);
    }

    public static void section(Md3Canvas c, Md3Theme t, String title, float x, float cy) {
        Md3Text.leftMiddle(c, title, x, cy, Md3Type.TITLE_SMALL, t.colors.onSurfaceVariant);
    }

    public static void value(Md3Canvas c, Md3Theme t, String label, String value,
                             float x, float cy, float w) {
        Md3Text.leftMiddle(c, label, x, cy, Md3Type.BODY_SMALL, t.colors.onSurfaceVariant);
        Md3Text.rightMiddle(c, value, x + w, cy, Md3Type.BODY_SMALL, t.colors.onSurface);
    }
}
