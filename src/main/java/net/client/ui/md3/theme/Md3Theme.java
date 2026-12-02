package net.client.ui.md3.theme;

/** A Material 3 theme = colour scheme + type scale + shape/elevation tokens. */
public final class Md3Theme {
    public final Md3ColorScheme colors;
    public final boolean dark;
    /**
     * 1.0.3_26：Soar 渐变主色。gradient=true 时 accent1→accent2 做线性渐变，
     * 关掉时两者都等于 colors.primary（退回原来的单色方案）。
     */
    public final int accent1;
    public final int accent2;
    public final boolean gradient;

    public Md3Theme(Md3ColorScheme colors, boolean dark) {
        this(colors, dark, colors.primary, colors.primary, false);
    }

    public Md3Theme(Md3ColorScheme colors, boolean dark, int accent1, int accent2, boolean gradient) {
        this.colors = colors;
        this.dark = dark;
        this.accent1 = accent1;
        this.accent2 = accent2;
        this.gradient = gradient;
    }

    public static Md3Theme light() {
        return new Md3Theme(Md3ColorScheme.light(), false);
    }

    public static Md3Theme dark() {
        return new Md3Theme(Md3ColorScheme.dark(), true);
    }

    public Md3Theme withScheme(Md3ColorScheme scheme) {
        return new Md3Theme(scheme, dark, accent1, accent2, gradient);
    }

    /* ---- shape tokens (dp) ---- */
    public static final int SHAPE_EXTRA_SMALL = 4;
    public static final int SHAPE_SMALL = 8;
    public static final int SHAPE_MEDIUM = 12;
    public static final int SHAPE_LARGE = 16;
    public static final int SHAPE_EXTRA_LARGE = 28;
    public static final int SHAPE_FULL = 999;

    /* ---- motion tokens (ms) ---- */
    public static final int DURATION_SHORT1 = 100;
    public static final int DURATION_SHORT2 = 150;
    public static final int DURATION_MEDIUM1 = 250;
    public static final int DURATION_MEDIUM2 = 350;
    public static final int DURATION_LONG1 = 450;
    public static final int DURATION_LONG2 = 650;

    /** Resolve a shape token against a component height (for pills). */
    public static float radius(float token, float height) {
        return token >= SHAPE_FULL ? height / 2f : token;
    }
}
