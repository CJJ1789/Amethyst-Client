package net.client.feature;

import net.client.ClientConfig;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/**
 * 击杀特效——Soar 的 KillEffectsMod 移植。
 *
 * <p>四种样式：闪电（生成一道原版闪电实体）、火焰、云、血液（50 颗红石块碎屑）。
 * 「倍率」控制粒子数量（闪电不受影响，和 Soar 一致）。</p>
 */
public final class KillEffects {
   public static final int LIGHTNING = 0;
   public static final int FLAMES = 1;
   public static final int CLOUD = 2;
   public static final int BLOOD = 3;

   private static int entityId;

   private KillEffects() {
   }

   public static void onWorldLoad() {
      entityId = 0;
   }

   public static void onDeath(LivingEntity target) {
      if (!ClientConfig.killEffects) {
         return;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world == null) {
         return;
      }

      switch (ClientConfig.killEffectType) {
         case LIGHTNING:
            // 和 Soar 一样用递减的负数 id 塞进客户端世界：只在本机看得到，也不会跟服务端的
            // 真实实体 id 撞车（spawnEntity 会自动分配 id，容易踩到别人的号）。
            mc.world.addEntity(entityId--, new LightningBoltEntity(mc.world, target.x, target.y, target.z));
            if (ClientConfig.killEffectSound) {
               mc.getSoundManager().play(new PositionedSoundInstance(
                     new Identifier("ambient.weather.thunder"), 1.0F, 1.0F,
                     (float)target.x, (float)target.y, (float)target.z));
            }
            break;
         case FLAMES:
            for (int i = 0; i < ClientConfig.killEffectMultiplier; i++) {
               mc.particleManager.addEmitter(target, ParticleType.FIRE);
            }
            if (ClientConfig.killEffectSound) {
               mc.getSoundManager().play(new PositionedSoundInstance(
                     new Identifier("item.fireCharge.use"), 1.0F, 1.0F,
                     (float)target.x, (float)target.y, (float)target.z));
            }
            break;
         case CLOUD:
            for (int i = 0; i < ClientConfig.killEffectMultiplier; i++) {
               mc.particleManager.addEmitter(target, ParticleType.CLOUD);
            }
            if (ClientConfig.killEffectSound) {
               mc.getSoundManager().play(new PositionedSoundInstance(
                     new Identifier("fireworks.twinkle"), 1.0F, 1.0F,
                     (float)target.x, (float)target.y, (float)target.z));
            }
            break;
         case BLOOD:
         default:
            int stateId = Block.getByBlockState(Blocks.REDSTONE_BLOCK.getDefaultState());
            for (int i = 0; i < 50; i++) {
               mc.world.addParticle(ParticleType.BLOCK_CRACK, target.x,
                     target.y + (double)target.height - 0.75D, target.z, 0.0D, 0.0D, 0.0D, stateId);
            }
            if (ClientConfig.killEffectSound) {
               mc.getSoundManager().play(new PositionedSoundInstance(
                     new Identifier("dig.stone"), 4.0F, 1.2F,
                     (float)target.x, (float)target.y, (float)target.z));
            }
            break;
      }
   }
}
