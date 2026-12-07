package net.amethystcos;

import java.util.ArrayList;
import java.util.List;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Button;
import net.client.ui.md3.widget.Md3IconButton;
import net.client.ui.md3.widget.Md3ListItem;
import net.client.ui.md3.widget.Md3Surfaces;
import net.client.ui.md3.widget.Md3Switch;
import net.client.ui.md3.widget.Md3Text;
import net.client.ui.md3.widget.Md3TextField;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * YSM 面板的二级页：模型信息 / 贴图 / YSM 设置 / 额外动作。
 *
 * <p>整页就是一张 M3 对话框 + 一组 {@link Md3ListItem}；开关用 {@link Md3Switch}，
 * 数字用 {@link Md3TextField}，返回/关闭用 {@link Md3IconButton}，
 * 下面那个「返回模型面板」用 {@link Md3Button}。不再自绘按钮。
 */
public class YsmDetailScreen extends Screen {

    public static final int MODE_INFO = 0;
    public static final int MODE_TEXTURE = 1;
    public static final int MODE_SETTINGS = 2;
    public static final int MODE_ANIMATIONS = 3;

    private final Screen parent;
    private final Md3Canvas canvas = new Md3Canvas();
    private int mode;
    private String modelId = "";

    private final Md3IconButton btnBack = new Md3IconButton();
    private final Md3IconButton btnClose = new Md3IconButton();
    private final Md3Button btnDone = new Md3Button(Md3Button.Variant.TONAL, "");

    private float cardX;
    private float cardY;
    private float cardW;
    private float cardH;

    private float headerY;
    private float headerH = 30f;
    private float listX;
    private float listY;
    private float listW;
    private float listH;
    private float rowH = 30f;
    private float scroll;
    private boolean dragActive;
    private int dragLastY;

    /** 0=无，1=缓存上限，2=单批，3=线程。 */
    private int inputField;
    private boolean inputOpen;
    private String inputText = "";
    private float inputX;
    private float inputY;
    private float inputW;
    private float inputH;
    private final Md3TextField inputBox = new Md3TextField();
    private final Md3Button inputCancel = new Md3Button(Md3Button.Variant.TEXT, "");
    private final Md3Button inputOk = new Md3Button(Md3Button.Variant.FILLED, "");

    private final List<Row> rows = new ArrayList<Row>();

    public YsmDetailScreen(Screen parent, int mode, String modelId) {
        this.parent = parent;
        this.mode = mode;
        this.modelId = modelId == null ? "" : modelId;
    }

    @Override
    public void init() {
        Keyboard.enableRepeatEvents(true);
        this.inputBox.variant = Md3TextField.Variant.OUTLINED;
        this.inputBox.maxLength = 6;
        this.inputBox.label = "";
        this.inputBox.supporting = "";
        this.inputOk.label = ClientLang.t("确定", "OK");
        this.inputCancel.label = ClientLang.t("取消", "Cancel");

        this.cardW = Math.min(400f, this.width - 16f);
        this.cardH = Math.min(300f, this.height - 16f);
        this.cardX = (this.width - this.cardW) / 2f;
        this.cardY = (this.height - this.cardH) / 2f;

        this.headerY = this.cardY + 8f;
        this.btnBack.variant = Md3IconButton.Variant.STANDARD;
        this.btnBack.icon = "arrow_back";
        this.btnBack.setBounds(this.cardX + 10f, this.headerY, 26f, 26f);
        this.btnClose.variant = Md3IconButton.Variant.STANDARD;
        this.btnClose.icon = "close";
        this.btnClose.setBounds(this.cardX + this.cardW - 36f, this.headerY, 26f, 26f);

        this.listX = this.cardX + 10f;
        this.listY = this.headerY + this.headerH + 16f;
        this.listW = this.cardW - 20f;
        // 底部按钮占一条，列表只在它上面滚，免得最后一行压到按钮/溢出对话框
        this.listH = this.cardY + this.cardH - 12f - 30f - this.listY;
        this.btnDone.label = ClientLang.t("返回模型面板", "Back to models");
        this.btnDone.setBounds(this.listX, this.cardY + this.cardH - 12f - 26f, this.listW, 26f);

        this.buildRows();
    }

    /* ------------------------------ 行数据 ------------------------------ */

