package net.client.util;

/**
 * Soar 的 {@code SimpleAnimation + AnimationUtils.calculateCompensation} 原样移植。
 * 单独抽出来是因为方块覆盖的滑入、热键栏的选中框、物品栏的缩放三处用的是同一套手感：
 * 速度按「每秒 50 单位」折算，差值小于 speed 时直接吸附到目标，不会无限逼近。
 */
public final class Anim {
   private float value;
   private long lastMs;

   public Anim() {
      this(0.0F);
   }

   public Anim(float value) {
      this.value = value;
      this.lastMs = System.currentTimeMillis();
   }

   public void set(float target, double speed) {
      long currentMs = System.currentTimeMillis();
      long delta = currentMs - this.lastMs;
      this.lastMs = currentMs;
      if (speed > 28.0D) {
         speed = 28.0D;
      }
      double step = speed == 0.0D ? 0.0D : Math.abs(target - this.value) * 0.35F / (10.0D / speed);
      float diff = this.value - target;
      double add = delta * (step / 50.0D);
      if (diff > step) {
         this.value = this.value - add > target ? (float)((double)this.value - add) : target;
      } else if (diff < -step) {
         this.value = this.value + add < target ? (float)((double)this.value + add) : target;
      } else if (Math.abs(this.value - target) < 0.03F) {
         this.value = target;
      }
   }

   public float get() {
      return this.value;
   }

   public void setValue(float value) {
      this.value = value;
   }
}
