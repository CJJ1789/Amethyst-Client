package net.amethystcos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Button;
import net.client.ui.md3.widget.Md3IconButton;
import net.client.ui.md3.widget.Md3Progress;
import net.client.ui.md3.widget.Md3Surfaces;
import net.client.ui.md3.widget.Md3Text;
import net.client.ui.md3.widget.Md3TextField;
import org.lwjgl.opengl.Display;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/**
 * YSM 模型面板（MD3 组件版）。
 *
 * <p>排法还是 YSM 自带 GuiModelSelection 那一套：顶部搜索 + 收藏/全部 + 上级 + 几个图标，
 * 中间模型缩略图网格（52×90 比例，带 3D 小模型、名字、收藏星），底部上一页/页码/下一页，
 * 进子目录只列该目录的模型；大预览放在<b>右边</b>，名字/作者/贴图切换跟着预览走。
 *
 * <p>控件一律用内置 MD3 组件（{@link Md3TextField}、{@link Md3Button}、
 * {@link Md3IconButton}、{@link Md3Surfaces}），不再自己拿圆角矩形拼按钮；
 * 所有 YSM 设置都在面板里的「YSM 设置」页。
 */
public class YsmModelsScreen extends Screen {

    private static final int TAB_ALL = 0;
    private static final int TAB_FAVORITE = 1;

    private static final float TILE_RATIO = 52f / 88f;
    private static final float GAP_X = 5f;
    private static final float GAP_Y = 6f;

    private final Screen parent;
    private final Md3Canvas canvas = new Md3Canvas();

    private final Md3TextField search = new Md3TextField();
    private final Md3Button chipStar = new Md3Button(Md3Button.Variant.TEXT, "");
    private final Md3Button chipAll = new Md3Button(Md3Button.Variant.TEXT, "");
    private final Md3IconButton btnUp = new Md3IconButton();
    private final Md3IconButton btnAnim = new Md3IconButton();
    private final Md3IconButton btnInfo = new Md3IconButton();
    private final Md3IconButton btnSettings = new Md3IconButton();
    private final Md3IconButton btnReload = new Md3IconButton();
    private final Md3IconButton btnClose = new Md3IconButton();
    private final Md3Button btnPrev = new Md3Button(Md3Button.Variant.TEXT, "");
    private final Md3Button btnNext = new Md3Button(Md3Button.Variant.TEXT, "");

    private final List<Entry> entries = new ArrayList<Entry>();
    private final List<TileBox> tiles = new ArrayList<TileBox>();

    private int tab = TAB_ALL;
    private int page;
    private String query = "";
    private String path = "";
    private boolean searchFocused;

    private String previewId = "";
    private int textureIndex;
    private float previewYaw = 180f;
    private float previewPitch = 0f;

    private float cardX;
    private float cardY;
    private float cardW;
    private float cardH;

    private float headerY;
    private float headerH = 28f;

    private float searchX;
    private float searchW;
    private float chipsX;

    private float gridX;
    private float gridY;
    private float gridW;
    private float gridH;
    private float tileW;
    private float tileH;
    private int cols;
    private int rows;
    private int perPage;

    private float previewX;
    private float previewY;
    private float previewW;
    private float previewH;

    private float footerY;
    private float footerH = 26f;
    private float prevW = 62f;
    private float nextW = 62f;

    private boolean previewDragging;
    private int previewLastX;
    private int previewLastY;

    /** 渲染期间攒下的动作，等这一帧画完再执行。 */
    private int pendingDetail = -1;

    public YsmModelsScreen(Screen parent) {
        this.parent = parent;
    }

    /* ------------------------------ 初始化 ------------------------------ */

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.previewId = YsmBridge.selectedId();

        float pad = 6f;
        this.cardW = Math.min(520f, this.width - pad * 2f);
        this.cardH = Math.min(320f, this.height - pad * 2f);
        this.cardX = (this.width - this.cardW) / 2f;
        this.cardY = (this.height - this.cardH) / 2f;

        this.headerY = this.cardY + 8f;
        this.footerY = this.cardY + this.cardH - 8f - this.footerH;