    private void buildRows() {
        this.rows.clear();
        this.scroll = 0f;
        switch (this.mode) {
            case MODE_INFO:
                infoRows();
                break;
            case MODE_TEXTURE:
                textureRows();
                break;
            case MODE_SETTINGS:
                settingRows();
                break;
            default:
                animationRows();
                break;
        }
    }

    private void infoRows() {
        String name = YsmBridge.displayName(this.modelId);
        if (name == null || name.isEmpty()) {
            name = YsmBridge.leafName(this.modelId);
        }
        addInfo(ClientLang.t("名称", "Name"), name);
        addInfo(ClientLang.t("模型 ID", "Model ID"), this.modelId);
        addInfo(ClientLang.t("作者", "Author"), YsmBridge.author(this.modelId));
        String folder = YsmBridge.folderName(this.modelId);
        if (folder == null || folder.isEmpty()) {
            folder = ClientLang.t("根目录", "root");
        }
        addInfo(ClientLang.t("文件夹", "Folder"), folder);
        addInfo(ClientLang.t("贴图", "Textures"),
                String.valueOf(YsmBridge.textureNames(this.modelId).size()));
        addInfo(ClientLang.t("状态", "Status"), YsmBridge.isLoaded(this.modelId)
                ? ClientLang.t("已载入", "Loaded") : ClientLang.t("未载入", "Not loaded"));
        addAction(ClientLang.t("应用这个模型", "Use this model"), "check", "apply");
        addAction(YsmBridge.isFavorite(this.modelId)
                        ? ClientLang.t("取消收藏", "Remove from starred")
                        : ClientLang.t("加入收藏", "Add to starred"),
                "star", "favorite");
        addAction(ClientLang.t("选择贴图", "Choose texture"), "chevron_right", "texture");
    }

    private void textureRows() {
        List<String> textures = YsmBridge.textureNames(this.modelId);
        String current = YsmBridge.selectedTexture(this.modelId);
        if (textures.isEmpty()) {
            addInfo(ClientLang.t("这个模型没有可选贴图", "No textures for this model"), "");
            return;
        }
        String def = YsmBridge.defaultTexture(this.modelId);
        List<String> ordered = new ArrayList<String>();
        for (String tex : textures) {
            if (!tex.equals(def)) {
                ordered.add(tex);
            }
        }
        if (!def.isEmpty()) {
            ordered.add(0, def);
        }
        for (String tex : ordered) {
            Row row = new Row();
            row.label = prettify(tex);
            row.role = ROLE_ITEM;
            row.value = tex;
            row.selected = tex.equals(current);
            row.supporting = tex.equals(def) ? ClientLang.t("默认贴图", "Default texture") : null;
            row.trailingIcon = tex.equals(current) ? "check" : null;
            row.item = new Md3ListItem();
            this.rows.add(row);
        }
    }

    private static final int ROLE_INFO = 0;
    private static final int ROLE_ITEM = 1;
    private static final int ROLE_SWITCH = 2;
    private static final int ROLE_NUMBER = 3;

    private static String flagLabel(String key) {
        if ("enabled".equals(key)) return ClientLang.t("启用 YSM 模型", "YSM models");
        if ("disable_self_model".equals(key)) return ClientLang.t("隐藏自己的模型", "Hide my model");
        if ("disable_other_model".equals(key)) return ClientLang.t("隐藏其他玩家模型", "Hide other players");
        if ("disable_self_hands".equals(key)) return ClientLang.t("隐藏第一人称手臂", "Hide first-person arms");
        if ("disable_player_render".equals(key)) return ClientLang.t("关闭玩家模型渲染", "No player rendering");
        if ("disable_projectile_model".equals(key)) return ClientLang.t("关闭投掷物模型", "No projectile models");
        if ("disable_vehicle_model".equals(key)) return ClientLang.t("关闭载具模型", "No vehicle models");
        if ("disable_external_fp_anim".equals(key)) return ClientLang.t("关闭外部第一人称动画", "No external FP animations");
        if ("disable_loading_state_screen".equals(key)) return ClientLang.t("关闭加载状态提示", "Hide loading status");
        if ("hurt_tint_enabled".equals(key)) return ClientLang.t("受击染血效果", "Hurt tint");
        if ("use_compatibility_renderer".equals(key)) return ClientLang.t("兼容渲染模式", "Compatibility renderer");
        return key;
    }

