package net.client.ui.md3.render;

import net.client.ClientConfig;
import net.client.ui.UiScale;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Type;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Immediate-mode Material 3 drawing surface.
 *
 * Coordinates are Minecraft GUI pixels (the same space {@code Screen} uses),
 * while all masks are rasterised at physical resolution so corners and text
 * stay sharp on every GUI scale.
 */
public final class Md3Canvas {
    /** 1.0.2_4：接管原版页面时需要在 Screen 之外自建一个画布来铺毛玻璃。 */
    public Md3Canvas() {
    }

    private final Deque<int[]> clips = new ArrayDeque<int[]>();

    public int width;
    public int height;
    public int scale = 1;
    public float pixelScale = 1f;
    /** 1.0.3：整页 MD3 界面的窗口缩放；HUD / 世界文字始终为 1。 */
    public float uiScale = 1f;
    /** GUI 文字可以吸附物理像素；世界空间文字（名牌、告示牌）不能吸附。 */
    public boolean pixelSnap = true;
    private int framebufferHeight;

    private boolean textureOn = true;
    private int boundTexture = -1;
    private int currentColor = 0xFFFFFFFF;
    private boolean active;
    private boolean prevDepth;
    private boolean prevCull;
    private boolean prevAlpha;
    private boolean prevLighting;
    private boolean prevBlend;
    private boolean prevTexture;
    private boolean prevScissor;
    private int prevTextureId;
    /** 1.0.3：UI 渐变靠顶点色插值，进入画布前必须把 ShadeModel 归位。 */
    private int prevShade;

    /* 1.0.4 perf：相邻且状态相同的四边形合并进一个 Tessellator 缓冲，只在纹理
     * 状态切换、矩阵/裁剪变化、或调用方改用固定管线时才真正提交一次。
     * HUD 面板（聊天栏 / 计分板 / 热键栏）的投影和底板因此从「每个矩形一次
     * glBegin/glEnd」变成「每种状态一两次 draw」，在 GLES 转译层（Krypton / gl4es）
     * 上省下大量驱动调用。合并只发生在相邻且状态完全一致的四边形上，顺序、
     * 坐标、UV、逐顶点颜色都不变，所以画面与改动前一致。 */
    /* 用画布自带的 Tessellator，而不是全局单例：全局 BufferBuilder 同时被
     * 原版文字 / 物品 / DrawableHelper 使用，如果我们在画布会话里留着一批
     * 未提交的顶点、而中途有人调用 begin()，1.8.9 会直接抛
     * 「Already building!」。独立实例既避免这个冲突，也让提交时机完全可控。 */
    private static final Tessellator BATCH_TESS = new Tessellator(1048576);
    /** 0 = 无待刷批次，1 = 无纹理纯色，2 = 有纹理。 */
    private int batchMode;
    private int batchTexture = -1;

