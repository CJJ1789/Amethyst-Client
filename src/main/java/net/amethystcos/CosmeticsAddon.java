package net.amethystcos;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * CheatBreaker Cosmetics 子系统的入口（已并入 Amethyst Client 主 jar，成为内置功能）。
 *
 * <p>把 OpenCheatBreaker-LF 里的 {@code com.cheatbreaker.client.cosmetic} 子系统
 * （披风 / 翅膀 / 帽子）移植进来：不再依赖 CheatBreaker 的
 * {@code CheatBreaker.getInstance()}、事件总线和联机 player-assets 服务，
 * 数据全部来自本模组内置清单与贴图，不读取任何外部饰品目录。
 */
public class CosmeticsAddon implements ClientModInitializer {

    public static final Logger LOGGER = LogManager.getLogger("CheatBreakerCosmetics");

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("client")) {
            LOGGER.error("[CheatBreakerCosmetics] Amethyst Client not found, addon disabled");
            return;
        }

        java.io.File gameDir = FabricLoader.getInstance().getGameDir().toFile();
        CosmeticsConfig.load(gameDir);
        CosmeticCatalog.reload();

        // 提前把残影渲染器加载进来（纯字符串，不硬依赖）：受击残影只在玩家受击时才被调用，
        // 早一点加载可以确保 mixin 在进入世界前就已应用，而不是等到第一次挨打。
        try {
            Class.forName("net.client.util.AfterimageRenderer");
        } catch (Throwable ignored) {
            // 客户端没有这个类就跳过，残影兼容会自动失效，饰品渲染不受影响
        }

        String clientVersion = "?";
        try {
            clientVersion = FabricLoader.getInstance().getModContainer("client")
                    .map(container -> container.getMetadata().getVersion().getFriendlyString())
                    .orElse("?");
        } catch (Throwable ignored) {
            // 只是日志，读不到就算了
        }

        LOGGER.info("[CheatBreakerCosmetics] addon loaded for client {} (enabled={}, showOthers={}, "
                        + "capes={}, wings={}, hats={})",
                clientVersion, CosmeticsConfig.enabled, CosmeticsConfig.showOthers,
                CosmeticCatalog.count(CosmeticType.CAPE), CosmeticCatalog.count(CosmeticType.WINGS),
                CosmeticCatalog.count(CosmeticType.HAT));
    }
}