    private void settingRows() {
        // 所有 YSM 设置都收在这一页里，客户端设置里只留「打开模型面板」的入口
        for (String key : YsmBridge.flagKeys()) {
            Row row = new Row();
            row.label = flagLabel(key);
            row.role = ROLE_SWITCH;
            row.value = key;
            row.switcher = new Md3Switch();
            row.item = new Md3ListItem();
            row.item.interactive = false;
            this.rows.add(row);
        }

        Row position = new Row();
        position.label = ClientLang.t("加载状态位置", "Loading status position");
        position.role = ROLE_ITEM;
        position.trailingText = YsmBridge.loadingPosition();
        position.trailingIcon = "chevron_right";
        position.action = "position";
        position.item = new Md3ListItem();
        this.rows.add(position);

        this.addNumber(ClientLang.t("缓存上限（模型个数，0=不限）", "Cache limit (models, 0 = no limit)"), 1);
        this.addNumber(ClientLang.t("单批加载数（模型个数，0=不限）", "Load batch (models, 0 = no limit)"), 2);
        this.addNumber(ClientLang.t("加载线程（线程数）", "Load threads"), 3);

        this.addAction(ClientLang.t("打开模型文件夹", "Open model folder"), "folder_open", "open");
        this.addAction(ClientLang.t("重新扫描模型目录", "Rescan model folder"), "refresh", "reload");
        this.addAction(ClientLang.t("回收未使用的模型", "Free unused models"), "delete", "trim");
        this.addAction(ClientLang.t("卸下当前模型", "Unequip model"), "close", "unequip");
    }

    private void animationRows() {
        List<String> animations = YsmBridge.extraAnimations();
        if (animations.isEmpty()) {
            addInfo(YsmBridge.hasPlayer()
                            ? ClientLang.t("当前模型没有额外动作", "This model has no extra actions")
                            : ClientLang.t("进世界后才会列出动作", "Enter a world to list actions"),
                    "");
            return;
        }
        for (String name : animations) {
            Row row = new Row();
            row.label = prettify(name);
            row.role = ROLE_ITEM;
            row.value = name;
            row.trailingIcon = "play_arrow";
            row.action = "play";
            row.item = new Md3ListItem();
            this.rows.add(row);
        }
    }

    private void addInfo(String label, String value) {
        Row row = new Row();
        row.label = label;
        row.role = ROLE_INFO;
        row.trailingText = value == null ? "" : value;
        row.item = new Md3ListItem();
        row.item.interactive = false;
        this.rows.add(row);
    }

    private void addAction(String label, String icon, String action) {
        Row row = new Row();
        row.label = label;
        row.role = ROLE_ITEM;
        row.leadingIcon = icon;
        row.action = action;
        row.item = new Md3ListItem();
        this.rows.add(row);
    }