    /** 提交尚未落盘的四边形；顺带把颜色缓存置脏（Tessellator 会改 GL 当前色）。 */
    private void flushBatch() {
        if (batchMode == 0) {
            return;
        }
        int mode = batchMode;
        int texture = batchTexture;
        batchMode = 0;
        batchTexture = -1;

        if (mode == 1) {
            // 纯色批次不能带任何纹理采样：这里用原始 GL 调用强制关纹理，
            // 再用 GlStateManager 同步一次缓存（外部代码有过裸 glEnable，
            // 两者可能不一致）。
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GlStateManager.disableTexture();
        } else {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GlStateManager.enableTexture();
            // 先绑 0 让 GlStateManager 的绑定缓存作废，再绑回批次用的纹理，
            // 这样即使中途有外部 bindTexture 也不会画到错的贴图。
            GlStateManager.bindTexture(0);
            GlStateManager.bindTexture(texture);
        }

        BATCH_TESS.draw();
        currentColor = 0x7FFFFFFF;

        // 提交后把实际状态对齐回画布记录的状态，后续固定管线图元
        // （字体 / 渐变 / 圆角扇）以及后续批次都依赖这份状态。
        if (textureOn) {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GlStateManager.enableTexture();
            if (boundTexture > 0) {
                GlStateManager.bindTexture(0);
                GlStateManager.bindTexture(boundTexture);
            }
        } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GlStateManager.disableTexture();
        }
        GlStateManager.shadeModel(GL11.GL_SMOOTH);
    }

    /** 调用方要切固定管线 / 改纹理环境前先落盘。 */
    public void flush() {
        flushBatch();
    }

    public void begin(int width, int height) {
        beginState(width, height, true, true);
    }

    /**
     * 1.0.3：HUD / 热键栏专用，不跟随客户端 UI 窗口倍率。
     * 即使菜单正开着（ScreenRenderFlag 处于激活状态），热键栏也保持原尺寸。
     */
    public void beginNoScale(int width, int height) {
        beginState(width, height, true, false);
    }

    /**
     * Begin drawing in the caller's current projection/model-view matrix.  Used
     * by text that lives in the 3D world (name tags, signs) where replacing the
     * projection would move glyphs away from the entity.
     */
    public void beginPreserve(int width, int height) {
        beginState(width, height, false, false);
    }

    private void beginState(int width, int height, boolean guiMatrix, boolean applyUiScale) {
        // 上一轮如果没走到 end()（异常 / 提前 return），残留的批次先落盘。
        flushBatch();
        this.width = width;
        this.height = height;
        this.pixelScale = width > 0 ? Display.getWidth() / (float) width : 1f;
        this.uiScale = guiMatrix && applyUiScale ? UiScale.factor() : 1f;
        this.scale = Math.max(1, Math.round(pixelScale));
        this.pixelSnap = true;
        this.framebufferHeight = Display.getHeight();
        this.active = true;
        this.clips.clear();

        // World text (signs, name tags) is drawn in the middle of the world
        // pass.  Keep depth testing there, otherwise the glyphs and every sign
        // rendered afterwards show through terrain.  GUI text still draws on
        // top.  All changed state is restored in endState().
        this.prevDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        this.prevCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        this.prevAlpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        this.prevLighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        this.prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        this.prevTexture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        this.prevScissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        this.prevTextureId = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        this.prevShade = GL11.glGetInteger(GL11.GL_SHADE_MODEL);

        if (guiMatrix) {
            GlStateManager.disableDepthTest();
        } else if (this.isWorldProjection()) {
            // Sign/name-tag text must still be occluded by terrain.  The sign
            // renderer calls depthMask(false) but leaves depth testing on;
            // force it only for a real 3D projection so chat/HUD stays on top.
            GlStateManager.enableDepthTest();
        }
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA,
                GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableAlphaTest();
        GlStateManager.disableLighting();
        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableTexture();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        // Zink / Mesa 上世界渲染会把 GL_SHADE_MODEL 留在 GL_FLAT，Krypton（GLES）
        // 的固定管线不认这个状态所以看不出来。渐变是逐顶点给色的四边形，FLAT
        // 下两个三角形各取一个顶点色，于是主题色就变成「一块紫一块绿」的方块。
        // 这里进入画布强制 SMOOTH，退出时还原调用方原本的状态。
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        textureOn = true;
        boundTexture = -1;
        currentColor = 0xFFFFFFFF;

        if (guiMatrix) {
            GlStateManager.matrixMode(GL11.GL_PROJECTION);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0D, width, height, 0.0D, 1000.0D, 3000.0D);
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0f, 0f, -2000f);
            // 1.0.3：整页 MD3 界面绕屏幕中心整体缩放；Scissor 同步变换。
            if (uiScale != 1f) {
                GlStateManager.translate(width / 2f, height / 2f, 0f);
                GlStateManager.scale(uiScale, uiScale, 1f);
                GlStateManager.translate(-width / 2f, -height / 2f, 0f);
            }
        }
    }

    public void end() {
        endState(true);
    }

    public void endPreserve() {
        endState(false);
    }

    private boolean isWorldProjection() {
        FloatBuffer projection = BufferUtils.createFloatBuffer(16);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
        return Math.abs(projection.get(0)) > 0.02f;
    }

    private void endState(boolean guiMatrix) {
        if (!active) return;
        flushBatch();
        active = false;
        while (!clips.isEmpty()) popClip();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager.bindTexture(0);
        GlStateManager.enableTexture();
        GlStateManager.color(1f, 1f, 1f, 1f);
        textureOn = true;
        boundTexture = -1;
        if (guiMatrix) {
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_PROJECTION);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        }

        // GUI passes deliberately run without depth testing; leave it off for
        // the next GUI primitive.  World text restores exactly what its caller
        // had, which is what keeps signs depth-tested against terrain.
        if (guiMatrix) GlStateManager.disableDepthTest();
        else if (this.isWorldProjection()) GlStateManager.enableDepthTest();
        else if (this.prevDepth) GlStateManager.enableDepthTest();
        else GlStateManager.disableDepthTest();
        if (this.prevCull) GlStateManager.enableCull();
        else GlStateManager.disableCull();
        if (this.prevAlpha) GlStateManager.enableAlphaTest();
        else GlStateManager.disableAlphaTest();
        if (this.prevLighting) GlStateManager.enableLighting();
        else GlStateManager.disableLighting();
        if (this.prevBlend) GlStateManager.enableBlend();
        else GlStateManager.disableBlend();
        if (this.prevTexture) GlStateManager.enableTexture();
        else GlStateManager.disableTexture();
        if (this.prevTextureId > 0) GlStateManager.bindTexture(this.prevTextureId);
        if (this.prevScissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
        else GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager.shadeModel(this.prevShade);
        textureOn = this.prevTexture;
        boundTexture = this.prevTextureId;
    }

    /* ------------------------------------------------------------------ */
    /* state                                                              */
    /* ------------------------------------------------------------------ */

    /**
     * Forget the cached texture / colour state.  Call this after drawing
     * through a foreign renderer (vanilla {@code DrawableHelper}, an item or a
     * resource-pack icon) so subsequent MD3 primitives rebind correctly.
     */
    public void invalidateState() {
        flushBatch();
        boundTexture = -1;
        currentColor = 0xFFFFFFFF;
        textureOn = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private void color(int argb) {
        if (argb == currentColor) return;
        currentColor = argb;
        GlStateManager.color(Md3Colors.r(argb) / 255f, Md3Colors.g(argb) / 255f,
                Md3Colors.b(argb) / 255f, Md3Colors.a(argb) / 255f);
    }

    private void texture(int id) {
        if (id <= 0) {
            if (textureOn) {
                // 有待刷的纹理批次、或纯色批次不能跨纹理状态：先提交。
                flushBatch();
                GlStateManager.disableTexture();
                textureOn = false;
                boundTexture = -1;
            }
            return;
        }
        if (!textureOn) {
            flushBatch();
            GlStateManager.enableTexture();
            textureOn = true;
            boundTexture = -1;
        }
        if (id != boundTexture) {
            flushBatch();
            GlStateManager.bindTexture(id);
            boundTexture = id;
        }
    }

    /** 固定管线四边形：给文字 / 渐变这类需要 glTexEnv 的路径用，先落盘再画。 */
    private void quad(float x0, float y0, float x1, float y1,
                      float u0, float v0, float u1, float v1) {
        flushBatch();
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(u0, v0);
        GL11.glVertex2f(x0, y0);
        GL11.glTexCoord2f(u1, v0);
        GL11.glVertex2f(x1, y0);
        GL11.glTexCoord2f(u1, v1);
        GL11.glVertex2f(x1, y1);
        GL11.glTexCoord2f(u0, v1);
        GL11.glVertex2f(x0, y1);
        GL11.glEnd();
    }

    /* ------------------------------------------------------------------ */
    /* primitives                                                         */
    /* ------------------------------------------------------------------ */

    public void fill(float x, float y, float w, float h, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        texture(0);
        color(argb);
        if (batchMode != 1) {
            BufferBuilder builder = BATCH_TESS.getBuffer();
            builder.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);
            batchMode = 1;
            batchTexture = -1;
        }
        BufferBuilder builder = BATCH_TESS.getBuffer();
        float a = Md3Colors.a(argb) / 255f;
        float r = Md3Colors.r(argb) / 255f;
        float g = Md3Colors.g(argb) / 255f;
        float b = Md3Colors.b(argb) / 255f;
        builder.vertex(x, y, 0.0).color(r, g, b, a).next();
        builder.vertex(x + w, y, 0.0).color(r, g, b, a).next();
        builder.vertex(x + w, y + h, 0.0).color(r, g, b, a).next();
        builder.vertex(x, y + h, 0.0).color(r, g, b, a).next();
    }

    public void image(int textureId, float x, float y, float w, float h,
                      float u0, float v0, float u1, float v1, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        texture(textureId);
        color(argb);
        if (batchMode != 2 || batchTexture != textureId) {
            BufferBuilder builder = BATCH_TESS.getBuffer();
            builder.begin(GL11.GL_QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            batchMode = 2;
            batchTexture = textureId;
        }
        BufferBuilder builder = BATCH_TESS.getBuffer();
        float a = Md3Colors.a(argb) / 255f;
        float r = Md3Colors.r(argb) / 255f;
        float g = Md3Colors.g(argb) / 255f;
        float b = Md3Colors.b(argb) / 255f;
        builder.vertex(x, y, 0.0).texture(u0, v0).color(r, g, b, a).next();
        builder.vertex(x + w, y, 0.0).texture(u1, v0).color(r, g, b, a).next();
        builder.vertex(x + w, y + h, 0.0).texture(u1, v1).color(r, g, b, a).next();
        builder.vertex(x, y + h, 0.0).texture(u0, v1).color(r, g, b, a).next();
    }

    /**
     * 走固定管线的纹理四边形：字体图集在 {@code Md3Font} 里用 GL_COMBINE
     * （RGB 取 PRIMARY_COLOR，alpha 取纹理 × 颜色）渲染，这条路径依赖当前 glColor，
     * 不能塞进顶点色批次，因此单独保留。先 flush 再画，顺序仍然正确。
     */
    public void imageImmediate(int textureId, float x, float y, float w, float h,
                               float u0, float v0, float u1, float v1, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        texture(textureId);
        color(argb);
        quad(x, y, x + w, y + h, u0, v0, u1, v1);
    }

    public void roundRect(float x, float y, float w, float h, float radius, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        float r = Math.min(radius, Math.min(w, h) / 2f);
        if (r < 0.75f) {
            fill(x, y, w, h, argb);
            return;
        }
        int rpx = Math.max(1, Math.round(r * scale));
        int tex = Md3Shapes.fillCorner(rpx);
        fill(x + r, y, w - 2f * r, h, argb);
        fill(x, y + r, r, h - 2f * r, argb);
        fill(x + w - r, y + r, r, h - 2f * r, argb);
        image(tex, x, y, r, r, 0f, 0f, 1f, 1f, argb);
        image(tex, x + w - r, y, r, r, 1f, 0f, 0f, 1f, argb);
        image(tex, x, y + h - r, r, r, 0f, 1f, 1f, 0f, argb);
        image(tex, x + w - r, y + h - r, r, r, 1f, 1f, 0f, 0f, argb);
    }

    /**
     * 用纹理填充一个圆角矩形（圆角处按圆弧裁掉，不会露出直角）。
     *
     * 中间和左右是条带，四个角各用一块「四分之一圆盘」的三角扇补上（扇心就是圆角圆心），
     * 采样区域严格等于圆角形状本身，相邻控件不会互相「框」出方块边。
     */
    public void imageRound(int textureId, float x, float y, float w, float h, float radius,
                           float u0, float v0, float u1, float v1, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        float r = Math.min(radius, Math.min(w, h) / 2f);
        if (r < 0.75f) {
            image(textureId, x, y, w, h, u0, v0, u1, v1, argb);
            return;
        }
        float sx = (u1 - u0) / w;
        float sy = (v1 - v0) / h;
        image(textureId, x + r, y, w - 2f * r, h,
                u0 + sx * r, v0, u1 - sx * r, v1, argb);
        image(textureId, x, y + r, r, h - 2f * r,
                u0, v0 + sy * r, u0 + sx * r, v1 - sy * r, argb);
        image(textureId, x + w - r, y + r, r, h - 2f * r,
                u1 - sx * r, v0 + sy * r, u1, v1 - sy * r, argb);

        texture(textureId);
        color(argb);
        cornerDisc(x, y, w, h, u0, v0, u1, v1, x + r, y + r, r, 180f, 270f);
        cornerDisc(x, y, w, h, u0, v0, u1, v1, x + w - r, y + r, r, 270f, 360f);
        cornerDisc(x, y, w, h, u0, v0, u1, v1, x + w - r, y + h - r, r, 0f, 90f);
        cornerDisc(x, y, w, h, u0, v0, u1, v1, x + r, y + h - r, r, 90f, 180f);
    }

    /** 四分之一圆盘（圆角头）：扇心是圆角圆心，弧由 from→to。 */
    private void cornerDisc(float x, float y, float w, float h,
                            float u0, float v0, float u1, float v1,
                            float cx, float cy, float rad,
                            float from, float to) {
        int seg = 8;
        flushBatch();
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glTexCoord2f(u0 + (cx - x) / w * (u1 - u0), v0 + (cy - y) / h * (v1 - v0));
        GL11.glVertex2f(cx, cy);
        for (int i = 0; i <= seg; i++) {
            double a = Math.toRadians(from + (to - from) * (i / (float) seg));
            float vx = cx + (float) Math.cos(a) * rad;
            float vy = cy + (float) Math.sin(a) * rad;
            GL11.glTexCoord2f(u0 + (vx - x) / w * (u1 - u0), v0 + (vy - y) / h * (v1 - v0));
            GL11.glVertex2f(vx, vy);
        }
        GL11.glEnd();
    }

    /** Rounded on the top corners only (filled text fields). */
    public void roundRectTop(float x, float y, float w, float h, float radius, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        float r = Math.min(radius, Math.min(w / 2f, h));
        if (r < 0.75f) {
            fill(x, y, w, h, argb);
            return;
        }
        int rpx = Math.max(1, Math.round(r * scale));
        int tex = Md3Shapes.fillCorner(rpx);
        fill(x, y + r, w, h - r, argb);
        fill(x + r, y, w - 2f * r, r, argb);
        image(tex, x, y, r, r, 0f, 0f, 1f, 1f, argb);
        image(tex, x + w - r, y, r, r, 1f, 0f, 0f, 1f, argb);
    }

    public void strokeRoundRect(float x, float y, float w, float h, float radius,
                                float stroke, int argb) {
        if (w <= 0f || h <= 0f || Md3Colors.a(argb) == 0) return;
        float r = Math.min(radius, Math.min(w, h) / 2f);
        float s = Math.max(stroke, 1f / scale);
        int spx = Math.max(1, Math.round(s * scale));
        if (r < 0.75f) {
            fill(x, y, w, s, argb);
            fill(x, y + h - s, w, s, argb);
            fill(x, y + s, s, h - 2f * s, argb);
            fill(x + w - s, y + s, s, h - 2f * s, argb);
            return;
        }
        int rpx = Math.max(1, Math.round(r * scale));
        int tex = Md3Shapes.strokeCorner(rpx, spx);
        fill(x + r, y, w - 2f * r, s, argb);
        fill(x + r, y + h - s, w - 2f * r, s, argb);
        fill(x, y + r, s, h - 2f * r, argb);
        fill(x + w - s, y + r, s, h - 2f * r, argb);
        image(tex, x, y, r, r, 0f, 0f, 1f, 1f, argb);
        image(tex, x + w - r, y, r, r, 1f, 0f, 0f, 1f, argb);
        image(tex, x, y + h - r, r, r, 0f, 1f, 1f, 0f, argb);
        image(tex, x + w - r, y + h - r, r, r, 1f, 1f, 0f, 0f, argb);
    }

    /** Soft M3-style elevation shadow, built from a few expanding layers. */
    public void shadow(float x, float y, float w, float h, float radius, int level) {
        if (level <= 0 || w <= 0f || h <= 0f) return;
        float blur = 2.0f + level * 1.5f;
        int layers = 4 + level;
        float total = 0.10f + level * 0.022f;
        float per = total / layers;
        int alpha = Math.max(1, (int) (per * 255f));
        int color = Md3Colors.argb(alpha, 0, 0, 0);
        float offsetY = level * 0.7f;
        for (int i = layers; i >= 1; i--) {
            float grow = blur * i / layers;
            roundRect(x - grow, y - grow + offsetY, w + 2f * grow, h + 2f * grow,
                    radius + grow, color);
        }
    }

    public void glow(float x, float y, float w, float h, int argb) {
        image(Md3Shapes.glow(), x, y, w, h, 0f, 0f, 1f, 1f, argb);
    }

    public void verticalGradient(float x, float y, float w, float h, int top, int bottom) {
        int bands = 24;
        for (int i = 0; i < bands; i++) {
            float t0 = i / (float) bands;
            float t1 = (i + 1) / (float) bands;
            int c = Md3Colors.lerp(top, bottom, (t0 + t1) * 0.5f);
            fill(x, y + h * t0, w, h * (t1 - t0) + 0.5f, c);
        }
    }

    /* ------------------------------------------------------------------ */
    /* Soar gradient primitives (1.0.3_26)                                */
    /* ------------------------------------------------------------------ */

    /**
     * Soar 的渐变不是固定轴向：它以每个面板的中心为圆心，按
     * {@code (System.currentTimeMillis() % 3600) / 570} 的角度缓慢旋转。
     * 这里照搬同一套参数，保证「渐变调色」观感和 Soar 一致。
     */
    private float gX0, gY0, gVX, gVY, gLenSq;
    private int gC1, gC2;

    private void beginGradient(float x, float y, float w, float h, int c1, int c2) {
        float tick = (System.currentTimeMillis() % 3600L) / 570f;
        float max = Math.max(w, h);
        float cos = (float) Math.cos(tick);
        float sin = (float) Math.sin(tick);
        // 完全照抄 Soar：起点 = 中心 - (max/2, (max+2)/2) 的旋转分量，
        // 终点同理取正值（Soar 的 y 轴用了 max+2，这里保持一致）。
        this.gX0 = x + w / 2f - (max / 2f) * cos;
        this.gY0 = y + h / 2f - ((max + 2f) / 2f) * sin;
        this.gVX = max * cos;
        this.gVY = (max + 2f) * sin;
        this.gLenSq = Math.max(0.0001f, gVX * gVX + gVY * gVY);
        this.gC1 = c1;
        this.gC2 = c2;
    }

    /** 线性渐变在某点的颜色：t=0 是 color1，t=1 是 color2。 */
    private int gradColor(float px, float py) {
        float t = (((px - gX0) * gVX + (py - gY0) * gVY) / gLenSq);
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        return Md3Colors.lerp(gC1, gC2, t);
    }

    private void gradVertex(float px, float py, float u, float v) {
        int argb = gradColor(px, py);
        GlStateManager.color(Md3Colors.r(argb) / 255f, Md3Colors.g(argb) / 255f,
                Md3Colors.b(argb) / 255f, Md3Colors.a(argb) / 255f);
        GL11.glTexCoord2f(u, v);
        GL11.glVertex2f(px, py);
    }

    /** 一条带渐变的四边形；纹理已由调用方绑定。 */
    private void gradQuad(float x0, float y0, float x1, float y1,
                          float u0, float v0, float u1, float v1) {
        flushBatch();
        GL11.glBegin(GL11.GL_QUADS);
        gradVertex(x0, y0, u0, v0);
        gradVertex(x1, y0, u1, v0);
        gradVertex(x1, y1, u1, v1);
        gradVertex(x0, y1, u0, v1);
        GL11.glEnd();
    }

    private void gradImage(int textureId, float x0, float y0, float x1, float y1,
                           float u0, float v0, float u1, float v1) {
        texture(textureId);
        gradQuad(x0, y0, x1, y1, u0, v0, u1, v1);
    }

    private void endGradient() {
        // 顶点色绕过了 color() 的缓存，下一次单色绘制必须强制重设。
        currentColor = 0x7FFFFFFF;
    }

    /** Soar 的 drawGradientRoundedRect：圆角形内铺一对主色的旋转线性渐变。 */
    public void gradientRoundRect(float x, float y, float w, float h, float radius, int color1, int color2) {
        if (w <= 0f || h <= 0f) return;
        if (Md3Colors.a(color1) == 0 && Md3Colors.a(color2) == 0) return;
        beginGradient(x, y, w, h, color1, color2);
        float r = Math.min(radius, Math.min(w, h) / 2f);
        if (r < 0.75f) {
            texture(0);
            gradQuad(x, y, x + w, y + h, 0f, 0f, 1f, 1f);
            endGradient();
            return;
        }
        int rpx = Math.max(1, Math.round(r * scale));
        int tex = Md3Shapes.fillCorner(rpx);
        texture(0);
        gradQuad(x + r, y, x + w - r, y + h, 0f, 0f, 1f, 1f);
        gradQuad(x, y + r, x + r, y + h - r, 0f, 0f, 1f, 1f);
        gradQuad(x + w - r, y + r, x + w, y + h - r, 0f, 0f, 1f, 1f);
        // 四个角要像 roundRect() 那样镜像 UV，否则右上/左下会拿到同一块圆弧。
        gradImage(tex, x, y, x + r, y + r, 0f, 0f, 1f, 1f);
        gradImage(tex, x + w - r, y, x + w, y + r, 1f, 0f, 0f, 1f);
        gradImage(tex, x, y + h - r, x + r, y + h, 0f, 1f, 1f, 0f);
        gradImage(tex, x + w - r, y + h - r, x + w, y + h, 1f, 1f, 0f, 0f);
        endGradient();
    }

    /** Soar 的 drawGradientOutlineRoundedRect：一圈带渐变的描边。 */
    public void gradientStrokeRoundRect(float x, float y, float w, float h, float radius,
                                        float stroke, int color1, int color2) {
        if (w <= 0f || h <= 0f) return;
        if (Md3Colors.a(color1) == 0 && Md3Colors.a(color2) == 0) return;
        beginGradient(x, y, w, h, color1, color2);
        float r = Math.min(radius, Math.min(w, h) / 2f);
        float s = Math.max(stroke, 1f / scale);
        if (r < 0.75f) {
            texture(0);
            gradQuad(x, y, x + w, y + s, 0f, 0f, 1f, 1f);
            gradQuad(x, y + h - s, x + w, y + h, 0f, 0f, 1f, 1f);
            gradQuad(x, y + s, x + s, y + h - s, 0f, 0f, 1f, 1f);
            gradQuad(x + w - s, y + s, x + w, y + h - s, 0f, 0f, 1f, 1f);
            endGradient();
            return;
        }
        int rpx = Math.max(1, Math.round(r * scale));
        int spx = Math.max(1, Math.round(s * scale));
        int tex = Md3Shapes.strokeCorner(rpx, spx);
        texture(0);
        gradQuad(x + r, y, x + w - r, y + s, 0f, 0f, 1f, 1f);
        gradQuad(x + r, y + h - s, x + w - r, y + h, 0f, 0f, 1f, 1f);
        gradQuad(x, y + r, x + s, y + h - r, 0f, 0f, 1f, 1f);
        gradQuad(x + w - s, y + r, x + w, y + h - r, 0f, 0f, 1f, 1f);
        gradImage(tex, x, y, x + r, y + r, 0f, 0f, 1f, 1f);
        gradImage(tex, x + w - r, y, x + w, y + r, 1f, 0f, 0f, 1f);
        gradImage(tex, x, y + h - r, x + r, y + h, 0f, 1f, 1f, 0f);
        gradImage(tex, x + w - r, y + h - r, x + w, y + h, 1f, 1f, 0f, 0f);
        endGradient();
    }

    /** Soar 的 drawGradientShadow：10 层由粗到细的渐变描边叠成柔光投影。 */
    public void gradientShadow(float x, float y, float w, float h, float radius, int color1, int color2) {
        gradientShadow(x, y, w, h, radius, color1, color2, 1f);
    }

    /** 同上，mul 控制整体淡入淡出（0~1）。 */
    public void gradientShadow(float x, float y, float w, float h, float radius,
                               int color1, int color2, float mul) {
        int alpha = 1;
        for (float f = 10f; f > 0f; f--) {
            gradientStrokeRoundRect(x - f / 2f, y - f / 2f, w + f, h + f, radius + 2f, f,
                    Md3Colors.alpha(color1, Math.min(255, Math.round(alpha * mul))),
                    Md3Colors.alpha(color2, Math.min(255, Math.round(alpha * mul))));
            alpha += 3;
        }
    }

    public void pushMatrix() {
        flushBatch();
        GlStateManager.pushMatrix();
    }

    public void popMatrix() {
        flushBatch();
        GlStateManager.popMatrix();
    }

    public void scale(float factor) {
        flushBatch();
        GlStateManager.scale(factor, factor, 1f);
    }

    public void translate(float x, float y) {
        flushBatch();
        GlStateManager.translate(x, y, 0f);
    }

    public void rotate(float degrees) {
        flushBatch();
        GlStateManager.rotate(degrees, 0f, 0f, 1f);
    }

    /* ------------------------------------------------------------------ */
    /* text + icons                                                       */
    /* ------------------------------------------------------------------ */

    public float text(String text, float x, float yTop, Md3Type type, int color) {
        // 26.12.06_6：删掉「亮色页面把字体颜色改成白色」的机制。
        // 文字颜色现在完全由色板决定；亮色主题在 ClientTheme 里把 on* 文字色保持成
        // 暗色主题那一套（见 buildScheme），所以两套主题下字体颜色一致，不再闪黑/发灰。
        return Md3Fonts.draw(this, text, x, yTop, type, color);
    }

    public float textWidth(String text, Md3Type type) {
        return Md3Fonts.width(text, type);
    }

    public void textCentered(String text, float centerX, float yTop, Md3Type type, int color) {
        text(text, centerX - textWidth(text, type) / 2f, yTop, type, color);
    }

    public void icon(String name, float x, float y, float size, int color) {
        Md3Icons.draw(this, name, x, y, size, color);
    }

    /* ------------------------------------------------------------------ */
    /* clipping                                                           */
    /* ------------------------------------------------------------------ */

    public void pushClip(float x, float y, float w, float h) {
        flushBatch();
        int nx = (int) Math.floor(x);
        int ny = (int) Math.floor(y);
        int nr = (int) Math.ceil(x + w);
        int nb = (int) Math.ceil(y + h);
        if (!clips.isEmpty()) {
            int[] p = clips.peek();
            nx = Math.max(nx, p[0]);
            ny = Math.max(ny, p[1]);
            nr = Math.min(nr, p[0] + p[2]);
            nb = Math.min(nb, p[1] + p[3]);
        }
        int nw = Math.max(0, nr - nx);
        int nh = Math.max(0, nb - ny);
        clips.push(new int[]{nx, ny, nw, nh});
        applyScissor(nx, ny, nw, nh);
    }

    public void popClip() {
        if (clips.isEmpty()) return;
        flushBatch();
        clips.pop();
        if (clips.isEmpty()) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            int[] p = clips.peek();
            applyScissor(p[0], p[1], p[2], p[3]);
        }
    }

    private void applyScissor(int x, int y, int w, int h) {
        flushBatch();
        if (w <= 0 || h <= 0) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(0, 0, 0, 0);
            return;
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        // 1.0.3：Scissor 与 GUI 矩阵使用同一套中心缩放。
        float s = uiScale;
        float sx = x;
        float sy = y;
        float sw = w;
        float sh = h;
        if (s != 1f) {
            sx = width / 2f + (x - width / 2f) * s;
            sy = height / 2f + (y - height / 2f) * s;
            sw = w * s;
            sh = h * s;
        }
        // Use the exact design->framebuffer ratio; integer rounding clips the
        // right/bottom edge on fractional GUI scales (e.g. 3.28x).
        int px = (int) Math.floor(sx * pixelScale);
        int py = (int) Math.floor(framebufferHeight - (sy + sh) * pixelScale);
        int pw = (int) Math.ceil(sw * pixelScale);
        int ph = (int) Math.ceil(sh * pixelScale);
        GL11.glScissor(px, py, pw, ph);
    }
}
