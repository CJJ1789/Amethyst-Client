package net.client.replay.record;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * 回放元数据。
 *
 * <p>这里只保留播放、剪辑和文件列表真正会用到的字段。录制时的默认 FPS、
 * 模组版本、客户端版本、固定说明文字等都不再写入：导出帧率是导出时选择的，
 * 客户端回放格式也只有一个版本，写进文件只会让用户误以为它们有实际作用。</p>
 */
public final class ReplayMeta {
    /**
     * 快照二进制格式。属于读取端的内部常量，不再写进 meta.json；
     * 旧文件如果还带着 formatVersion，会在 fromJson 里兼容读取。
     */
    public transient int formatVersion = 2;

    public long recordedAtMillis;
    public long durationNanos;
    public long contentStartNanos;
    public String playerName = "";
    /** 录制者 uuid / 皮肤属性(base64)，让回放里的本地玩家能拿到自己的皮肤。 */
    public String playerUuid = "";
    public String playerSkin = "";
    public String worldName = "";
    public int packetCount;
    public int snapshotCount;
    public int soundEventCount;
    public int particleEventCount;
    /** 有独立音轨文件时由文件是否存在判断，不再写冗余布尔值。 */

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public String toJson() {
        return GSON.toJson(this);
    }

    public static ReplayMeta fromJson(String json) {
        ReplayMeta meta = GSON.fromJson(json, ReplayMeta.class);
        if (meta == null) meta = new ReplayMeta();
        // 兼容上一版文件：只在读取时接受旧字段，新录制的文件不会再写它。
        try {
            JsonObject object = new JsonParser().parse(json).getAsJsonObject();
            if (object.has("formatVersion")) {
                meta.formatVersion = object.get("formatVersion").getAsInt();
            }
        } catch (Throwable ignored) {
            meta.formatVersion = 2;
        }
        if (meta.formatVersion < 1) meta.formatVersion = 1;
        return meta;
    }
}
