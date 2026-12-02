package net.client.mixin;

import net.client.ClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 慢速挥动——Soar 的 {@code SlowSwingMod} 移植。
 *
 * <p>1.8.9 里手臂挥动动画的总时长由 {@code LivingEntity.getMiningSpeedMultiplier()} 决定
 * （原版 6 tick，带急迫/挖掘疲劳会略变），{@code tickHandSwing} 的两处判断都用它。这里只拦
 * 本地玩家自己的调用，直接返回设置里的时长（2~20 tick），别把别的实体的挥臂也一起拖慢。</p>
 */
@Mixin({LivingEntity.class})
public abstract class LivingEntitySlowSwingMixin {
   @Inject(
      method = {"getMiningSpeedMultiplier"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void client$slowSwing(CallbackInfoReturnable<Integer> cir) {
      if (!ClientConfig.slowSwing) {
         return;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null || mc.player == null || (Object)this != mc.player) {
         return;
      }
      int delay = ClientConfig.slowSwingDelay;
      if (delay < 2) {
         delay = 2;
      } else if (delay > 20) {
         delay = 20;
      }
      cir.setReturnValue(delay);
   }
}
