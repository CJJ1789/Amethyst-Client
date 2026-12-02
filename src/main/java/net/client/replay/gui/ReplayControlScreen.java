package net.client.replay.gui;

import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Text;
import net.client.replay.ReplayClient;
import net.client.replay.config.ReplayConfig;
import net.client.replay.record.RecordingManager;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.UiScale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * 游戏内“回放”页：查看录制状态、改录制/停止热键、直接开始或结束录制。
 * 从客户端设置的回放标签进入；主菜单下同一个标签会直接打开回放控制台。
 *
 * <p>1.0.3_x：面板换成和设置页同一套 M3 面板/卡片，热键行与按钮走 36/34 的控件高度，
 * 按键行、按钮的命中区域和绘制区域共用同一组常量，避免再出现“看得见点不着”。</p>
 */
public class ReplayControlScreen extends Screen {
    private static final int RECORD_KEY = 1;
    private static final int STOP_KEY = 2;
    private static final float PAD = 16f;
    private static final float KEY_ROW_H = 36f;
    private static final float BUTTON_H = 34f;
    private static final float SWITCH_GAP = 8f;

    private final Md3Canvas canvas = new Md3Canvas();
    private final Screen parent;
    private int capture;          // 0 无，1 录制键，2 停止键
    private String message = "";
    private long messageUntil;
    private long messageStart;
    private float mouseX;
    private float mouseY;
    private boolean mouseDown;

    private float panelX;
    private float panelY;
    private float panelW;
    private float panelH;
    private float key1Y;
    private float key2Y;
    private float buttonY;
    private float statusY;

    public ReplayControlScreen(Screen parent) {
        this.parent = parent;
    }

    @Override
    public void init() {
        this.panelW = Math.min(380f, this.width - 24f);
        this.panelH = Math.min(300f, this.height - 24f);
        this.panelX = (this.width - this.panelW) / 2f;
        this.panelY = (this.height - this.panelH) / 2f;
        this.key1Y = this.panelY + 84f;
        this.key2Y = this.key1Y + KEY_ROW_H + SWITCH_GAP;
        this.buttonY = this.key2Y + KEY_ROW_H + 16f;
        this.statusY = this.buttonY + BUTTON_H + 14f;
    }

    private RecordingManager recording() {
        return ReplayClient.getRecordingManager();
    }

    private static String keyName(int code) {
        if (code < 0) return "未设置";
        String name = Keyboard.getKeyName(code);
        return name == null || name.isEmpty() ? ("键码 " + code) : name;
    }

    private void say(String text) {
        this.message = text;
        this.messageStart = System.currentTimeMillis();
        this.messageUntil = this.messageStart + 2600L;
    }

    @Override
    public void render(int mx, int my, float tickDelta) {
       mx = UiScale.mouseX(mx, this.width);
       my = UiScale.mouseY(my, this.height);
        this.mouseX = mx;
        this.mouseY = my;
        ReplayUi.pointer(mx, my, this.mouseDown);
        Md3Theme t = ClientTheme.get();
        this.canvas.begin(this.width, this.height);
        ClientUi.backdrop(this.canvas, t, this.width, this.height, true);

        ReplayUi.panel(this.canvas, t, this.panelX, this.panelY, this.panelW, this.panelH);

        float x = this.panelX + PAD;
        float w = this.panelW - PAD * 2f;
        float y = this.panelY + PAD;

        this.canvas.roundRect(x, y, 28f, 28f, 9f, t.colors.primaryContainer);
        this.canvas.icon("schedule", x + 5f, y + 5f, 18f, t.colors.onPrimaryContainer);
        Md3Text.leftMiddle(this.canvas, "回放", x + 38f, y + 14f,
                Md3Type.TITLE_MEDIUM, t.colors.onSurface);
        boolean active = this.recording() != null && this.recording().isActive();
        ClientUi.tag(this.canvas, t, active ? "录制中" : "空闲", x + 38f + this.canvas.textWidth("回放", Md3Type.TITLE_MEDIUM) + 12f,
                y + 14f);

        Md3Text.leftMiddle(this.canvas, "点一下热键行，再按下要绑定的键（Esc 取消）", x, this.panelY + 64f,
                Md3Type.BODY_SMALL, t.colors.onSurfaceVariant);

        this.drawKeyRow(t, x, this.key1Y, w, "开始录制", keyName(ReplayClient.getConfig().hotkeyRecord),
                this.capture == RECORD_KEY);
        this.drawKeyRow(t, x, this.key2Y, w, "结束录制", keyName(ReplayClient.getConfig().hotkeyStop),
                this.capture == STOP_KEY);

        float gap = 8f;
        float bw = (w - gap * 2f) / 3f;
        ReplayUi.button(this.canvas, t, x, this.buttonY, bw, BUTTON_H, "开始录制", "play_arrow",
                ReplayUi.Style.FILLED, !active && canRecord(), hit(x, this.buttonY, bw, BUTTON_H), this.mouseDown);
        ReplayUi.button(this.canvas, t, x + bw + gap, this.buttonY, bw, BUTTON_H, "结束录制", "square",
                ReplayUi.Style.DANGER, active,
                hit(x + bw + gap, this.buttonY, bw, BUTTON_H), this.mouseDown);
        ReplayUi.button(this.canvas, t, x + (bw + gap) * 2f, this.buttonY, bw, BUTTON_H, "返回", "arrow_back",
                ReplayUi.Style.TEXT, true,
                hit(x + (bw + gap) * 2f, this.buttonY, bw, BUTTON_H), this.mouseDown);

        String status = this.recording() == null ? "回放子系统未加载"
                : (active ? this.recording().statusLine() : "进入世界后点“开始录制”，或直接按热键。");
        Md3Text.leftMiddle(this.canvas, ReplayUi.fit(this.canvas, status, Md3Type.BODY_SMALL, w),
                x, this.statusY, Md3Type.BODY_SMALL, t.colors.onSurfaceVariant);

        long now = System.currentTimeMillis();
        if (!this.message.isEmpty() && now < this.messageUntil) {
            float a = Math.max(0f, Math.min(1f,
                    Math.min((now - this.messageStart) / 140f, (this.messageUntil - now) / 180f)));
            Md3Text.leftMiddle(this.canvas, ReplayUi.fit(this.canvas, this.message, Md3Type.BODY_SMALL, w),
                    x, this.statusY + 18f, Md3Type.BODY_SMALL, net.client.ui.md3.theme.Md3Colors.alpha(t.colors.primary, a));
        }
        this.canvas.end();
    }

