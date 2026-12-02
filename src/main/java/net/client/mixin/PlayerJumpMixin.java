package net.client.mixin;

import net.client.feature.JumpCircles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 跳跃圆环的起跳信号：只有本地玩家真正调用 jump() 才算一次起跳。 */
@Mixin({PlayerEntity.class})
public abstract class PlayerJumpMixin {
   @Inject(method = {"jump"}, at = {@At("HEAD")})
   private void client$onJump(CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc != null && (Object)this == mc.player) {
         JumpCircles.onJump();
      }
   }
}
