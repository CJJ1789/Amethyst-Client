package net.client.mixin;

import net.client.feature.HudExtras;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.0.7：连击计数器的命中钩子。
 *
 * <p>1.8.9 的「这次真的打到了谁」只会从
 * {@code ClientPlayerInteractionManager#attackEntity(PlayerEntity, Entity)} 里出现，
 * 客户端所有左键攻击（含连点、长按）最后都会走到这里。但没打中/目标还在无敌帧时
 * 这个方法同样会被调用，所以不能在 HEAD 直接 +1：在 HEAD 记目标血量，RETURN 时
 * 只有血量真的下降（或目标死亡）才算一次命中。</p>
 */
@Mixin({ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerMixin {
   @Inject(method = {"attackEntity"}, at = {@At("HEAD")})
   private void client$comboAttackBegin(PlayerEntity player, Entity target, CallbackInfo ci) {
      HudExtras.beginAttack(target);
   }

   @Inject(method = {"attackEntity"}, at = {@At("RETURN")})
   private void client$comboAttackEnd(PlayerEntity player, Entity target, CallbackInfo ci) {
      HudExtras.endAttack(target);
   }
}
