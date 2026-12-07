package net.amethystcos;

import java.util.ArrayList;
import java.util.List;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Text;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.LivingEntity;
import org.lwjgl.opengl.GL11;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * 饰品面板，布局照 OCB 那套：顶部一排页签，左边两列「图标 + 名字」列表，
 * 列表底部是搜索框和页码，右边一块预览区，最下面居中一个返回按钮。
 *
 * <p>不再用大卡片网格——那种排法一屏只放得下十几张、还得滚很久。
 * 现在一行 38 像素、两列并排，一页能扫完十几二十件，找东西快得多。
 *
 * <p>预览区在游戏里（有 {@code client.player}）走原版 {@code SurvivalInventoryScreen#renderEntity}
 * 画真 3D 玩家；在标题界面这种没有玩家的地方退化成一张提示卡，不会崩。
 */
public class CosmeticsScreen extends Screen {

    private static final int TAB_CAPE = 0;
    private static final int TAB_WINGS = 1;
    private static final int TAB_HAT = 2;

    private static final float PAD = 12f;

    private final Screen parent;
    private final Md3Canvas canvas = new Md3Canvas();
    private final List<RowBox> rows = new ArrayList<RowBox>();

    private int tab = TAB_CAPE;
    private int page;
    private String query = "";
    private boolean searchFocused;

    private float cardX;
    private float cardY;
    private float cardW;
    private float cardH;

    private float tabY;
    private float tabH = 24f;
    private final float[] tabXs = new float[3];
    private final float[] tabWs = new float[3];

    private float leftX;
    private float leftY;
    private float leftW;
    private float leftH;
    private float listY;
    private float listH;
    private float colW;
    private float rowH;
    private float iconSize;
    private int rowsPerCol;
    private int perPage;

    private float rightX;
    private float rightY;
    private float rightW;
    private float rightH;

    private float searchX;
    private float searchY;
    private float searchW;
    private float searchH = 22f;
    private float pagerX;
    private float pagerY;

    private float backX;
    private float backY;
    private float backW;
    private float backH = 22f;

    private float closeX;
    private float closeY;
    private final float closeSize = 26f;

    /** 26.12.06：显示他人饰品开关，从设置页挪进面板右上角。 */
    private float showX;
    private float showY;
    private final float showW = 40f;
    private final float showH = 22f;

    private long lastNanos;
    private float dt;

    // 预览架视角：可在预览区按住拖拽，水平转 yaw、上下调 pitch。
    // 实机标定：本预览矩阵下 yaw=0 为后背朝镜头（披风正面完整朝外），yaw=180 为正面朝镜头。
    private boolean previewDragging;
    private int previewLastX;
    private int previewLastY;
    private float previewYaw = 0F;
    private float previewPitch = 0F;

    public CosmeticsScreen(Screen parent) {
        this.parent = parent;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        if (this.buttons != null) {
            this.buttons.clear();
        }
        CosmeticCatalog.reload();

        this.cardW = Math.min(1080f, this.width - 16f);
        this.cardH = Math.min(680f, this.height - 16f);
        this.cardX = (this.width - this.cardW) / 2f;
        this.cardY = (this.height - this.cardH) / 2f;

        this.tabY = this.cardY + PAD;
        this.closeX = this.cardX + this.cardW - this.closeSize - 8f;
        this.showX = this.closeX - 18f - this.showW;
        this.showY = this.tabY + (this.tabH - this.showH) / 2f;
        this.closeY = this.cardY + 8f;

        float tx = this.cardX + PAD;
        for (int i = 0; i < 3; i++) {
            float w = this.canvas.textWidth(tabLabel(i), Md3Type.LABEL_LARGE) + 26f;
            this.tabXs[i] = tx;
            this.tabWs[i] = Math.max(74f, w);
            tx += this.tabWs[i] + 6f;
        }

        float contentY = this.tabY + this.tabH + 10f;
        this.backW = 96f;
        this.backY = this.cardY + this.cardH - PAD - this.backH;
        float contentH = this.backY - 8f - contentY;

        float contentW = this.cardW - PAD * 2f;
        float previewW = Math.max(132f, Math.min(210f, contentW * 0.32f));
        this.leftW = contentW - previewW - 10f;
        this.leftX = this.cardX + PAD;
        this.leftY = contentY;
        this.leftH = contentH;
        this.rightX = this.leftX + this.leftW + 10f;
        this.rightY = contentY;
        this.rightW = previewW;
        this.rightH = contentH;
        this.backX = this.cardX + (this.cardW - this.backW) / 2f;

        // 行高跟着可用高度收缩：小分辨率下也能排满两列多行，不至于一页只放两件。
        float innerPad = 8f;
        this.listY = this.leftY + 30f;
        float footerH = this.searchH + 8f;
        this.listH = this.leftH - (this.listY - this.leftY) - footerH - innerPad;
        this.rowH = Math.max(18f, Math.min(32f, this.listH / 5.5f));
        this.iconSize = Math.max(14f, this.rowH - 6f);
        this.colW = (this.leftW - innerPad * 2f - 6f) / 2f;
        this.rowsPerCol = Math.max(1, (int) Math.floor((this.listH + 2f) / this.rowH));
        this.perPage = this.rowsPerCol * 2;

        this.searchX = this.leftX + innerPad;
        this.searchY = this.leftY + this.leftH - innerPad - this.searchH;
        this.searchW = Math.min(190f, this.leftW * 0.55f);
        this.pagerX = this.leftX + this.leftW - innerPad - 88f;
        this.pagerY = this.searchY;

        this.page = 0;
    }

    private String tabLabel(int index) {
        switch (index) {
            case TAB_WINGS: return ClientLang.t("翅膀", "Wings");
            case TAB_HAT: return ClientLang.t("帽子", "Hats");
            default: return ClientLang.t("披风", "Capes");
        }
    }

    private CosmeticType currentType() {
        switch (this.tab) {
            case TAB_WINGS: return CosmeticType.WINGS;
            case TAB_HAT: return CosmeticType.HAT;
            default: return CosmeticType.CAPE;
        }
    }

    /** 当前页签下、按搜索词过滤后的清单。 */
    private List<Cosmetic> visibleItems() {
        List<Cosmetic> all = CosmeticCatalog.list(this.currentType());
        if (this.query.isEmpty()) {
            return all;
        }
        String q = this.query.toLowerCase();
        List<Cosmetic> out = new ArrayList<Cosmetic>();
        for (Cosmetic item : all) {
            if (item.name.toLowerCase().contains(q)) {
                out.add(item);
            }
        }
        return out;
    }

    private int pageCount(List<Cosmetic> items) {
        // 列表第 0 格永远是「不佩戴」，所以总条数是 items + 1
        int total = items.size() + 1;
        return Math.max(1, (total + this.perPage - 1) / this.perPage);
    }

    private void clampPage(List<Cosmetic> items) {
        int pages = pageCount(items);
        if (this.page >= pages) {
            this.page = pages - 1;
        }
        if (this.page < 0) {
            this.page = 0;
        }
    }

    @Override
    public void render(int mouseX, int mouseY, float tickDelta) {
        long now = System.nanoTime();
        this.dt = this.lastNanos == 0L ? 0.016f : Math.min(0.06f, (now - this.lastNanos) / 1.0E9f);
        this.lastNanos = now;

        super.render(mouseX, mouseY, tickDelta);
        Md3Theme theme = ClientTheme.get();
        ClientUi.panoramaLayer(this.width, this.height);
        this.canvas.begin(this.width, this.height);
        ClientUi.backdrop(this.canvas, theme, this.width, this.height,
                this.client != null && this.client.world != null);
        this.canvas.fill(0f, 0f, this.width, this.height, Md3Colors.alpha(theme.colors.scrim, 0.55f));

        this.canvas.shadow(this.cardX, this.cardY, this.cardW, this.cardH, 22f, 3);
        this.canvas.roundRect(this.cardX, this.cardY, this.cardW, this.cardH, 22f,
                Md3Colors.alpha(theme.colors.surfaceContainerHigh, 0.94f));

        this.renderShowOthers(theme, mouseX, mouseY);
        this.renderTabs(theme, mouseX, mouseY);
        this.renderLeft(theme, mouseX, mouseY);
        this.renderRight(theme, mouseX, mouseY);
        this.renderBack(theme, mouseX, mouseY);
        this.renderClose(theme, mouseX, mouseY);

        this.canvas.end();

        this.renderPreviewEntity(mouseX, mouseY);
    }

    /* ------------------------------------------------------------------ */
    /* 顶部页签                                                            */
    /* ------------------------------------------------------------------ */

    private void renderShowOthers(Md3Theme theme, int mouseX, int mouseY) {
        boolean on = CosmeticsConfig.showOthers;
        int track = on ? theme.colors.primary
                : Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.38f);
        this.canvas.roundRect(this.showX, this.showY, this.showW, this.showH, this.showH / 2f, track);
        float knob = this.showH - 6f;
        float knobX = on ? this.showX + this.showW - 3f - knob : this.showX + 3f;
        this.canvas.roundRect(knobX, this.showY + 3f, knob, knob, knob / 2f, 0xFFFFFFFF);
        String label = ClientLang.t("显示他人饰品", "Show on others");
        float tw = this.canvas.textWidth(label, Md3Type.LABEL_MEDIUM);
        Md3Text.centered(this.canvas, label, this.showX - 8f - tw / 2f,
                this.showY + this.showH / 2f, Md3Type.LABEL_MEDIUM,
                Md3Colors.alpha(theme.colors.onSurface, 0.75f));
    }

    private void renderTabs(Md3Theme theme, int mouseX, int mouseY) {
        for (int i = 0; i < 3; i++) {
            boolean selected = this.tab == i;
            boolean hot = ClientUi.hit(mouseX, mouseY, this.tabXs[i], this.tabY, this.tabWs[i], this.tabH);
            int bg = selected ? theme.colors.primary
                    : (hot ? theme.colors.surfaceContainerHighest : Md3Colors.alpha(theme.colors.onSurface, 0.05f));
            int fg = selected ? theme.colors.onPrimary : theme.colors.onSurfaceVariant;
            this.canvas.roundRect(this.tabXs[i], this.tabY, this.tabWs[i], this.tabH, 7f, bg);
            Md3Text.centered(this.canvas, tabLabel(i), this.tabXs[i] + this.tabWs[i] / 2f,
                    this.tabY + this.tabH / 2f, Md3Type.LABEL_LARGE, fg);
        }
    }

    /* ------------------------------------------------------------------ */
    /* 左：列表                                                            */
    /* ------------------------------------------------------------------ */

    private void renderLeft(Md3Theme theme, int mouseX, int mouseY) {
        this.canvas.roundRect(this.leftX, this.leftY, this.leftW, this.leftH, 14f,
                Md3Colors.alpha(theme.colors.surfaceContainerHigh, 0.42f));

        String head = tabLabel(this.tab) + "  ·  " + CosmeticCatalog.count(this.currentType());
        this.canvas.text(head, this.leftX + 10f, this.leftY + 9f, Md3Type.LABEL_MEDIUM,
                theme.colors.onSurfaceVariant);

        this.rows.clear();
        List<Cosmetic> items = visibleItems();
        this.clampPage(items);
        CosmeticType type = this.currentType();
        String equipped = CosmeticsConfig.keyOf(type);

        int start = this.page * this.perPage;
        this.canvas.pushClip(this.leftX + 6f, this.listY, this.leftW - 12f, this.listH);
        for (int slot = 0; slot < this.perPage; slot++) {
            int index = start + slot;
            if (index > items.size()) {
                break;
            }
            int col = slot % 2;
            int row = slot / 2;
            float x = this.leftX + 8f + col * (this.colW + 6f);
            float y = this.listY + row * this.rowH;
            Cosmetic item = index == 0 ? null : items.get(index - 1);
            boolean selected = item == null ? (equipped == null || equipped.isEmpty())
                    : item.key.equals(equipped);
            this.renderRow(theme, item, x, y, this.colW, selected, mouseX, mouseY);
            this.rows.add(new RowBox(x, y, this.colW, this.rowH, item));
        }
        this.canvas.popClip();

        this.renderSearch(theme, mouseX, mouseY);
        this.renderPager(theme, items, mouseX, mouseY);
    }

    private void renderRow(Md3Theme theme, Cosmetic item, float x, float y, float w,
                           boolean selected, int mouseX, int mouseY) {
        float h = this.rowH - 2f;
        float icon = this.iconSize;
        boolean hot = ClientUi.hit(mouseX, mouseY, x, y, w, h);
        if (selected) {
            this.canvas.roundRect(x, y, w, h, 6f, Md3Colors.alpha(theme.colors.primary, 0.16f));
            this.canvas.strokeRoundRect(x, y, w, h, 6f, 1f, theme.colors.primary);
        } else if (hot) {
            this.canvas.roundRect(x, y, w, h, 6f, Md3Colors.alpha(theme.colors.onSurface, 0.07f));
        }

        float iconX = x + 4f;
        float iconY = y + (h - icon) / 2f;
        this.canvas.roundRect(iconX, iconY, icon, icon, 4f,
                Md3Colors.alpha(theme.colors.onSurface, 0.06f));
        if (item == null) {
            Md3Text.centered(this.canvas, "—", iconX + icon / 2f, iconY + icon / 2f,
                    Md3Type.LABEL_SMALL, theme.colors.onSurfaceVariant);
        } else {
            this.drawThumb(item, iconX, iconY, icon);
        }

        float textX = iconX + icon + 6f;
        float textW = w - (textX - x) - 6f;
        String name = item == null ? ClientLang.t("不佩戴", "None") : item.name.replace('_', ' ');
        Md3Type type = this.rowH < 24f ? Md3Type.LABEL_SMALL : Md3Type.LABEL_MEDIUM;
        String shown = ClientUi.fit(this.canvas, name, type, textW);
        this.canvas.text(shown, textX, Md3Text.topForCenter(y + h / 2f, type), type,
                selected ? theme.colors.onSurface : Md3Colors.alpha(theme.colors.onSurface, 0.86f));
    }

    /**
     * 缩略图按原比例塞进方框，不拉伸。
     *
     * <p>披风图是一张 128×64 布局：左半 22×16 是正面（有图案的那一面），右半是背面/内侧
     * （多数是纯色）。整张画进 26px 图标里，真正有内容的正面只占一半、等于白糊一片，
     * 所以披风只取正面 UV：u 0→0.172、v 0→0.266（对应 512×256 上的 0..88 / 0..68）。
     */
    private void drawThumb(Cosmetic item, float x, float y, float box) {
        int glId = CosmeticAssets.glId(item.thumbnail);
        if (glId <= 0) {
            return;
        }
        int[] size = CosmeticAssets.sizeOf(item.thumbnail);
        float u0 = 0f;
        float v0 = 0f;
        float u1 = 1f;
        float v1 = 1f;
        if (item.type == CosmeticType.CAPE) {
            u1 = 88f / 512f;
            v1 = 68f / 256f;
        }
        float texW = size[0] <= 0 ? 1f : size[0] * (u1 - u0);
        float texH = size[1] <= 0 ? 1f : size[1] * (v1 - v0);
        float aspect = texH <= 0f ? 1f : texW / texH;
        float dw = box;
        float dh = box;
        if (aspect > 1f) {
            dh = box / aspect;
        } else {
            dw = box * aspect;
        }
        this.canvas.image(glId, x + (box - dw) / 2f, y + (box - dh) / 2f, dw, dh,
                u0, v0, u1, v1, 0xFFFFFFFF);
    }

    private void renderSearch(Md3Theme theme, int mouseX, int mouseY) {
        int bg = this.searchFocused ? Md3Colors.alpha(theme.colors.primary, 0.12f)
                : Md3Colors.alpha(theme.colors.onSurface, 0.06f);
        this.canvas.roundRect(this.searchX, this.searchY, this.searchW, this.searchH, 8f, bg);
        if (this.searchFocused) {
            this.canvas.strokeRoundRect(this.searchX, this.searchY, this.searchW, this.searchH, 8f,
                    1f, theme.colors.primary);
        }
        String label = this.query.isEmpty()
                ? ClientLang.t("搜索 " + tabLabel(this.tab) + "…", "Search " + tabLabel(this.tab) + "…")
                : this.query;
        this.canvas.text(ClientUi.fit(this.canvas, label, Md3Type.LABEL_MEDIUM, this.searchW - 22f),
                this.searchX + 10f, this.searchY + 7f, Md3Type.LABEL_MEDIUM,
                this.query.isEmpty() ? Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.75f)
                        : theme.colors.onSurface);

        if (this.searchFocused) {
            float w = this.canvas.textWidth(label, Md3Type.LABEL_MEDIUM);
            boolean blink = (System.nanoTime() / 500_000_000L) % 2L == 0L;
            if (blink) {
                this.canvas.fill(Math.min(this.searchX + 10f + w + 1f, this.searchX + this.searchW - 8f),
                        this.searchY + 6f, 1f, this.searchH - 12f, theme.colors.primary);
            }
        }
    }

    private void renderPager(Md3Theme theme, List<Cosmetic> items, int mouseX, int mouseY) {
        int pages = pageCount(items);
        if (pages <= 1) {
            return;
        }
        float y = this.pagerY;
        boolean leftHot = ClientUi.hit(mouseX, mouseY, this.pagerX, y, 22f, this.searchH);
        boolean rightHot = ClientUi.hit(mouseX, mouseY, this.pagerX + 66f, y, 22f, this.searchH);
        int active = theme.colors.onSurface;
        int dim = Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.5f);

        this.canvas.roundRect(this.pagerX, y, 22f, this.searchH, 8f,
                leftHot && this.page > 0 ? Md3Colors.alpha(theme.colors.onSurface, 0.12f) : 0);
        Md3Text.centered(this.canvas, "<", this.pagerX + 11f, y + this.searchH / 2f,
                Md3Type.LABEL_LARGE, this.page > 0 ? active : dim);

        String label = (this.page + 1) + " / " + pages;
        Md3Text.centered(this.canvas, label, this.pagerX + 44f, y + this.searchH / 2f,
                Md3Type.LABEL_MEDIUM, theme.colors.onSurfaceVariant);

        this.canvas.roundRect(this.pagerX + 66f, y, 22f, this.searchH, 8f,
                rightHot && this.page < pages - 1 ? Md3Colors.alpha(theme.colors.onSurface, 0.12f) : 0);
        Md3Text.centered(this.canvas, ">", this.pagerX + 77f, y + this.searchH / 2f,
                Md3Type.LABEL_LARGE, this.page < pages - 1 ? active : dim);
    }

    /* ------------------------------------------------------------------ */
    /* 右：预览                                                            */
    /* ------------------------------------------------------------------ */

    private void renderRight(Md3Theme theme, int mouseX, int mouseY) {
        this.canvas.roundRect(this.rightX, this.rightY, this.rightW, this.rightH, 14f,
                Md3Colors.alpha(theme.colors.surfaceContainerHigh, 0.42f));
        this.canvas.text(ClientLang.t("预览", "Preview"), this.rightX + 12f, this.rightY + 14f,
                Md3Type.LABEL_MEDIUM, theme.colors.onSurfaceVariant);

        CosmeticType type = this.currentType();
        String key = CosmeticsConfig.keyOf(type);
        String desc = key == null || key.isEmpty()
                ? ClientLang.t("未佩戴", "Nothing equipped")
                : key.substring(key.indexOf(':') + 1);
        Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, desc, Md3Type.LABEL_SMALL,
                this.rightW - 24f), this.rightX + this.rightW / 2f,
                this.rightY + this.rightH - 34f, Md3Type.LABEL_SMALL, theme.colors.onSurface);

        String hint = this.client != null && this.client.player != null
                ? ClientLang.t("拖动鼠标转视角", "Click and drag to rotate")
                : ClientLang.t("进世界后显示 3D 预览", "3D preview inside a world");
        Md3Text.centered(this.canvas, hint, this.rightX + this.rightW / 2f,
                this.rightY + this.rightH - 18f, Md3Type.LABEL_SMALL,
                Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.8f));
    }

    /**
     * 3D 玩家预览：只在有真实玩家时画，画在 canvas 之外，避免和 MD3 的矩阵打架。
     *
     * <p>复刻原版 {@code SurvivalInventoryScreen#renderEntity} 的矩阵与光照，但把朝向交给
     * {@link #previewYaw} / {@link #previewPitch}：原版封装把 yaw 限制在 ±60° 出头，
     * 翻不到披风那一侧；这里直接写实体偏航角，默认摆成后背朝镜头，让披风正面完整露出，
     * 也支持在预览区按住拖拽自由旋转。
     */
    private void renderPreviewEntity(int mouseX, int mouseY) {
        if (this.client == null || this.client.player == null) {
            return;
        }
        LivingEntity entity = this.client.player;
        float cx = this.rightX + this.rightW / 2f;
        float cy = this.rightY + this.rightH / 2f + 6f;
        int size = (int) Math.max(24f, Math.min(48f, this.rightH * 0.22f));
        EntityRenderDispatcher dispatcher = this.client.getEntityRenderManager();

        // 面板的主体是 Md3Canvas 的 2D 绘制，结束时 depth test 是关的、blend 是开的。
        // 3D 实体如果直接接着画，零件之间没有深度遮挡，披风/头发/手臂会互相盖错，
        // 看起来就像人物被“拆开”了。这里先把 3D 需要的最小状态打开，画完原样还原。
        boolean prevDepthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean prevDepthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        boolean prevBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean prevAlphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        boolean prevCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean prevTexture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        int prevBlendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        int prevBlendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);

        float savedPrevBodyYaw = entity.prevBodyYaw;
        float savedBodyYaw = entity.bodyYaw;
        float savedPrevYaw = entity.prevYaw;
        float savedYaw = entity.yaw;
        float savedPrevPitch = entity.prevPitch;
        float savedPitch = entity.pitch;
        float savedPrevHeadYaw = entity.prevHeadYaw;
        float savedHeadYaw = entity.headYaw;

        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(GL11.GL_LEQUAL);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.enableCull();
        GlStateManager.enableTexture();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) cx, (float) (cy + size * 0.62f), 50.0F);
        GlStateManager.scale((float) (-size), (float) size, (float) size);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);

        GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
        DiffuseLighting.enableNormally();
        GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(this.previewPitch, 1.0F, 0.0F, 0.0F);

        entity.prevBodyYaw = this.previewYaw;
        entity.bodyYaw = this.previewYaw;
        entity.prevYaw = this.previewYaw;
        entity.yaw = this.previewYaw;
        entity.prevPitch = this.previewPitch;
        entity.pitch = this.previewPitch;
        entity.prevHeadYaw = this.previewYaw;
        entity.headYaw = this.previewYaw;

        dispatcher.setYaw(180.0F);
        dispatcher.setRenderShadows(false);
        dispatcher.render(entity, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        dispatcher.setRenderShadows(true);

        entity.prevBodyYaw = savedPrevBodyYaw;
        entity.bodyYaw = savedBodyYaw;
        entity.prevYaw = savedPrevYaw;
        entity.yaw = savedYaw;
        entity.prevPitch = savedPrevPitch;
        entity.pitch = savedPitch;
        entity.prevHeadYaw = savedPrevHeadYaw;
        entity.headYaw = savedHeadYaw;

        GlStateManager.popMatrix();
        DiffuseLighting.disable();
        GlStateManager.disableRescaleNormal();
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);

        GlStateManager.depthMask(prevDepthMask);
        if (prevDepthTest) GlStateManager.enableDepthTest(); else GlStateManager.disableDepthTest();
        if (prevAlphaTest) GlStateManager.enableAlphaTest(); else GlStateManager.disableAlphaTest();
        if (prevCull) GlStateManager.enableCull(); else GlStateManager.disableCull();
        if (prevTexture) GlStateManager.enableTexture(); else GlStateManager.disableTexture();
        if (prevBlend) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(prevBlendSrc, prevBlendDst);
        } else {
            GlStateManager.disableBlend();
        }
    }

    /* ------------------------------------------------------------------ */
    /* 底部按钮                                                            */
    /* ------------------------------------------------------------------ */

    private void renderBack(Md3Theme theme, int mouseX, int mouseY) {
        boolean hot = ClientUi.hit(mouseX, mouseY, this.backX, this.backY, this.backW, this.backH);
        this.canvas.roundRect(this.backX, this.backY, this.backW, this.backH, 7f,
                hot ? theme.colors.primary : Md3Colors.alpha(theme.colors.onSurface, 0.07f));
        Md3Text.centered(this.canvas, ClientLang.t("返回", "Back"), this.backX + this.backW / 2f,
                this.backY + this.backH / 2f, Md3Type.LABEL_LARGE,
                hot ? theme.colors.onPrimary : theme.colors.onSurface);
    }

    private void renderClose(Md3Theme theme, int mouseX, int mouseY) {
        boolean hot = ClientUi.hit(mouseX, mouseY, this.closeX, this.closeY, this.closeSize, this.closeSize);
        this.canvas.roundRect(this.closeX, this.closeY, this.closeSize, this.closeSize,
                this.closeSize / 2f,
                hot ? theme.colors.surfaceContainerHighest : Md3Colors.alpha(theme.colors.onSurface, 0.06f));
        this.canvas.icon("close", this.closeX + this.closeSize / 2f - 8f,
                this.closeY + this.closeSize / 2f - 8f, 16f, theme.colors.onSurface);
    }

    /* ------------------------------------------------------------------ */
    /* 交互                                                                */
    /* ------------------------------------------------------------------ */

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return;
        }
        // 预览区按住 = 拖拽转动模型，不触发列表/页签的点击。
        if (ClientUi.hit(mouseX, mouseY, this.rightX, this.rightY, this.rightW, this.rightH)) {
            this.previewDragging = true;
            this.previewLastX = mouseX;
            this.previewLastY = mouseY;
            return;
        }
        if (ClientUi.hit(mouseX, mouseY, this.showX, this.showY, this.showW, this.showH)) {
            CosmeticsConfig.showOthers = !CosmeticsConfig.showOthers;
            CosmeticsConfig.save();
            ClientUi.click();
            return;
        }
        if (ClientUi.hit(mouseX, mouseY, this.closeX, this.closeY, this.closeSize, this.closeSize)
                || ClientUi.hit(mouseX, mouseY, this.backX, this.backY, this.backW, this.backH)) {
            ClientUi.click();
            this.close();
            return;
        }

        this.searchFocused = ClientUi.hit(mouseX, mouseY, this.searchX, this.searchY, this.searchW, this.searchH);
        if (this.searchFocused) {
            ClientUi.click();
            return;
        }

        for (int i = 0; i < 3; i++) {
            if (ClientUi.hit(mouseX, mouseY, this.tabXs[i], this.tabY, this.tabWs[i], this.tabH)) {
                if (this.tab != i) {
                    this.tab = i;
                    this.page = 0;
                    this.query = "";
                }
                ClientUi.click();
                return;
            }
        }

        List<Cosmetic> items = visibleItems();
        int pages = pageCount(items);
        if (pages > 1) {
            if (ClientUi.hit(mouseX, mouseY, this.pagerX, this.pagerY, 22f, this.searchH)) {
                if (this.page > 0) {
                    this.page--;
                    ClientUi.click();
                }
                return;
            }
            if (ClientUi.hit(mouseX, mouseY, this.pagerX + 66f, this.pagerY, 22f, this.searchH)) {
                if (this.page < pages - 1) {
                    this.page++;
                    ClientUi.click();
                }
                return;
            }
        }

        for (RowBox row : this.rows) {
            if (ClientUi.hit(mouseX, mouseY, row.x, row.y, row.w, row.h - 2f)) {
                CosmeticType type = this.currentType();
                if (row.item == null || row.item.key.equals(CosmeticsConfig.keyOf(type))) {
                    CosmeticsConfig.equip(type, "");
                } else {
                    CosmeticsConfig.equip(type, row.item.key);
                }
                ClientUi.click();
                return;
            }
        }
    }

    @Override
    protected void mouseDragged(int mouseX, int mouseY, int button, long mouseLastClicked) {
        if (!this.previewDragging || button != 0) {
            return;
        }
        int dx = mouseX - this.previewLastX;
        int dy = mouseY - this.previewLastY;
        this.previewLastX = mouseX;
        this.previewLastY = mouseY;
        this.previewYaw += dx * 0.6F;
        this.previewPitch += dy * 0.4F;
        this.previewPitch = Math.max(-30F, Math.min(30F, this.previewPitch));
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        this.previewDragging = false;
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void handleMouse() {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            List<Cosmetic> items = visibleItems();
            int pages = pageCount(items);
            if (pages > 1) {
                int next = this.page + (wheel > 0 ? -1 : 1);
                if (next < 0) {
                    next = 0;
                }
                if (next > pages - 1) {
                    next = pages - 1;
                }
                this.page = next;
            }
        }
        super.handleMouse();
    }

    @Override
    protected void keyPressed(char ch, int code) {
        if (code == 1) {
            if (this.searchFocused && !this.query.isEmpty()) {
                this.query = "";
                this.page = 0;
                return;
            }
            this.close();
            return;
        }
        if (!this.searchFocused) {
            return;
        }
        if (code == 14) {
            if (!this.query.isEmpty()) {
                this.query = this.query.substring(0, this.query.length() - 1);
                this.page = 0;
            }
            return;
        }
        if (ch >= ' ' && ch != 127 && this.query.length() < 24) {
            this.query += ch;
            this.page = 0;
        }
    }

    private void close() {
        Keyboard.enableRepeatEvents(false);
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private static final class RowBox {
        final float x;
        final float y;
        final float w;
        final float h;
        /** null 表示列表第一格「不佩戴」。 */
        final Cosmetic item;

        RowBox(float x, float y, float w, float h, Cosmetic item) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.item = item;
        }
    }
}