    private void drawKeyRow(Md3Theme t, float x, float y, float w, String label, String key, boolean capturing) {
        int base = capturing ? t.colors.primaryContainer : ReplayUi.controlSurface(t);
        this.canvas.roundRect(x, y, w, KEY_ROW_H, 12f, base);
        Md3Text.leftMiddle(this.canvas, label, x + 14f, y + KEY_ROW_H / 2f, Md3Type.BODY_MEDIUM,
                capturing ? t.colors.onPrimaryContainer : t.colors.onSurface);
        String value = capturing ? "按下按键…" : key;
        Md3Text.rightMiddle(this.canvas, value, x + w - 14f, y + KEY_ROW_H / 2f, Md3Type.LABEL_MEDIUM,
                capturing ? t.colors.onPrimaryContainer : t.colors.primary);
    }

    private boolean hit(float x, float y, float w, float h) {
        return ReplayUi.hit(this.mouseX, this.mouseY, x, y, w, h);
    }

    private boolean canRecord() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.world != null && client.player != null;
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
       mx = UiScale.mouseX(mx, this.width);
       my = UiScale.mouseY(my, this.height);
        if (button != 0) {
            super.mouseClicked(mx, my, button);
            return;
        }
        this.mouseDown = true;
        float x = this.panelX + PAD;
        float w = this.panelW - PAD * 2f;
        if (ReplayUi.hit(mx, my, x, this.key1Y, w, KEY_ROW_H)) {
            this.capture = RECORD_KEY;
            ClientUi.click();
            return;
        }
        if (ReplayUi.hit(mx, my, x, this.key2Y, w, KEY_ROW_H)) {
            this.capture = STOP_KEY;
            ClientUi.click();
            return;
        }
        float gap = 8f;
        float bw = (w - gap * 2f) / 3f;
        if (ReplayUi.hit(mx, my, x, this.buttonY, bw, BUTTON_H)) {
            startRecording();
            return;
        }
        if (ReplayUi.hit(mx, my, x + bw + gap, this.buttonY, bw, BUTTON_H)) {
            stopRecording();
            return;
        }
        if (ReplayUi.hit(mx, my, x + (bw + gap) * 2f, this.buttonY, bw, BUTTON_H)) {
            this.close();
            return;
        }
        super.mouseClicked(mx, my, button);
    }

    private void startRecording() {
        if (this.recording() == null) {
            say("回放子系统未加载。");
            return;
        }
        if (this.recording().isActive()) {
            say("已经在录制。");
            return;
        }
        if (!canRecord()) {
            say("进入世界后才能录制。");
            return;
        }
        this.recording().start("");
        say("已开始录制，返回游戏后按 " + keyName(ReplayClient.getConfig().hotkeyStop) + " 结束。");
    }

    private void stopRecording() {
        if (this.recording() != null && this.recording().isActive()) {
            this.recording().stop();
            say("已结束录制。");
        } else {
            say("当前没有录制任务。");
        }
    }

    @Override
    protected void keyPressed(char ch, int code) {
        if (this.capture != 0) {
            if (code == Keyboard.KEY_ESCAPE) {
                this.capture = 0;
                say("已取消改键。");
                return;
            }
            ReplayConfig config = ReplayClient.getConfig();
            if (config == null) return;
            if (this.capture == RECORD_KEY) {
                config.hotkeyRecord = code;
                say("开始录制热键已设为 " + keyName(code) + "。");
            } else {
                config.hotkeyStop = code;
                say("结束录制热键已设为 " + keyName(code) + "。");
            }
            config.save();
            this.capture = 0;
            return;
        }
        if (code == org.lwjgl.input.Keyboard.KEY_F1) {
            MinecraftClient client = MinecraftClient.getInstance();
            boolean hidden = net.client.replay.session.ReplayHud.toggle(client);
            say(hidden ? "已隐藏手臂 / 物品栏 / HUD，再按 F1 恢复。" : "手臂 / 物品栏 / HUD 已恢复。");
            return;
        }
        if (code == Keyboard.KEY_ESCAPE) {
            this.close();
            return;
        }
        super.keyPressed(ch, code);
    }

    private void close() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.setScreen(this.parent);
        }
    }

    @Override
    public void removed() {
        this.capture = 0;
        // 从这里返回客户端设置/游戏时不能再 grab 鼠标，否则指针会消失。
        try {
            Mouse.setGrabbed(false);
        } catch (Throwable ignored) {
        }
    }
}
