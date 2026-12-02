package net.client.feature;

import net.minecraft.entity.LivingEntity;

/** 战斗类功能的统一 tick 入口：先确认「目标真的死亡」，再分发给击杀特效。 */
public final class CombatFeatures {
   private CombatFeatures() {
   }

   public static void tick() {
      CombatTarget.update();
      LivingEntity dead = CombatTarget.consumeDeath();
      if (dead != null) {
         KillEffects.onDeath(dead);
      }
   }

   /** 切世界/回放结束时的清理。 */
   public static void reset() {
      CombatTarget.reset();
      BloodParticles.reset();
      JumpCircles.reset();
      ClickEffects.reset();
   }
}
