package net.client.mixin;

import net.client.replay.session.ReplayLocalSkin;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.0.3：回放玩家没有真实的 PlayerListEntry，1.8.9 的 getSkinId()（披风纹理）
 * 会解析成 null。录制前把真实玩家已加载的披风纹理记下来，回放本地玩家直接复用。
 * 只接管回放/录制中的本地玩家，其他玩家仍走正常的 PlayerListEntry。
 */
@Mixin(value = AbstractClientPlayerEntity.class, priority = 500)
public class ReplayLocalCapeMixin {
    /**
     * CapeFeatureRenderer 先看 canRenderCapeTexture()，而它只判断
     * “有没有 PlayerListEntry”。回放玩家可能没有条目，于是披风层在
     * 调用 getSkinId() 之前就直接 return 了。这里给录制时抓到披风的本地
     * 回放玩家直接放行。
     */
    @Inject(method = "canRenderCapeTexture", at = @At("HEAD"), cancellable = true, require = 1)
    private void client$replayCanRenderCape(CallbackInfoReturnable<Boolean> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (!ReplayLocalSkin.isLocal(self)) return;
        if (!ReplayLocalSkin.hasCape()) return;
        cir.setReturnValue(Boolean.TRUE);
    }

    @Inject(method = "getSkinId", at = @At("HEAD"), cancellable = true, require = 1)
    private void client$replayLocalCape(CallbackInfoReturnable<Identifier> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        if (!ReplayLocalSkin.isLocal(self)) return;
        if (!ReplayLocalSkin.hasCape()) return;
        cir.setReturnValue(ReplayLocalSkin.cape());
    }
}
