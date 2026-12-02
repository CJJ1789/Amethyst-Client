package net.amethystcos.mixin;

import net.amethystcos.CosmeticsService;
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
        CosmeticsService.tick((MinecraftClient) (Object) this);
    }
}
