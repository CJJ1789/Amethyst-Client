package net.client.ui.md3.theme;

/** Material 3 type scale, adapted to Minecraft's GUI pixel grid. */
public enum Md3Type {
    DISPLAY_LARGE(34, Weight.REGULAR, -0.6f, 42f),
    DISPLAY_MEDIUM(29, Weight.REGULAR, -0.4f, 36f),
    DISPLAY_SMALL(25, Weight.REGULAR, -0.2f, 32f),
    HEADLINE_LARGE(24, Weight.REGULAR, 0f, 32f),
    HEADLINE_MEDIUM(21, Weight.REGULAR, 0f, 28f),
    HEADLINE_SMALL(18, Weight.REGULAR, 0f, 25f),
    TITLE_LARGE(18, Weight.MEDIUM, 0f, 24f),
    TITLE_MEDIUM(15, Weight.MEDIUM, 0f, 21f),
    TITLE_SMALL(13, Weight.MEDIUM, 0f, 19f),
    BODY_LARGE(14, Weight.REGULAR, 0.1f, 20f),
    BODY_MEDIUM(12, Weight.REGULAR, 0.1f, 18f),
    BODY_SMALL(11, Weight.REGULAR, 0.1f, 16f),
    /** 高清 MD3（Noto Sans CJK SC）4x 图集，接管原版文字；1.0.3 缩到 7px/9px，避免 F3 等原版框被撑破。 */
    VANILLA_TEXT(7, Weight.REGULAR, 0f, 9f, "noto_8"),
    /** 1.0.3：聊天栏 / 输入框专用，缩小到 7px、9px 行高，和原版聊天栏对齐。 */
    CHAT_TEXT(7, Weight.REGULAR, 0f, 9f, "noto_8"),
    /** 世界中的名牌/告示牌复用同一张高清图集。 */
    WORLD_TEXT(8, Weight.REGULAR, 0f, 11f, "noto_8"),
    LABEL_LARGE(13, Weight.MEDIUM, 0.3f, 19f),
    LABEL_MEDIUM(12, Weight.MEDIUM, 0.4f, 17f),
    LABEL_SMALL(10, Weight.MEDIUM, 0.5f, 15f);

    public enum Weight {
        REGULAR("regular"), MEDIUM("medium");

        public final String key;

        Weight(String key) {
            this.key = key;
        }
    }

    public final int size;
    public final Weight weight;
    public final float tracking;
    public final float lineHeight;
    public final String atlasOverride;

    Md3Type(int size, Weight weight, float tracking, float lineHeight) {
        this(size, weight, tracking, lineHeight, null);
    }

    Md3Type(int size, Weight weight, float tracking, float lineHeight, String atlasOverride) {
        this.size = size;
        this.weight = weight;
        this.tracking = tracking;
        this.lineHeight = lineHeight;
        this.atlasOverride = atlasOverride;
    }

    public String atlasKey() {
        return atlasOverride != null ? atlasOverride : weight.key + "_" + size;
    }
}
