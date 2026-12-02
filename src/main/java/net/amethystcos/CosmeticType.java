package net.amethystcos;

/**
 * 饰品类型。对应 OpenCheatBreaker-LF 的 {@code com.cheatbreaker.client.cosmetic.CosmeticType}，
 * 只保留离线 addon 需要的三种（披风 / 翅膀 / 帽子）。
 */
public enum CosmeticType {

    CAPE("capes"),
    WINGS("wings"),
    HAT("hats");

    /** 资源目录名，也是 {@code local_catalog.json} 里的分组键。 */
    public final String folder;

    CosmeticType(String folder) {
        this.folder = folder;
    }
}