        this.previewW = Math.max(104f, Math.min(152f, this.cardW * 0.30f));
        this.previewX = this.cardX + this.cardW - 10f - this.previewW;
        this.previewY = this.headerY + this.headerH + 8f;
        this.previewH = this.footerY - 8f - this.previewY;

        this.gridX = this.cardX + 10f;
        this.gridY = this.previewY;
        this.gridW = this.previewX - 10f - this.gridX;
        this.gridH = this.previewH;
        this.layoutTiles();

        this.searchX = this.gridX;
        this.searchW = Math.max(108f, Math.min(150f, this.cardW * 0.34f));
        this.search.variant = Md3TextField.Variant.OUTLINED;
        this.search.label = "";
        this.search.supporting = "";
        this.search.leadingIcon = "search";
        this.search.text = this.query;
        this.search.focused = this.searchFocused;
        this.search.setBounds(this.searchX, this.headerY, this.searchW, this.headerH);

        this.chipsX = this.searchX + this.searchW + 6f;
        this.chipStar.label = ClientLang.t("收藏", "Starred");
        this.chipStar.icon = "star";
        this.chipStar.labelType = Md3Type.LABEL_SMALL;
        this.chipStar.setBounds(this.chipsX, this.headerY + 2f, 54f, this.headerH - 4f);
        this.chipAll.label = ClientLang.t("全部", "All");
        this.chipAll.labelType = Md3Type.LABEL_SMALL;
        this.chipAll.setBounds(this.chipsX + 58f, this.headerY + 2f, 46f, this.headerH - 4f);

        float iconY = this.headerY + (this.headerH - 26f) / 2f;
        float iconX = this.chipAll.x + this.chipAll.w + 8f;
        this.configureIcon(this.btnUp, "keyboard_arrow_up", iconX, iconY, 26f);
        iconX += 28f;
        this.configureIcon(this.btnAnim, "play_arrow", iconX, iconY, 26f);
        iconX += 28f;
        this.configureIcon(this.btnInfo, "info", iconX, iconY, 26f);
        iconX += 28f;
        this.configureIcon(this.btnSettings, "tune", iconX, iconY, 26f);
        iconX += 28f;
        this.configureIcon(this.btnReload, "refresh", iconX, iconY, 26f);
        this.configureIcon(this.btnClose, "close", this.cardX + this.cardW - 12f - 26f, iconY, 26f);

        this.btnPrev.label = ClientLang.t("上一页", "Prev");
        this.btnPrev.icon = "arrow_back";
        this.btnPrev.labelType = Md3Type.LABEL_SMALL;
        this.btnPrev.setBounds(this.gridX, this.footerY + 1f, this.prevW, this.footerH - 2f);
        this.btnNext.label = ClientLang.t("下一页", "Next");
        this.btnNext.icon = "arrow_forward";
        this.btnNext.labelType = Md3Type.LABEL_SMALL;
        this.btnNext.setBounds(this.gridX + this.prevW + 6f + 56f + 6f, this.footerY + 1f,
                this.nextW, this.footerH - 2f);

