package net.client.feature;

import net.client.ClientConfig;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

/**
 * 血液粒子 + 血液音效——Soar 的 BloodParticlesMod 移植。
 *
 * <p>1.0.3_27：音效触发改回 Soar 的行为——只有真正命中实体才响，空挥不响。
 * 粒子仍然只在命中时生成；声音播放位置取被命中实体的腰部。</p>
 */
public final class BloodParticles {
   private static final int AMOUNT = 2;

   private BloodParticles() {
   }

   public static void reset() {
   }

   /** 攻击命中生物（PlayerAttackParticleMixin 注入调用）。 */
   public static void onAttack(Entity attacked) {
      if (!(attacked instanceof LivingEntity)) {
         return;
      }
      LivingEntity target = (LivingEntity)attacked;
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world == null) {
         return;
      }

      if (ClientConfig.bloodParticles) {
         int stateId = Block.getByBlockState(Blocks.REDSTONE_BLOCK.getDefaultState());
         int amount = AMOUNT * Math.max(1, ClientConfig.bloodMultiplier);
         for (int i = 0; i < amount; i++) {
            mc.world.addParticle(ParticleType.BLOCK_CRACK, target.x, target.y + (double)target.height - 0.75D,
                  target.z, 0.0D, 0.0D, 0.0D, stateId);
         }
      }

      // 1.0.3_27：与 Soar 的 BloodParticlesMod 对齐——只有命中实体才响，空挥不响。
      if (ClientConfig.bloodSound) {
         play(mc, target.x, target.y + (double)target.height * 0.5D, target.z);
      }
   }

   private static void play(MinecraftClient mc, double x, double y, double z) {
      mc.getSoundManager().play(new PositionedSoundInstance(new Identifier("dig.stone"),
            4.0F, 1.2F, (float)x, (float)y, (float)z));
   }
}
