package net.amethystcos.mixin;

import net.amethystcos.CosmeticsService;
import net.amethystcos.YsmBridge;
import net.amethystcos.YsmModelsScreen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端每 tick：把配置里选的饰品套到自己和其他玩家身上，并预热贴图。
 *
 * <p>不用事件总线（Amethyst 没有）、也不挂 HUD，只借 tick 这一个稳定注入点。
 */
@Mixin(MinecraftClient.class)
public class ClientTickMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void amethystcos$tick(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        CosmeticsService.tick(client);
        // 游戏里按 YSM 键（打开玩家模型界面）时，YSM 只举手，这里负责真正开面板
        if (YsmBridge.consumeOpenRequest()) {
            YsmBridge.pushAccent(net.client.ui.ClientTheme.get().colors.primary);
            client.setScreen(new YsmModelsScreen(client.currentScreen));
        }
    }
}