    private void addNumber(String label, int field) {
        Row row = new Row();
        row.label = label;
        row.role = ROLE_NUMBER;
        row.field = field;
        row.item = new Md3ListItem();
        row.item.interactive = true;
        this.rows.add(row);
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

    /* ------------------------------ 渲染 ------------------------------ */

    @Override
    public void render(int mouseX, int mouseY, float tickDelta) {
        super.render(mouseX, mouseY, tickDelta);
        Md3Theme theme = ClientTheme.get();
        ClientUi.panoramaLayer(this.width, this.height);
        this.canvas.begin(this.width, this.height);
        ClientUi.backdrop(this.canvas, theme, this.width, this.height,
                this.client != null && this.client.world != null);
        this.canvas.fill(0f, 0f, this.width, this.height, Md3Colors.alpha(theme.colors.scrim, 0.5f));

        Md3Surfaces.dialog(this.canvas, theme, this.cardX, this.cardY, this.cardW, this.cardH);

        boolean down = Mouse.isButtonDown(0);
        // 输入窗口是模态的：底层控件用屏幕外的坐标渲染，避免点击穿透。
        int mx = this.inputOpen ? -10000 : mouseX;
        int my = this.inputOpen ? -10000 : mouseY;
        this.renderHeader(theme, mx, my, down, tickDelta);
        this.renderList(theme, mx, my, down, 0.05f);
        this.btnDone.render(this.canvas, theme, mx, my, down, tickDelta);
        if (this.inputOpen) {
            this.renderInput(theme, mouseX, mouseY, down, tickDelta);
        }

        this.canvas.end();
        if (!this.inputOpen) {
            this.handleClicks();
        }
    }

    private void renderHeader(Md3Theme theme, int mouseX, int mouseY, boolean down, float dt) {
        this.btnBack.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.btnClose.render(this.canvas, theme, mouseX, mouseY, down, dt);

        String title = this.mode == MODE_INFO ? ClientLang.t("模型信息", "Model info")
                : this.mode == MODE_TEXTURE ? ClientLang.t("贴图", "Textures")
                : this.mode == MODE_SETTINGS ? ClientLang.t("YSM 设置", "YSM settings")
                : ClientLang.t("额外动作", "Extra actions");
        this.canvas.text(title, this.cardX + 46f,
                Md3Text.topForCenter(this.headerY + this.headerH / 2f - 2f, Md3Type.TITLE_SMALL),
                Md3Type.TITLE_SMALL, theme.colors.onSurface);
        if (this.mode != MODE_SETTINGS && !this.modelId.isEmpty()) {
            String sub = YsmBridge.displayName(this.modelId);
            if (sub == null || sub.isEmpty()) {
                sub = YsmBridge.leafName(this.modelId);
            }
            this.canvas.text(ClientUi.fit(this.canvas, sub, Md3Type.LABEL_SMALL,
                            this.cardW - 100f), this.cardX + 46f, this.headerY + 18f,
                    Md3Type.LABEL_SMALL, Md3Colors.alpha(theme.colors.onSurfaceVariant, 0.85f));
        }
    }

    private void renderList(Md3Theme theme, int mouseX, int mouseY, boolean down, float dt) {
        // 滚出可视区的行必须被裁掉，否则会画到对话框底边甚至外面
        this.canvas.pushClip(this.listX - 2f, this.listY - 2f,
                this.listW + 4f, this.listH + 4f);
        float y = this.listY - this.scroll;
        for (Row row : this.rows) {
            float h = this.rowH;
            boolean visible = y + h > this.listY - 1f && y < this.listY + this.listH + 1f;
            row.y = y;
            row.h = h;
            if (visible) {
                boolean interactive = row.role != ROLE_INFO;
                Md3ListItem item = row.item;
                item.headline = row.label;
                item.supporting = row.supporting;
                item.leadingIcon = row.leadingIcon;
                item.trailingIcon = row.trailingIcon;
                item.trailingText = row.trailingText;
                item.selected = row.selected;
                item.interactive = interactive;
                item.setBounds(this.listX, y, this.listW, h);
                if (row.role == ROLE_SWITCH) {
                    item.trailingIcon = null;
                } else if (row.role == ROLE_NUMBER) {
                    item.trailingText = numberDisplay(row.field);
                }
                item.render(this.canvas, theme, mouseX, mouseY, down, dt);

                if (row.role == ROLE_SWITCH) {
                    Md3Switch sw = row.switcher;
                    sw.setBounds(this.listX + this.listW - 50f, y + h / 2f - 9f, 40f, 18f);
                    sw.checked = YsmBridge.flagGet(row.value);
                    sw.render(this.canvas, theme, mouseX, mouseY, down, dt);
                }
            }
            y += h + 2f;
        }
        this.canvas.popClip();
    }

    /* ------------------------------ 交互 ------------------------------ */

    private void handleClicks() {
        if (this.btnBack.consumeClick() || this.btnClose.consumeClick()
                || this.btnDone.consumeClick()) {
            this.close();
        }
    }

    private void onItem(Row row) {
        ClientUi.click();
        if ("position".equals(row.action)) {
            YsmBridge.cycleLoadingPosition();
            this.buildRows();
            return;
        }
        if ("open".equals(row.action)) {
            YsmBridge.openModelFolder();
            return;
        }
        if ("reload".equals(row.action)) {
            YsmBridge.reload();
            return;
        }
        if ("trim".equals(row.action)) {
            YsmBridge.trimCache();
            return;
        }
        if ("unequip".equals(row.action)) {
            YsmBridge.clear();
            return;
        }
        if ("apply".equals(row.action)) {
            YsmBridge.apply(this.modelId, null);
            return;
        }
        if ("favorite".equals(row.action)) {
            YsmBridge.toggleFavorite(this.modelId);
            this.buildRows();
            return;
        }
        if ("texture".equals(row.action)) {
            this.mode = MODE_TEXTURE;
            this.buildRows();
            this.init();
            return;
        }
        if ("play".equals(row.action)) {
            YsmBridge.playExtraAnimation(row.value);
            return;
        }
        // 贴图列表：点一行直接套上
        if (this.mode == MODE_TEXTURE && row.value != null) {
            YsmBridge.apply(this.modelId, row.value);
            this.buildRows();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return;
        }
        if (this.inputOpen) {
            if (ClientUi.hit(mouseX, mouseY, this.inputOk.x, this.inputOk.y, this.inputOk.w, this.inputOk.h)) {
                commitInput();
            } else if (ClientUi.hit(mouseX, mouseY, this.inputCancel.x, this.inputCancel.y,
                    this.inputCancel.w, this.inputCancel.h)) {
                cancelInput();
            } else if (!ClientUi.hit(mouseX, mouseY, this.inputX, this.inputY, this.inputW, this.inputH)) {
                // 点遮罩关闭：等同取消，不写回。
                cancelInput();
            }
            return;
        }
        if (ClientUi.hit(mouseX, mouseY, this.listX, this.listY, this.listW, this.listH)) {
            for (Row row : this.rows) {
                if (row.h <= 0f) continue;
                if (mouseY < row.y || mouseY > row.y + row.h) continue;
                if (row.role == ROLE_NUMBER) {
                    openInput(row.field);
                    return;
                }
                if (row.role == ROLE_SWITCH) {
                    YsmBridge.flagSet(row.value, !YsmBridge.flagGet(row.value));
                    ClientUi.click();
                    return;
                }
                if (row.role == ROLE_INFO || row.role == ROLE_ITEM) {
                    if (row.action != null) {
                        this.onItem(row);
                    }
                    return;
                }
            }
            this.dragActive = true;
            this.dragLastY = mouseY;
            return;
        }
    }

    @Override
    protected void mouseDragged(int mouseX, int mouseY, int button, long mouseLastClicked) {
        if (button != 0 || this.inputOpen) {
            return;
        }
        if (!this.dragActive) return;
        float delta = this.dragLastY - mouseY;
        float content = this.rows.size() * (this.rowH + 2f);
        float max = Math.max(0f, content - this.listH);
        this.scroll = Math.max(0f, Math.min(max, this.scroll + delta));
        this.dragLastY = mouseY;
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        this.dragActive = false;
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void handleMouse() {
        if (this.inputOpen) {
            super.handleMouse();
            return;
        }
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            float content = this.rows.size() * (this.rowH + 2f);
            float max = Math.max(0f, content - this.listH);
            this.scroll = Math.max(0f, Math.min(max, this.scroll - wheel / 120f * 16f));
        }
        super.handleMouse();
    }

    @Override
    protected void keyPressed(char ch, int code) {
        if (this.inputOpen) {
            if (code == 1) {
                cancelInput();
                return;
            }
            if (code == 28) {
                commitInput();
                return;
            }
            if (code == 14) {
                if (!this.inputText.isEmpty()) {
                    this.inputText = this.inputText.substring(0, this.inputText.length() - 1);
                }
                return;
            }
            if (ch >= '0' && ch <= '9' && this.inputText.length() < 6) {
                this.inputText += ch;
            }
            return;
        }
        if (code == 1) {
            this.close();
            return;
        }
        super.keyPressed(ch, code);
    }

    /** 点数字行时打开模态输入窗口；窗口里的“确定”才写回 YSM 配置。 */
    private void openInput(int field) {
        this.inputField = field;
        this.inputText = String.valueOf(rawNumber(field));
        this.inputBox.text = this.inputText;
        this.inputBox.label = inputUnitLabel(field);
        this.inputOpen = true;
        this.dragActive = false;
        this.layoutInput();
        ClientUi.click();
    }

    private void commitInput() {
        int value = 0;
        try {
            value = this.inputText.isEmpty() ? 0 : Integer.parseInt(this.inputText);
        } catch (NumberFormatException ignored) {
            value = 0;
        }
        if (this.inputField == 1) {
            value = Math.max(0, Math.min(9999, value));
            YsmBridge.setCacheLimit(value);
        } else if (this.inputField == 2) {
            value = Math.max(0, Math.min(9999, value));
            YsmBridge.setLoadBatch(value);
        } else {
            value = Math.max(1, Math.min(64, value));
            YsmBridge.setLoadThreads(value);
        }
        this.inputOpen = false;
    }

    private void cancelInput() {
        this.inputOpen = false;
    }

    private void layoutInput() {
        this.inputW = Math.min(320f, this.width - 24f);
        this.inputH = 200f;
        this.inputX = (this.width - this.inputW) / 2f;
        this.inputY = (this.height - this.inputH) / 2f;
        this.inputBox.setBounds(this.inputX + 24f, this.inputY + 54f, this.inputW - 48f, 52f);
        float bw = 76f;
        float by = this.inputY + this.inputH - 48f;
        this.inputOk.setBounds(this.inputX + this.inputW - 24f - bw, by, bw, 32f);
        this.inputCancel.setBounds(this.inputOk.x - 8f - bw, by, bw, 32f);
    }

    private String inputTitle(int field) {
        if (field == 1) return ClientLang.t("缓存上限", "Cache limit");
        if (field == 2) return ClientLang.t("单批加载数", "Load batch");
        return ClientLang.t("加载线程", "Load threads");
    }

    private String inputUnitLabel(int field) {
        if (field == 3) return ClientLang.t("线程数（至少 1）", "Threads (min 1)");
        return ClientLang.t("模型个数（0 = 不限）", "Model count (0 = no limit)");
    }

    private String inputHint(int field) {
        if (field == 1) {
            return ClientLang.t("单位：个模型。0 = 不限制缓存数量，不是内存大小。",
                    "Unit: models. 0 = unlimited; this is not memory size.");
        }
        if (field == 2) {
            return ClientLang.t("单位：个模型。0 = 不限制每批数量。",
                    "Unit: models per batch. 0 = no limit.");
        }
        return ClientLang.t("单位：线程。至少 1，最多 64。",
                "Unit: threads. At least 1, at most 64.");
    }

    private static int rawNumber(int field) {
        if (field == 1) return Math.max(0, YsmBridge.cacheLimit());
        if (field == 2) return Math.max(0, YsmBridge.loadBatch());
        return Math.max(1, YsmBridge.loadThreads());
    }

    private String numberDisplay(int field) {
        int value = rawNumber(field);
        if (field == 3) {
            return String.valueOf(value);
        }
        if (value <= 0) {
            return ClientLang.t("不限", "No limit");
        }
        return value + ClientLang.t(" 个模型", " models");
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
        super.removed();
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    private void close() {
        if (this.inputOpen) {
            cancelInput();
        }
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private void renderInput(Md3Theme theme, int mouseX, int mouseY, boolean down, float dt) {
        this.canvas.fill(0f, 0f, this.width, this.height, Md3Colors.alpha(theme.colors.scrim, 0.62f));
        Md3Surfaces.dialog(this.canvas, theme, this.inputX, this.inputY, this.inputW, this.inputH);
        this.canvas.text(inputTitle(this.inputField), this.inputX + 24f,
                Md3Text.topForCenter(this.inputY + 30f, Md3Type.TITLE_SMALL),
                Md3Type.TITLE_SMALL, theme.colors.onSurface);
        this.inputBox.text = this.inputText;
        this.inputBox.surface = theme.colors.surfaceContainerHigh;
        this.inputBox.focused = true;
        this.inputBox.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.canvas.text(ClientUi.fit(this.canvas, inputHint(this.inputField), Md3Type.BODY_SMALL,
                        this.inputW - 48f), this.inputX + 24f, this.inputY + 120f,
                Md3Type.BODY_SMALL, theme.colors.onSurfaceVariant);
        this.inputCancel.render(this.canvas, theme, mouseX, mouseY, down, dt);
        this.inputOk.render(this.canvas, theme, mouseX, mouseY, down, dt);
    }

    /* ------------------------------ 结构 ------------------------------ */

    private static final class Row {
        String label;
        String supporting;
        String trailingText;
        String leadingIcon;
        String trailingIcon;
        String value;
        String action;
        boolean selected;
        int role;
        int field;
        float y;
        float h;
        Md3ListItem item;
        Md3Switch switcher;
    }
}
