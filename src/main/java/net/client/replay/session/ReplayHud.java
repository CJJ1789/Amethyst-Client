package net.client.replay.session;

import net.minecraft.client.MinecraftClient;

/**
 * 回放里的 F1 隐藏开关。
 *
 * <p>原版 F1 只隐藏 HUD，手臂还在；回放导出时更糟——{@code FrameCapture} 以前会把
 * {@code hudHidden} 和 RenderHand 都强行打开，所以按下 F1 只影响预览，导出画面里
 * 依然有手和物品栏。这里把「F1 隐藏」变成一份显式状态：</p>
 *
 * <ul>
 *   <li>编辑器 / 控制页按 F1 时切换它；</li>
 *   <li>{@link CameraController} 的第一人称手臂按它决定要不要画；</li>
 *   <li>{@link net.client.replay.render.FrameCapture} 按它决定导出画面里带不带
 *       手、物品栏和 HUD。</li>
 * </ul>
 */
public final class ReplayHud {

    private static boolean hidden;

    private ReplayHud() {
    }

    public static boolean isHidden() {
        return hidden;
    }

    public static boolean toggle(MinecraftClient client) {
        hidden = !hidden;
        if (client != null && client.options != null) {
            client.options.hudHidden = hidden;
        }
        return hidden;
    }

    public static void set(MinecraftClient client, boolean value) {
        hidden = value;
        if (client != null && client.options != null) {
            client.options.hudHidden = value;
        }
    }

    /** 退出回放时把状态放回默认，别把隐藏带到正常游戏里。 */
    public static void reset() {
        hidden = false;
    }
}