        this.rebuildEntries();
    }

    private void configureIcon(Md3IconButton button, String icon, float x, float y, float size) {
        button.variant = Md3IconButton.Variant.STANDARD;
        button.icon = icon;
        button.setBounds(x, y, size, size);
    }

    /** 网格按可用空间铺：跟原版一样默认两行，高度不够就压矮格子。 */
    private void layoutTiles() {
        int wanted = this.gridH >= 240f ? 3 : (this.gridH >= 116f ? 2 : 1);
        this.rows = Math.max(1, wanted);
        this.tileH = Math.min(88f, (this.gridH - GAP_Y * (this.rows - 1)) / this.rows);
        this.tileW = this.tileH * TILE_RATIO;
        this.cols = Math.max(1, (int) Math.floor((this.gridW + GAP_X) / (this.tileW + GAP_X)));
        if (this.cols > 1 && this.tileW * this.cols + GAP_X * (this.cols - 1) > this.gridW) {
            this.cols--;
        }
        this.perPage = this.cols * this.rows;
    }

    /* ------------------------------ 数据 ------------------------------ */

    private void rebuildEntries() {
        this.entries.clear();
        if (!YsmBridge.isEnabled()) {
            this.clampPage();
            return;
        }
        List<String> ids = YsmBridge.modelIds();
        Set<String> folderSeen = new HashSet<String>();
        List<Entry> folders = new ArrayList<Entry>();
        String needle = this.query.trim().toLowerCase(Locale.ROOT);

        for (String id : ids) {
            if (id == null || id.isEmpty()) {
                continue;
            }
            if (!this.path.isEmpty() && !id.startsWith(this.path + "/")) {
                continue;
            }
            if (this.tab == TAB_FAVORITE && !YsmBridge.isFavorite(id)) {
                continue;
            }
            String rel = this.path.isEmpty() ? id : id.substring(this.path.length() + 1);
            int slash = rel.indexOf('/');
            if (slash >= 0) {
                String segment = rel.substring(0, slash);
                String folderPath = this.path.isEmpty() ? segment : this.path + "/" + segment;
                if (!needle.isEmpty() && !segment.toLowerCase(Locale.ROOT).contains(needle)) {
                    continue;
                }
                if (folderSeen.add(folderPath)) {
                    Entry entry = new Entry();
                    entry.folder = true;
                    entry.id = folderPath;
                    entry.label = prettify(segment);
                    folders.add(entry);
                }
            } else {
                String name = YsmBridge.displayName(id);
                if (name == null || name.isEmpty()) {
                    name = prettify(YsmBridge.leafName(id));
                }
                if (!needle.isEmpty()
                        && !name.toLowerCase(Locale.ROOT).contains(needle)
                        && !id.toLowerCase(Locale.ROOT).contains(needle)) {
                    continue;
                }
                Entry entry = new Entry();
                entry.folder = false;
                entry.id = id;
                entry.label = name;
                this.entries.add(entry);
            }
        }

        Comparator<Entry> byLabel = new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        };
        Collections.sort(folders, byLabel);
        Collections.sort(this.entries, byLabel);
        this.entries.addAll(0, folders);
        this.clampPage();
    }

    private static String prettify(String raw) {
        if (raw == null) {
            return "";
        }
        String value = raw.replace('_', ' ').trim();
        if (value.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private int pageCount() {
        return Math.max(1, (this.entries.size() + this.perPage - 1) / this.perPage);
    }

    private void clampPage() {
        int max = pageCount() - 1;
        this.page = Math.max(0, Math.min(max, this.page));
    }

    /* ------------------------------ 渲染 ------------------------------ */

    private float animTime;
    private final java.util.Set<String> requested = new java.util.HashSet<String>();

    @Override
    public void render(int mouseX, int mouseY, float tickDelta) {
        this.animTime += tickDelta;
        YsmBridge.requestBatch();

        super.render(mouseX, mouseY, tickDelta);
        Md3Theme theme = ClientTheme.get();
        ClientUi.panoramaLayer(this.width, this.height);
        this.canvas.begin(this.width, this.height);
        ClientUi.backdrop(this.canvas, theme, this.width, this.height,
                this.client != null && this.client.world != null);
        this.canvas.fill(0f, 0f, this.width, this.height, Md3Colors.alpha(theme.colors.scrim, 0.5f));

        Md3Surfaces.dialog(this.canvas, theme, this.cardX, this.cardY, this.cardW, this.cardH);

        boolean down = Mouse.isButtonDown(0);
        this.renderHeader(theme, mouseX, mouseY, down, tickDelta);
        this.renderGrid(theme, mouseX, mouseY);
        this.renderPreview(theme, mouseX, mouseY);
        this.renderFooter(theme, mouseX, mouseY, down, tickDelta);

        this.canvas.end();

        this.renderAllModels(mouseX, mouseY, tickDelta);
        this.handleWidgetClicks();
    }

    private void renderHeader(Md3Theme theme, int mouseX, int mouseY, boolean down, float dt) {
        this.search.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.chipStar.variant = this.tab == TAB_FAVORITE
                ? Md3Button.Variant.TONAL : Md3Button.Variant.TEXT;
        this.chipAll.variant = this.tab == TAB_ALL
                ? Md3Button.Variant.TONAL : Md3Button.Variant.TEXT;
        this.chipStar.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.chipAll.render(this.canvas, theme, mouseX, mouseY, down, dt);

        this.btnUp.visible = !this.path.isEmpty();
        if (this.btnUp.visible) {
            this.btnUp.render(this.canvas, theme, mouseX, mouseY, down, dt);
        }
        this.btnAnim.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.btnInfo.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.btnSettings.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.btnReload.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.btnClose.render(this.canvas, theme, mouseX, mouseY, down, dt);
    }

    private void renderGrid(Md3Theme theme, int mouseX, int mouseY) {
        this.tiles.clear();
        int start = this.page * this.perPage;

        if (this.entries.isEmpty()) {
            String empty = YsmBridge.isEnabled()
                    ? ClientLang.t("这里没有模型", "No models here")
                    : ClientLang.t("YSM 未启用", "YSM disabled");
            Md3Text.centered(this.canvas, empty, this.gridX + this.gridW / 2f,
                    this.gridY + this.gridH / 2f, Md3Type.LABEL_LARGE, theme.colors.onSurfaceVariant);
            return;
        }

        for (int slot = 0; slot < this.perPage; slot++) {
            int index = start + slot;
            if (index >= this.entries.size()) {
                break;
            }
            float x = this.gridX + (slot % this.cols) * (this.tileW + GAP_X);
            float y = this.gridY + (slot / this.cols) * (this.tileH + GAP_Y);
            if (y + this.tileH > this.gridY + this.gridH + 0.5f) {
                break;
            }
            Entry entry = this.entries.get(index);
            boolean hovered = ClientUi.hit(mouseX, mouseY, x, y, this.tileW, this.tileH);

            TileBox box = new TileBox();
            box.x = x;
            box.y = y;
            box.w = this.tileW;
            box.h = this.tileH;
            box.starX = x + this.tileW - 13f;
            box.starY = y + 2f;
            box.id = entry.id;
            box.folder = entry.folder;
            this.tiles.add(box);

            if (entry.folder) {
                this.canvas.roundRect(x, y, this.tileW, this.tileH, 0f,
                        hovered ? theme.colors.secondaryContainer : theme.colors.surfaceContainerHighest);
                this.canvas.icon("folder", x + this.tileW / 2f - 7f, y + this.tileH * 0.28f, 14f,
                        theme.colors.onSecondaryContainer);
                Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, entry.label,
                                Md3Type.LABEL_SMALL, this.tileW - 6f),
                        x + this.tileW / 2f, y + this.tileH - 14f, Md3Type.LABEL_SMALL,
                        theme.colors.onSurface);
                continue;
            }

            boolean selected = !this.previewId.isEmpty() && this.previewId.equals(entry.id);
            Md3Surfaces.card(this.canvas, theme, x, y, this.tileW, this.tileH,
                    Md3Surfaces.CardVariant.FILLED, 0f);
            if (selected) {
                this.canvas.strokeRoundRect(x, y, this.tileW, this.tileH, 0f, 1.5f,
                        theme.colors.primary);
            }

            boolean loaded = YsmBridge.isLoaded(entry.id);
            if (loaded) {
                this.requested.remove(entry.id);
            } else if (this.requested.add(entry.id)) {
                // 只排队一次：每帧重复 requestLoad 会让加载线程反复重载同一模型，
                // 表现就是模型一帧在、一帧没了
                YsmBridge.requestLoad(entry.id);
            }

            float labelTop = y + this.tileH - 13f;
            Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, entry.label,
                            Md3Type.LABEL_SMALL, this.tileW - 5f), x + this.tileW / 2f,
                    labelTop, Md3Type.LABEL_SMALL,
                    selected ? theme.colors.primary : theme.colors.onSurface);

            if (YsmBridge.isFavorite(entry.id)) {
                this.canvas.icon("star", box.starX, box.starY, 8f, theme.colors.tertiary);
            }
            if (!loaded) {
                Md3Text.centered(this.canvas, "...", x + this.tileW / 2f,
                        y + this.tileH / 2f - 8f, Md3Type.LABEL_LARGE,
                        Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.6f));
            }
        }
    }

    private void renderPreview(Md3Theme theme, int mouseX, int mouseY) {
        Md3Surfaces.card(this.canvas, theme, this.previewX, this.previewY, this.previewW,
                this.previewH, Md3Surfaces.CardVariant.OUTLINED, 0f);

        String id = this.previewId;
        if (id == null || id.isEmpty()) {
            Md3Text.centered(this.canvas, ClientLang.t("还没选模型", "No model"),
                    this.previewX + this.previewW / 2f, this.previewY + this.previewH / 2f,
                    Md3Type.LABEL_SMALL, theme.colors.onSurfaceVariant);
            return;
        }

        float infoH = Math.min(52f, this.previewH * 0.34f);
        float nameY = this.previewY + this.previewH - infoH;
        String name = YsmBridge.displayName(id);
        if (name == null || name.isEmpty()) {
            name = prettify(YsmBridge.leafName(id));
        }
        Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, name, Md3Type.LABEL_MEDIUM,
                        this.previewW - 12f), this.previewX + this.previewW / 2f, nameY + 3f,
                Md3Type.LABEL_MEDIUM, theme.colors.onSurface);

        String author = YsmBridge.author(id);
        if (author != null && !author.isEmpty()) {
            Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, author, Md3Type.LABEL_SMALL,
                            this.previewW - 12f), this.previewX + this.previewW / 2f, nameY + 18f,
                    Md3Type.LABEL_SMALL, Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.85f));
        }

        // 模型还没加载完：在预览区中间放 M3 形变加载动画，加载好就消失
        if (!YsmBridge.isLoaded(id)) {
            float areaH = this.previewH - infoH;
            float cx = this.previewX + this.previewW / 2f;
            float cy = this.previewY + areaH * 0.52f;
            float size = Math.max(18f, Math.min(30f, areaH * 0.28f));
            Md3Progress.morph(this.canvas, cx, cy, size, theme.colors.primary,
                    this.animTime);
            Md3Text.centered(this.canvas, ClientLang.t("加载中…", "Loading…"), cx,
                    cy + size * 0.72f + 10f, Md3Type.LABEL_SMALL,
                    Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.85f));
        }

        List<String> textures = YsmBridge.textureNames(id);
        if (textures.size() > 1) {
            float texY = nameY + infoH - 18f;
            boolean leftHot = ClientUi.hit(mouseX, mouseY, this.previewX + 4f, texY - 3f, 20f, 18f);
            boolean rightHot = ClientUi.hit(mouseX, mouseY, this.previewX + this.previewW - 24f,
                    texY - 3f, 20f, 18f);
            this.canvas.icon("arrow_back", this.previewX + 8f, texY + 2f, 8f,
                    leftHot ? theme.colors.primary : theme.colors.onSurfaceVariant);
            this.canvas.icon("arrow_forward", this.previewX + this.previewW - 20f, texY + 2f, 8f,
                    rightHot ? theme.colors.primary : theme.colors.onSurfaceVariant);
            String texName = textures.get(Math.abs(this.textureIndex) % textures.size());
            Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, prettify(texName),
                            Md3Type.LABEL_SMALL, this.previewW - 46f),
                    this.previewX + this.previewW / 2f, texY + 3f, Md3Type.LABEL_SMALL,
                    theme.colors.onSurfaceVariant);
        }
    }

    private void renderFooter(Md3Theme theme, int mouseX, int mouseY, boolean down, float dt) {
        this.btnPrev.enabled = this.page > 0;
        this.btnNext.enabled = this.page + 1 < pageCount();
        this.btnPrev.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.btnNext.render(this.canvas, theme, mouseX, mouseY, down, dt);

        String pageText = (this.page + 1) + " / " + pageCount();
        Md3Text.centered(this.canvas, pageText,
                this.gridX + this.prevW + 6f + 28f, this.footerY + this.footerH / 2f,
                Md3Type.LABEL_SMALL, theme.colors.onSurfaceVariant);

        String status = YsmBridge.isEnabled()
                ? YsmBridge.loadedCount() + " / " + YsmBridge.modelIds().size()
                : ClientLang.t("YSM 未启用", "YSM disabled");
        Md3Text.rightMiddle(this.canvas, status, this.previewX + this.previewW,
                this.footerY + this.footerH / 2f, Md3Type.LABEL_SMALL,
                Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.8f));
    }

    /* ------------------------------ 3D（带裁剪） ------------------------------ */

    private void renderAllModels(int mouseX, int mouseY, float tickDelta) {
        if (!YsmBridge.isEnabled()) {
            return;
        }
        for (TileBox tile : this.tiles) {
            if (tile.folder || !YsmBridge.isLoaded(tile.id)) {
                continue;
            }
            float labelH = 13f;
            float scale = Math.max(10f, Math.min(32f, tile.w * 0.56f));
            this.scissorRect(tile.x, tile.y, tile.w, tile.h - labelH);
            YsmBridge.renderPreview(tile.id, (int) (tile.x + tile.w / 2f),
                    (int) (tile.y + tile.h - labelH - 3f), scale, 180f, 0f, tickDelta);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
        this.renderPreviewModel(tickDelta);
        // 3D 画完再用裸 GL 补圆角：不能重开 canvas（会带出底色方块），
        // 这里自己设正交投影，只画四角的“方角底色 + 圆角扇形”

    }

    /** 用立即模式画四个圆角：外圈方角填对话框底色，内圈画 1/4 圆填卡片底色。 */
    private void glRoundCorners(int bg, int fg, float x, float y, float w, float h, float radius) {
        float r = Math.max(0f, Math.min(radius, Math.min(w, h) / 2f));
        if (r <= 0.5f) return;
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0, this.width, this.height, 0, -1000, 1000);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        for (int i = 0; i < 4; i++) {
            boolean right = (i & 1) == 1;
            boolean bottom = (i & 2) == 2;
            float cx = right ? x + w - r : x + r;
            float cy = bottom ? y + h - r : y + r;
            float sx = right ? x + w - r : x;
            float sy = bottom ? y + h - r : y;
            // 方角底色（盖住溢出的模型背景）
            this.glQuad(bg, sx, sy, r, r);
            // 1/4 圆，把圆角内侧还原成卡片底色
            GL11.glColor4f(((fg >> 16) & 255) / 255f, ((fg >> 8) & 255) / 255f,
                    (fg & 255) / 255f, ((fg >>> 24) & 255) / 255f);
            GL11.glBegin(GL11.GL_TRIANGLE_FAN);
            GL11.glVertex2f(cx, cy);
            for (int a = 0; a <= 8; a++) {
                double ang = Math.PI / 2 * a / 8;
                float px = right ? cx + (float) Math.cos(ang) * r : cx - (float) Math.cos(ang) * r;
                float py = bottom ? cy + (float) Math.sin(ang) * r : cy - (float) Math.sin(ang) * r;
                GL11.glVertex2f(px, py);
            }
            GL11.glEnd();
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
    }

    private void glQuad(int argb, float x, float y, float w, float h) {
        GL11.glColor4f(((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f,
                (argb & 255) / 255f, ((argb >>> 24) & 255) / 255f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x + w, y);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x, y + h);
        GL11.glEnd();
    }

    private void renderPreviewModel(float tickDelta) {
        String id = this.previewId;
        if (id == null || id.isEmpty() || !YsmBridge.isEnabled()
                || !YsmBridge.hasPlayer() || !YsmBridge.isLoaded(id)) {
            return;
        }
        float infoH = Math.min(52f, this.previewH * 0.34f);
        float areaH = this.previewH - infoH;
        float scale = Math.max(14f, Math.min(40f, areaH * 0.31f));
        // 预览框也硬裁到框内：模型自带的底板/背景不能画到框外
        this.scissorRect(this.previewX, this.previewY, this.previewW, areaH);
        YsmBridge.renderPreview(id, (int) (this.previewX + this.previewW / 2f),
                (int) (this.previewY + areaH * 0.90f), scale,
                this.previewYaw, this.previewPitch, tickDelta);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    /** 把 3D 限死在矩形里，换算与 Md3Canvas 的 clip 一致。 */
    private void scissorRect(float x, float y, float w, float h) {
        float s = this.canvas.uiScale;
        float sx = this.width / 2f + (x - this.width / 2f) * s;
        float sy = this.height / 2f + (y - this.height / 2f) * s;
        float ps = this.canvas.pixelScale;
        int px = (int) Math.floor(sx * ps);
        int py = (int) Math.floor(Display.getHeight() - (sy + h * s) * ps);
        int pw = (int) Math.ceil(w * s * ps);
        int ph = (int) Math.ceil(h * s * ps);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(px, py, Math.max(0, pw), Math.max(0, ph));
    }

    /* ------------------------------ 交互 ------------------------------ */

    private void handleWidgetClicks() {
        boolean searchClicked = this.search.consumeClick();
        if (searchClicked) {
            this.searchFocused = true;
        }
        if (this.chipStar.consumeClick()) {
            this.tab = TAB_FAVORITE;
            this.page = 0;
            this.searchFocused = false;
            this.rebuildEntries();
            ClientUi.click();
        }
        if (this.chipAll.consumeClick()) {
            this.tab = TAB_ALL;
            this.page = 0;
            this.searchFocused = false;
            this.rebuildEntries();
            ClientUi.click();
        }
        if (this.btnUp.visible && this.btnUp.consumeClick()) {
            navigateUp();
            ClientUi.click();
        }
        if (this.btnAnim.consumeClick()) {
            ClientUi.click();
            // 额外动作交回 YSM 原版轮盘，不再用自建列表页
            YsmBridge.openRoulette();
        }
        if (this.btnInfo.consumeClick()) {
            ClientUi.click();
            this.pendingDetail = YsmDetailScreen.MODE_INFO;
        }
        if (this.btnSettings.consumeClick()) {
            ClientUi.click();
            this.pendingDetail = YsmDetailScreen.MODE_SETTINGS;
        }
        if (this.btnReload.consumeClick()) {
            ClientUi.click();
            YsmBridge.reload();
            this.rebuildEntries();
            this.page = 0;
        }
        if (this.btnClose.consumeClick()) {
            ClientUi.click();
            this.close();
            return;
        }
        if (this.btnPrev.consumeClick() && this.page > 0) {
            this.page--;
            ClientUi.click();
        }
        if (this.btnNext.consumeClick() && this.page + 1 < pageCount()) {
            this.page++;
            ClientUi.click();
        }
        if (this.pendingDetail >= 0) {
            int mode = this.pendingDetail;
            this.pendingDetail = -1;
            openDetail(mode);
        }
    }

    private void openDetail(int mode) {
        String target = this.previewId;
        if (target == null || target.isEmpty()) {
            target = firstVisibleId();
        }
        if (target == null || target.isEmpty()) {
            return;
        }
        if (this.client != null) {
            this.client.setScreen(new YsmDetailScreen(this, mode, target));
        }
    }

    private String firstVisibleId() {
        for (TileBox tile : this.tiles) {
            if (!tile.folder) {
                return tile.id;
            }
        }
        return "";
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button == 1 && !this.path.isEmpty()
                && ClientUi.hit(mouseX, mouseY, this.gridX, this.gridY, this.gridW, this.gridH)) {
            navigateUp();
            return;
        }
        if (button != 0) {
            return;
        }
        // 搜索框直接按命中处理，不依赖 Md3TextField.consumeClick() 的按下状态
        if (ClientUi.hit(mouseX, mouseY, this.searchX, this.headerY, this.searchW, this.headerH)) {
            this.searchFocused = true;
            this.search.focused = true;
            return;
        }
        this.searchFocused = false;
        this.search.focused = false;

        String id = this.previewId;
        if (id != null && !id.isEmpty()) {
            List<String> textures = YsmBridge.textureNames(id);
            if (textures.size() > 1) {
                float infoH = Math.min(52f, this.previewH * 0.34f);
                float texY = this.previewY + this.previewH - infoH + infoH - 18f;
                if (ClientUi.hit(mouseX, mouseY, this.previewX + 4f, texY - 3f, 20f, 18f)) {
                    this.textureIndex = (this.textureIndex - 1 + textures.size()) % textures.size();
                    applyTexture(textures);
                    ClientUi.click();
                    return;
                }
                if (ClientUi.hit(mouseX, mouseY, this.previewX + this.previewW - 24f,
                        texY - 3f, 20f, 18f)) {
                    this.textureIndex = (this.textureIndex + 1) % textures.size();
                    applyTexture(textures);
                    ClientUi.click();
                    return;
                }
                if (ClientUi.hit(mouseX, mouseY, this.previewX + 24f, texY - 3f,
                        this.previewW - 48f, 18f)) {
                    ClientUi.click();
                    openDetail(YsmDetailScreen.MODE_TEXTURE);
                    return;
                }
            }
        }

        for (TileBox tile : this.tiles) {
            if (!ClientUi.hit(mouseX, mouseY, tile.x, tile.y, tile.w, tile.h)) {
                continue;
            }
            if (tile.folder) {
                this.path = tile.id;
                this.page = 0;
                this.rebuildEntries();
                ClientUi.click();
                return;
            }
            if (ClientUi.hit(mouseX, mouseY, tile.starX - 2f, tile.starY - 2f, 12f, 12f)) {
                YsmBridge.toggleFavorite(tile.id);
                this.rebuildEntries();
                ClientUi.click();
                return;
            }
            if (YsmBridge.apply(tile.id, null)) {
                this.previewId = tile.id;
                this.textureIndex = 0;
                this.previewYaw = 180f;
                this.previewPitch = 0f;
                ClientUi.click();
            }
            return;
        }

        if (ClientUi.hit(mouseX, mouseY, this.previewX, this.previewY, this.previewW, this.previewH)) {
            this.previewDragging = true;
            this.previewLastX = mouseX;
            this.previewLastY = mouseY;
        }
    }

    private void applyTexture(List<String> textures) {
        if (this.previewId == null || this.previewId.isEmpty() || textures.isEmpty()) {
            return;
        }
        YsmBridge.apply(this.previewId, textures.get(Math.abs(this.textureIndex) % textures.size()));
    }

    private void navigateUp() {
        int slash = this.path.lastIndexOf('/');
        this.path = slash < 0 ? "" : this.path.substring(0, slash);
        this.page = 0;
        this.rebuildEntries();
    }

    @Override
    protected void mouseDragged(int mouseX, int mouseY, int button, long mouseLastClicked) {
        if (!this.previewDragging || button != 0) {
            return;
        }
        this.previewYaw += (mouseX - this.previewLastX) * 3.0f;
        this.previewPitch = Math.max(-40f, Math.min(40f,
                this.previewPitch - (mouseY - this.previewLastY) * 2.0f));
        this.previewLastX = mouseX;
        this.previewLastY = mouseY;
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        this.previewDragging = false;
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void handleMouse() {
        int wheel = Mouse.getEventDWheel();
        if (this.searchFocused) {
            super.handleMouse();
            return;
        }
        if (wheel > 0 && this.page > 0) {
            this.page--;
        } else if (wheel < 0 && this.page + 1 < pageCount()) {
            this.page++;
        }
        super.handleMouse();
    }

    @Override
    protected void keyPressed(char ch, int code) {
        if (code == 1) {
            if (this.searchFocused) {
                this.searchFocused = false;
                return;
            }
            this.close();
            return;
        }
        if (this.searchFocused) {
            if (code == 14) {
                this.search.backspace();
            } else if (ch >= 32 && ch != 127) {
                this.search.typeChar(ch);
            }
            this.query = this.search.text;
            this.page = 0;
            this.rebuildEntries();
            return;
        }
        super.keyPressed(ch, code);
    }

    @Override
    public void removed() {
        YsmBridge.trimCache();
        YsmBridge.resetPreview();
        Keyboard.enableRepeatEvents(false);
        super.removed();
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    /* ------------------------------ 结构 ------------------------------ */

    private static final class Entry {
        String id;
        String label;
        boolean folder;
    }

    private static final class TileBox {
        float x;
        float y;
        float w;
        float h;
        float starX;
        float starY;
        String id;
        boolean folder;
    }
}
