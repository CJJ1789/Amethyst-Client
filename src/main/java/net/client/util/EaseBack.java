package net.client.util;

/** Soar 的 {@code EaseBackIn}：380ms 内从 0 冲到目标并略微过冲，再回落到目标。 */
public final class EaseBack {
   private final long duration;
   private final float target;
   private final long start;

   public EaseBack(long duration, float target) {
      this.duration = duration;
      this.target = target;
      this.start = System.currentTimeMillis();
   }

   public float get() {
      long elapsed = System.currentTimeMillis() - this.start;
      if (elapsed >= this.duration) {
         return this.target;
      }
      float t = (float)elapsed / (float)this.duration;
      // easeOutBack：c1 = 1.70158, c3 = c1 + 1
      float c1 = 1.70158F;
      float c3 = c1 + 1.0F;
      float v = 1.0F + c3 * (float)Math.pow((double)(t - 1.0F), 3.0D) + c1 * (float)Math.pow((double)(t - 1.0F), 2.0D);
      return this.target * v;
   }
}
