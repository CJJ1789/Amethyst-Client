package net.client.feature;

import net.client.mixin.LivingEntityDeadAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

/**
 * 击杀判定：记录准星下的生物，以及本地玩家最近打过谁。
 *
 * <p>1.0.4 修正（开启击杀特效后，村民没死也一直冒血）：旧实现只看「准星指向的生物从
 * 世界实体表里消失」，而村民被别的实体替换、区块重载、被服务端移除时都会从表里消失，
 * 于是每消失一次就当作一次击杀。现在必须同时满足：</p>
 * <ol>
 *   <li>该实体真的收到过死亡状态（{@code EntityLivingBase.dead}，服务端在死亡时下发的
 *       {@code EntityStatusS2CPacket(3)} 才会把它置真）——这是「确认死亡」的正向信号；</li>
 *   <li>本地玩家在最近 10 秒内亲手打过它——避免「只是盯着别人打死/走丢的村民」也算自己的击杀。</li>
 * </ol>
 */
public final class CombatTarget {
   /** 最近打过的实体保留时长（tick），10 秒足够覆盖一次连击 + 坠落补刀。 */
   private static final int HIT_MEMORY_TICKS = 200;
   /** 记录最近 4 个被打过的实体，避免连续切目标时把真正的击杀覆盖掉。 */
   private static final int HIT_SLOTS = 4;

   private static LivingEntity target;
   private static int tick;
   private static final LivingEntity[] hits = new LivingEntity[HIT_SLOTS];
   private static final int[] hitTicks = new int[HIT_SLOTS];
   private static int hitCursor;

   private CombatTarget() {
   }

   public static void reset() {
      target = null;
      tick = 0;
      hitCursor = 0;
      for (int i = 0; i < HIT_SLOTS; i++) {
         hits[i] = null;
         hitTicks[i] = 0;
      }
   }

   /** 每 tick 取准星指向的生物；指向方块/空气时保留上一个目标（和 Soar 一致）。 */
   public static void update() {
      tick++;
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null) {
         return;
      }
      Entity entity = mc.targetedEntity;
      if (entity instanceof LivingEntity) {
         target = (LivingEntity)entity;
      }
   }

   /** 本地玩家真的出手打了这个实体（由攻击注入调用）。 */
   public static void markHit(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return;
      }
      hits[hitCursor] = (LivingEntity)entity;
      hitTicks[hitCursor] = tick;
      hitCursor = (hitCursor + 1) % HIT_SLOTS;
   }

   private static boolean wasHitRecently(LivingEntity entity) {
      for (int i = 0; i < HIT_SLOTS; i++) {
         if (hits[i] == entity && tick - hitTicks[i] >= 0 && tick - hitTicks[i] <= HIT_MEMORY_TICKS) {
            return true;
         }
      }
      return false;
   }

   private static void forget(LivingEntity entity) {
      for (int i = 0; i < HIT_SLOTS; i++) {
         if (hits[i] == entity) {
            hits[i] = null;
         }
      }
   }

   /**
    * 目标确实死亡时返回它一次，并把内部目标清空。
    *
    * <p>判定的四重条件：已不在世界实体表、真的收到过死亡状态、10 格内、最近被本地玩家打过。
    * 还没被移出实体表但已经 {@code dead} 的，会继续保留目标，等移除包到了再触发。</p>
    */
   public static LivingEntity consumeDeath() {
      LivingEntity current = target;
      if (current == null) {
         return null;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world == null || mc.player == null) {
         target = null;
         return null;
      }
      if (mc.world.entities.contains(current)) {
         // 还在实体表里（活着，或正处于死亡动画）：继续留着目标，等移除包到了再判定。
         return null;
      }
      if (!((LivingEntityDeadAccessor)(Object)current).client$isDead()) {
         // 没收到过死亡状态却消失了，只是区块/服务端的普通移除，不是击杀。
         target = null;
         forget(current);
         return null;
      }
      if (mc.player.squaredDistanceTo(current.x, mc.player.y, current.z) >= 100.0D) {
         target = null;
         forget(current);
         return null;
      }
      if (mc.player.ticksAlive <= 3) {
         // 刚进世界的前 3 tick 不判击杀，但目标还是要清掉，否则过几 tick 会补一次假特效。
         target = null;
         forget(current);
         return null;
      }
      target = null;
      forget(current);
      if (!wasHitRecently(current)) {
         return null;
      }
      return current;
   }

   public static LivingEntity current() {
      return target;
   }

   public static void clear() {
      reset();
   }
}
