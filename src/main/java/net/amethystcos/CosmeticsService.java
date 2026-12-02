package net.amethystcos;

import net.amethystcos.render.BlockModelParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 每 tick 把「配置里选的那套饰品」穿到实体身上，并把渲染要用的资源预热好。
 *
 * <p>OCB 原本是服务端把每个玩家的饰品推下来（player-assets 服务 + 自定义包），
 * 离线 addon 没有这条链路，所以：
 * <ul>
 *   <li>自己：按配置穿；</li>
 *   <li>其他玩家：开了「显示他人饰品」就套同一套（纯本地视觉，不发给服务器），关掉就清空。</li>
 * </ul>
 *
 * <p>预热是必要的：披风的 {@code getCapeId} 可能在非渲染线程被问到，而 GL 上传只能在
 * 客户端主线程做。这里每 tick 把要用的贴图和帽子模型先注册进 TextureManager，
 * 渲染时只做绑定，不会因为「图还没上传」而整片不显示。
 */
public final class CosmeticsService {

    private CosmeticsService() {
    }

    public static void tick(MinecraftClient mc) {
        // 先记住配置里选的披风，再判断世界/玩家是否存在。
        // 回放从主菜单启动时，tick 跑到回放玩家之前 lastLocalCape 就已经有值。
        Cosmetic selectedCape = CosmeticsConfig.enabled ? CosmeticsConfig.selected(CosmeticType.CAPE) : null;
        CosmeticState.rememberLocalCape(selectedCape);
        if (mc == null || mc.player == null || mc.world == null) {
            return;
        }

        Cosmetic cape = selectedCape;
        Cosmetic wings = CosmeticsConfig.enabled ? CosmeticsConfig.selected(CosmeticType.WINGS) : null;
        Cosmetic hat = CosmeticsConfig.enabled ? CosmeticsConfig.selected(CosmeticType.HAT) : null;

        preload(cape);
        preload(wings);
        preload(hat);

        CosmeticState.apply(mc.player, cape, wings, hat);

        boolean others = CosmeticsConfig.enabled && CosmeticsConfig.showOthers;
        for (PlayerEntity player : mc.world.playerEntities) {
            if (player == null || player == mc.player) {
                continue;
            }
            if (others) {
                CosmeticState.apply(player, cape, wings, hat);
            } else {
                CosmeticState.clear(player);
            }
        }
    }

    private static void preload(Cosmetic cosmetic) {
        if (cosmetic == null) {
            return;
        }
        try {
            cosmetic.prepare();
            if (cosmetic.type == CosmeticType.HAT) {
                BlockModelParser.get(cosmetic.texture);
            }
        } catch (Throwable ignored) {
            // 单件资源坏了渲染侧会跳过，不在这里刷屏
        }
    }
}
