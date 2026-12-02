package net.amethystcos.mixin;

import net.amethystcos.Cosmetic;
import net.amethystcos.CosmeticAssets;
import net.amethystcos.CosmeticState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 披风走原版渲染链，和 OCB 的 {@code CapeCosmeticMixin} 做法一致：
 * 只把 {@code getCapeId()} 的返回值换成本模组的贴图 Identifier，
 * 披风的飘动、朝向、透明、第三人称/其他玩家/回放全部交给原版 {@code CapeFeatureRenderer}。
 *
 * <p>注意这批 1.8.9 映射里名字是错位的：{@code PlayerEntityRenderer#getTexture} 走
 * {@code getCapeId()}，而那个方法体返回的是 {@code PlayerListEntry#getSkinTexture()}（皮肤）；
 * 真正被 {@code CapeFeatureRenderer} 用来当披风图的是 {@code getSkinId()}（返回 lodestone 的 cape 图）。
 * 所以注入点必须是 {@code getSkinId} —— 打错到 {@code getCapeId} 会把玩家的皮肤换成披风图。
 *
 * <p>比 OCB 多拦了一处 {@code canRenderCapeTexture()}：它在 1.8.9 里只是
 * 「{@code getPlayerListEntry() != null}」，单人游戏（集成服务器）下恒为 false，
 * 不拦的话单人模式里披风根本不会进渲染判定。
 */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkinId", at = @At("HEAD"), cancellable = true)
    private void amethystcos$cape(CallbackInfoReturnable<Identifier> cir) {
        Cosmetic cape = CosmeticState.getCape((Entity) (Object) this);
        if (cape == null || cape.texture == null) {
            return;
        }
        if (CosmeticAssets.ensureLoaded(cape.texture)) {
            cir.setReturnValue(cape.texture);
        }
    }

    @Inject(method = "canRenderCapeTexture", at = @At("HEAD"), cancellable = true)
    private void amethystcos$canRenderCape(CallbackInfoReturnable<Boolean> cir) {
        if (CosmeticState.getCape((Entity) (Object) this) != null) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}
