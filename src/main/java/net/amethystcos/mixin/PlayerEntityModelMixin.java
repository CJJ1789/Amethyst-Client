package net.amethystcos.mixin;

import net.amethystcos.render.CosmeticRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在玩家模型画完之后追加翅膀 / 帽子。
 *
 * <p>这是 CheatBreaker 当年在自己 patch 过的 {@code ModelPlayer.render} 末尾做的事，
 * 这里改挂原版 {@code PlayerEntityModel#render} 的 TAIL：此时模型已经画完，
 * 矩阵还停在「实体局部 + 朝上翻转」的状态，和原实现完全同一套坐标系。
 */
@Mixin(PlayerEntityModel.class)
public class PlayerEntityModelMixin {

    @Inject(method = "render(Lnet/minecraft/entity/Entity;FFFFFF)V", at = @At("TAIL"))
    private void amethystcos$cosmetics(Entity entity, float limbSwing, float limbSwingAmount,
                                       float ageInTicks, float netHeadYaw, float headPitch,
                                       float scale, CallbackInfo ci) {
        CosmeticRenderer.renderOnModel(entity, (PlayerEntityModel) (Object) this, scale);
    }
}
