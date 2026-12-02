package net.client.mixin;

import net.client.ClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 旧版潜行动画——Soar OldAnimationsMod 的「Sneak」。
 *
 * <p>1.8.9 的潜行是相机高度瞬间下降 0.08 格；旧版本（1.7 之前）会做一个短暂的过渡。
 * Soar 的做法：每帧把目标眼高往当前眼高追（下降时立刻贴合、上抬时按 0.5 的系数慢慢升），
 * 再把相机取眼高的那一次调用换成插值后的值。</p>
 */
@Mixin({GameRenderer.class})
public abstract class GameRendererSneakMixin {
   @Unique
   private float client$height;
   @Unique
   private float client$prevHeight;
   @Unique
   private float client$tickDelta;

   @Inject(method = {"transformCamera"}, at = {@At("HEAD")})
   private void client$captureTickDelta(float tickDelta, CallbackInfo ci) {
      this.client$tickDelta = tickDelta;
   }

   @Inject(method = {"renderDebugCrosshair"}, at = {@At("HEAD")})
   private void client$captureTickDeltaCrosshair(float tickDelta, CallbackInfo ci) {
      this.client$tickDelta = tickDelta;
   }

   @Inject(method = {"tick"}, at = {@At("HEAD")})
   private void client$updateEyeHeight(CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      Entity entity = mc.getCameraEntity();
      if (entity == null) {
         return;
      }
      float target = entity.getEyeHeight();
      if (this.client$height <= 0.0F) {
         // 第一帧还没初始化，直接从当前眼高起算，避免相机从 y=0 弹上来。
         this.client$height = target;
         this.client$prevHeight = target;
         return;
      }
      this.client$prevHeight = this.client$height;
      if (target < this.client$height) {
         this.client$height = target;
      } else {
         this.client$height += (target - this.client$height) * 0.5F;
      }
   }

   @Redirect(
      method = {"transformCamera"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getEyeHeight()F")
   )
   private float client$sneakEyeHeight(Entity entity) {
      if (!ClientConfig.oldSneak) {
         return entity.getEyeHeight();
      }
      return this.client$prevHeight + (this.client$height - this.client$prevHeight) * this.client$tickDelta;
   }

   @Redirect(
      method = {"renderDebugCrosshair"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getEyeHeight()F")
   )
   private float client$sneakDebugCrosshair(Entity entity) {
      return this.client$sneakEyeHeight(entity);
   }
}
