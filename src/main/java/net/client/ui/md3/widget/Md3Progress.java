package net.client.ui.md3.widget;

import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.render.Md3Shapes;

/** M3 linear + circular progress indicators. */
public final class Md3Progress {
    private Md3Progress() {
    }

    public static void linear(Md3Canvas c, float x, float y, float w,
                              int color, int trackColor, float value,
                              boolean indeterminate, float time) {
        linear(c, x, y, w, color, color, trackColor, value, indeterminate, time, false);
    }

    /** 1.0.3_26：渐变版本 —— gradient=true 时进度条用 color1→color2。 */
    public static void linear(Md3Canvas c, float x, float y, float w,
                              int color1, int color2, int trackColor, float value,
                              boolean indeterminate, float time, boolean gradient) {
        float h = 4f;
        c.roundRect(x, y, w, h, 2f, trackColor);
        if (indeterminate) {
            float phase = (time * 0.8f) % 1.6f;
            float p = Math.min(1f, Math.max(0f, phase / 1.2f));
            float eased = net.client.ui.md3.anim.Md3Anim.emphasized(p);
            float barW = w * (0.30f + 0.18f * (float) Math.sin(p * Math.PI));
            float bx = x + (w - barW) * eased;
            if (gradient) {
                c.gradientRoundRect(bx, y, barW, h, 2f, color1, color2);
            } else {
                c.roundRect(bx, y, barW, h, 2f, color1);
            }
        } else {
            float fillW = w * Math.max(0f, Math.min(1f, value));
            if (gradient) {
                c.gradientRoundRect(x, y, fillW, h, 2f, color1, color2);
            } else {
                c.roundRect(x, y, fillW, h, 2f, color1);
            }
        }
    }

    public static void circular(Md3Canvas c, float cx, float cy, float diameter,
                                float thickness, int color, int trackColor,
                                float value, boolean indeterminate, float time) {
        float r = diameter / 2f;
        c.strokeRoundRect(cx - r, cy - r, diameter, diameter, r, thickness, trackColor);
        if (!indeterminate && value <= 0.001f) return;
        int rpx = Math.max(2, Math.round(r * c.scale));
        int tpx = Math.max(1, Math.round(thickness * c.scale));
        float angle;
        int sweep;
        if (indeterminate) {
            sweep = 260;
            angle = (time * 300f) % 360f;
        } else {
            sweep = Math.min(359, Math.round(value * 360f));
            if (value >= 0.999f) {
                c.strokeRoundRect(cx - r, cy - r, diameter, diameter, r, thickness, color);
                return;
            }
            angle = -90f;
        }
        int tex = Md3Shapes.arc(rpx, tpx, sweep);
        float drawSize = (rpx * 2 + 2) / (float) c.scale;
        float left = cx - drawSize / 2f;
        float top = cy - drawSize / 2f;
        c.pushMatrix();
        c.translate(cx, cy);
        c.rotate(angle);
        c.translate(-cx, -cy);
        c.image(tex, left, top, drawSize, drawSize, 0f, 0f, 1f, 1f, color);
        c.popMatrix();
    }

    /**
     * M3 Expressive 形变加载指示器（Google 那个会“变形”的转圈）：
     * 一个方块在圆/胶囊/方形之间来回形变并整体旋转、缓慢涨缩。
     * cx/cy 为中心，size 为外接正方形边长（约等于视觉直径）。
     */
    public static void morph(Md3Canvas c, float cx, float cy, float size,
                             int color, float time) {
        float half = size / 2f;
        float phase = (time * 0.62f) % 2.0f;
        // 0..1 .. 1..0 的形变进度（正弦缓动），四个形态循环
        float t = phase < 1f ? phase : 2f - phase;
        float ease = t < 0.5f ? 2f * t * t : 1f - (float) Math.pow(-2f * t + 2f, 2f) / 2f;
        float[] radii = {half, half * 0.62f, half * 0.22f, half * 0.62f};
        int idx = (int) Math.floor(phase);
        float r0 = radii[idx % 4];
        float r1 = radii[(idx + 1) % 4];
        float radius = r0 + (r1 - r0) * ease;
        // 形变时略收缩，回到圆时最大
        float scale = 0.78f + 0.22f * (radius / half);
        float side = size * scale;
        float angle = time * 190f;
        if (side < 2f) return;
        c.pushMatrix();
        c.translate(cx, cy);
        c.rotate(angle);
        c.translate(-cx, -cy);
        float x = cx - side / 2f;
        float y = cy - side / 2f;
        c.roundRect(x, y, side, side, Math.min(radius, side / 2f), color);
        c.popMatrix();
    }

    public static void linearGradientText(Md3Canvas c, String value, float x, float right,
                                          float cy, int color) {
        net.client.ui.md3.theme.Md3Type type = net.client.ui.md3.theme.Md3Type.LABEL_MEDIUM;
        Md3Text.rightMiddle(c, value, right, cy, type, color);
    }
}
