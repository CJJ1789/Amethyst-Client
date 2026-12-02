package net.client.ui;

/**
 * 1.0.3：标记「当前正在绘制聊天栏 / 聊天输入框」。
 *
 * <p>聊天文字单独使用更小的 {@code Md3Type.CHAT_TEXT}，行高 9px，
 * 和原版聊天栏的行距、面板宽度对齐，避免现代字体撑出聊天面板。</p>
 */
public final class ChatRenderFlag {

    private static int depth;

    private ChatRenderFlag() {
    }

    public static void begin() {
        depth++;
    }

    public static void end() {
        if (depth > 0) depth--;
    }

    public static boolean active() {
        return depth > 0;
    }
}
