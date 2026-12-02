package net.amethystcos;

import net.minecraft.util.Identifier;

/**
 * 一件饰品。字段和 OCB 的 {@code com.cheatbreaker.client.cosmetic.Cosmetic} 对齐：
 * 类型、名字、缩放、贴图 {@link Identifier}、缩略图 {@link Identifier}。
 *
 * <p>去掉了联机字段（playerId / emoteId / 拥有状态 / extras）——离线 addon 没有服务端，
 * 这些字段恒为空。
 */
public final class Cosmetic {

    public final CosmeticType type;
    /** 清单里的名字，也是持久化键的一部分。 */
    public final String name;
    /** 渲染缩放：披风/帽子取清单里的 scale，翅膀固定 {@link #WING_SCALE}。 */
    public final float scale;
    /** 渲染贴图（披风/翅膀直接用它，帽子用它去推同名 json）。 */
    public final Identifier texture;
    /** 面板缩略图（帽子和翅膀是单独的 thumbnail 图，披风就是本体）。 */
    public final Identifier thumbnail;
    /** 持久化键，形如 {@code wings:autumn}。 */
    public final String key;

    /**
     * 离线拿不到服务端下发的翅膀尺寸，用 OCB {@code LocalCosmeticsLoader} 里的同一个常数。
     */
    public static final float WING_SCALE = 0.14F;

    public Cosmetic(CosmeticType type, String name, float scale, Identifier texture, Identifier thumbnail) {
        this.type = type;
        this.name = name;
        this.scale = scale;
        this.texture = texture;
        this.thumbnail = thumbnail;
        this.key = keyOf(type, name);
    }

    public static String keyOf(CosmeticType type, String name) {
        return type.folder + ":" + name;
    }

    /**
     * 贴图要不要先注册（面板 / 预热 / 渲染前调用）。
     * 失败时返回 false，渲染侧直接跳过这件饰品。
     */
    public boolean prepare() {
        return CosmeticAssets.ensureLoaded(this.texture);
    }

    @Override
    public String toString() {
        return this.key + " -> " + this.texture;
    }
}
