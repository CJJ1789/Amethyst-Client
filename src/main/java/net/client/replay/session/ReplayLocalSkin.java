package net.client.replay.session;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.client.util.ClientLog;
import net.client.mixin.ReplayClientPlayNetworkHandlerAccessor;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Replay worlds are built without going through GameJoin, so the local player
 * profile often has no PlayerListEntry -- and 1.8.9 resolves every skin through
 * that entry (getCapeId -> PlayerListEntry#getSkinTexture, falling back to
 * DefaultSkinHelper, i.e. Steve).  Capture the live player's already loaded
 * skin once, before the replay player replaces it, and reuse it both for the
 * renderer redirect and for a synthetic player-list entry.
 */
public final class ReplayLocalSkin {
    private static Identifier skin;
    private static Identifier cape;
    private static String capeUrl;
    private static String model;

    private ReplayLocalSkin() {
    }

    /** @return true when a real (non-default) skin was captured. */
    public static boolean capture(Entity live) {
        if (!(live instanceof AbstractClientPlayerEntity)) return false;
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) live;
        // 已经抓到皮肤时仍然补抓一次披风：皮肤和披风是两张异步加载的纹理，
        // 录制开始时可能皮肤好了、披风还没好，不能因为 skin != null 就永远跳过。
        if (skin != null) {
            if (cape == null) {
                try {
                    Identifier c = player.getSkinId();
                    if (c != null) cape = c;
                } catch (Throwable ignored) {
                }
            }
            return true;
        }
        try {
            if (!player.hasSkinTexture()) return false; // 拿不到就保持上一次的结果
            Identifier id = player.getCapeId();
            if (id == null) return false;
            skin = id;
            // 1.8.9 的 getSkinId() 实际返回的是披风纹理（第二个 textures 条目）。
            // 回放玩家没有 PlayerListEntry 时这里会是 null，先把真实玩家的披风记下来。
            try {
                cape = player.getSkinId();
            } catch (Throwable ignored) {
                cape = null;
            }
            model = player.getModel();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void clear() {
        skin = null;
        cape = null;
        capeUrl = null;
        model = null;
    }

    public static Identifier skin() {
        return skin;
    }

    public static Identifier cape() {
        return cape;
    }

    public static boolean hasSkin() {
        return skin != null;
    }

    public static boolean hasCape() {
        return cape != null;
    }

    /**
     * 用回放文件里保存的录制者身份（uuid + textures 属性）建一条 PlayerListEntry，
     * 这样即使回放从主菜单启动、世界里没有"真实玩家"，皮肤也能正常解析。
     */
    public static void installEntry(ClientPlayNetworkHandler handler, String uuid, String name, String textures) {
        if (handler == null) return;
        try {
            com.mojang.authlib.GameProfile base = handler.getProfile();
            java.util.UUID id = base == null ? null : base.getId();
            if (uuid != null && !uuid.isEmpty()) {
                try {
                    id = java.util.UUID.fromString(uuid);
                } catch (Throwable ignored) {
                }
            }
            if (id == null) return;
            String playerName = (name == null || name.isEmpty())
                    ? (base == null ? "Player" : base.getName()) : name;
            com.mojang.authlib.GameProfile profile =
                    new com.mojang.authlib.GameProfile(id, playerName);
            if (textures != null && !textures.isEmpty()) {
                profile.getProperties().put("textures",
                        new com.mojang.authlib.properties.Property("textures", textures));
            }
            PlayerListEntry entry = new PlayerListEntry(profile);
            java.util.Map<java.util.UUID, PlayerListEntry> list =
                    ((ReplayClientPlayNetworkHandlerAccessor) handler).client$getPlayerListEntries();
            list.put(id, entry);
            // 回放玩家自身的 uuid 来自 handler 的 profile，两个 key 都放上，避免对不上。
            if (base != null && base.getId() != null) list.put(base.getId(), entry);
            installCapeTexture(textures, id);
            ClientLog.info("[replay] skin entry installed uuid=" + id
                    + " textures=" + (textures != null && !textures.isEmpty()));
        } catch (Throwable t) {
            ClientLog.warn("[replay] skin entry failed: " + t);
        }
    }

    /**
     * 兜底：直接解码回放 meta 里保存的 textures 属性，把其中的 CAPE 纹理
     * 下载并注册进 TextureManager。这样不依赖 PlayerListEntry 的异步皮肤回调，
     * 即使回放从主菜单启动、没有真实玩家，也能拿到原版披风纹理。
     */
    private static void installCapeTexture(String textures, java.util.UUID owner) {
        if (cape != null || textures == null || textures.isEmpty() || owner == null) return;
        try {
            String json = new String(Base64.getDecoder().decode(textures), StandardCharsets.UTF_8);
            com.google.gson.JsonObject root =
                    new com.google.gson.JsonParser().parse(json).getAsJsonObject();
            if (!root.has("textures")) {
                ClientLog.info("[replay] cape texture missing: no textures object");
                return;
            }
            com.google.gson.JsonObject all = root.getAsJsonObject("textures");
            com.google.gson.JsonObject capeObj = null;
            if (all.has("CAPE") && all.get("CAPE").isJsonObject()) {
                capeObj = all.getAsJsonObject("CAPE");
            } else if (all.has("cape") && all.get("cape").isJsonObject()) {
                capeObj = all.getAsJsonObject("cape");
            }
            if (capeObj == null || !capeObj.has("url")) {
                ClientLog.info("[replay] cape texture missing in skin property");
                return;
            }
            final String url = capeObj.get("url").getAsString();
            if (url == null || url.isEmpty() || url.equals(capeUrl)) return;
            capeUrl = url;
            final Identifier textureId = new Identifier("skins/replay_cape_"
                    + owner.toString().replace("-", ""));
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) return;
            TextureManager manager = mc.getTextureManager();
            if (manager.getTexture(textureId) != null) {
                cape = textureId;
                ClientLog.info("[replay] cape texture reused " + textureId);
                return;
            }
            ClientLog.info("[replay] cape texture downloading " + url);
            Thread downloader = new Thread(new Runnable() {
                @Override
                public void run() {
                    BufferedImage image = null;
                    try {
                        URLConnection connection = new URL(url).openConnection();
                        connection.setConnectTimeout(5000);
                        connection.setReadTimeout(8000);
                        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
                        image = javax.imageio.ImageIO.read(connection.getInputStream());
                    } catch (Throwable t) {
                        ClientLog.warn("[replay] cape download failed: " + t);
                    }
                    final BufferedImage loaded = image;
                    if (loaded == null) {
                        capeUrl = null;
                        return;
                    }
                    MinecraftClient.getInstance().execute(new java.util.concurrent.Callable<Void>() {
                        @Override
                        public Void call() {
                            try {
                                // 回放已经关闭，或已抓到真实玩家的披风时，丢弃这次异步结果。
                                if (cape != null || capeUrl == null || !capeUrl.equals(url)) return null;
                                TextureManager tm = MinecraftClient.getInstance().getTextureManager();
                                if (tm.getTexture(textureId) == null) {
                                    tm.loadTexture(textureId, new NativeImageBackedTexture(loaded));
                                }
                                cape = textureId;
                                ClientLog.info("[replay] cape texture registered " + textureId);
                            } catch (Throwable t) {
                                capeUrl = null;
                                ClientLog.warn("[replay] cape texture register failed: " + t);
                            }
                            return null;
                        }
                    });
                }
            }, "ReplayCapeLoader");
            downloader.setDaemon(true);
            downloader.start();
        } catch (Throwable t) {
            ClientLog.warn("[replay] cape texture parse failed: " + t);
        }
    }

    /**
     * 1.8.9 的第二层皮肤（帽子/外套/袖子/裤子）不在纹理里开关，而是读实体上
     * DataTracker#id=10 的模型部件位；这个值正常由服务器同步，合成出来的回放
     * 玩家是 0，所以只剩单层。这里把七位全开。
     */
    public static void applyModelParts(Entity player) {
        if (player == null) return;
        try {
            player.getDataTracker().setProperty(10, Byte.valueOf((byte) 0x7F));
        } catch (Throwable t) {
            ClientLog.warn("[replay] model parts failed: " + t);
        }
    }

    /** True when the given entity is the replay/local player currently being drawn. */
    public static boolean isLocal(Entity entity) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.player != null && entity == client.player;
    }
}
