package net.client.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 读取 {@code EntityLivingBase.dead}：客户端收到 {@code EntityStatusS2CPacket(3)}（死亡）时
 * 服务端下发的状态，会由 {@code EntityLivingBase.onKilled} 把它置真。击杀特效用它做「确认死亡」
 * 的正向信号，避免把普通移除/区块重载误判成击杀。
 */
@Mixin({LivingEntity.class})
public interface LivingEntityDeadAccessor {
   @Accessor("dead")
   boolean client$isDead();
}
