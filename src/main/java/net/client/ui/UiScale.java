package net.client.ui;

import net.client.AccountLoginScreen;
import net.client.ClientConfig;
import net.client.ClientScreen;
import net.client.ModListScreen;
import net.client.NameTagSettingsScreen;
import net.client.ScoreboardSettingsScreen;
import net.client.replay.gui.ReplayControlScreen;
import net.client.replay.gui.ReplayEditorScreen;
import net.client.replay.gui.ReplayProgressScreen;
import net.client.replay.gui.ReplayScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

/**
 * 1.0.3：客户端整页 MD3 界面的窗口缩放。
 *
 * <p>只对客户端自绘的整页 MD3 界面生效，HUD、聊天栏、
 * 物品栏、世界名牌和原版界面都不受影响。绘制在 {@code Md3Canvas} 的 GUI
 * 矩阵里绕屏幕中心缩放，鼠标坐标在这里做反变换，保证点击位置和画面一致。</p>
 */
public final class UiScale {

    private UiScale() {
    }

    public static float factor() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.currentScreen == null) {
            return 1.0F;
        }
        // 1.0.3 修正：不能再用 ScreenRenderFlag.active() 判断。
        // 该标记只覆盖原版 Screen.render 方法体，ClientScreen 调完 super.render()
        // 后标记已经结束，导致真正的 MD3 绘制永远读到 1.0 倍率。
        // HUD/热键栏/聊天文字已改为显式 beginNoScale，不会误伤。
        // 只缩放真正用 Md3Canvas 全屏绘制的界面；提示页 / 资源包页等原版
        // ButtonWidget 界面不在名单里，避免按钮被缩放但坐标没有缩放。
        if (!isScalable(client.currentScreen)) {
            return 1.0F;
        }
        // 1.0 是这些整页界面的「原生」尺寸，可整体放大也可整体缩小：
        // 缩小后整页围绕屏幕中心收缩，四周露出世界画面由 ClientUi.fillFull 补齐底色，
        // 鼠标坐标由 mouseX/mouseY 按同一倍率反算，点击位置与画面始终一致。
        float scale = ClientConfig.uiScale;
        if (scale < 0.1F) scale = 0.1F;
        if (scale > 2.0F) scale = 2.0F;
        return scale;
    }

    public static boolean isScalable(Screen screen) {
        return screen instanceof ClientScreen
                || screen instanceof AccountLoginScreen
                || screen instanceof ModListScreen
                || screen instanceof NameTagSettingsScreen
                || screen instanceof ScoreboardSettingsScreen
                || screen instanceof ReplayScreen
                || screen instanceof ReplayControlScreen
                || screen instanceof ReplayProgressScreen
                || screen instanceof ReplayEditorScreen;
    }

    public static int mouseX(int x, int width) {
        float scale = factor();
        if (scale == 1.0F || width <= 0) return x;
        return Math.round(width / 2.0F + (x - width / 2.0F) / scale);
    }

    public static int mouseY(int y, int height) {
        float scale = factor();
        if (scale == 1.0F || height <= 0) return y;
        return Math.round(height / 2.0F + (y - height / 2.0F) / scale);
    }
}
