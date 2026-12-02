package net.client.mixin;

import net.client.ClientConfig;
import net.client.ClientScreen;
import net.client.feature.AppleSkinOverlay;import net.client.feature.Breadcrumbs;
import net.client.feature.CombatFeatures;
import net.client.feature.JumpCircles;
import net.client.input.RawInputSupport;
import net.client.util.AfterimageHandler;
import net.client.util.FreelookHandler;
import net.client.util.OldBlockHitSwing;
import net.client.replay.ReplayClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.block.Blocks;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.player.ClientPlayerEntity;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
public class MinecraftClientMixin {
   @Shadow
   private Screen currentScreen;
   @Shadow
   private int width;
   @Shadow
   private int height;
   @Shadow
   private ClientPlayerEntity player;
   @Shadow
   private GameOptions options;
   @Shadow
   private int attackCooldown;
   @Shadow
   public net.minecraft.client.world.ClientWorld world;
   @Shadow
   public net.minecraft.client.particle.ParticleManager particleManager;
   @Shadow
   public BlockHitResult result;
   @Unique
   private boolean client$shiftWasDown;

   @Shadow
   public void setScreen(Screen screen) {
   }

   // 1.0.3_18：点击特效的注入点搬到了 Screen.handleMouse() 的 HEAD（见 ScreenMixin）。
   // 原来这里挂在 tick() 里 currentScreen.handleMouse() 那个 INVOKE 上，而那段循环只在
   // currentScreen == null || passEvents 时执行 —— 开着界面时根本走不到，所以一直不生效。

   /**
    * 1.0.1_16：原版 getMaxFramerate() 在「没有世界但有界面」（标题界面、各种菜单）时硬编码返回 30，
    * 导致主菜单只有 30 帧、鼠标移动一顿一顿。这里直接放行到玩家自己设的上限（不设上限则不限制）。
    */
   @Inject(
      method = {"getMaxFramerate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void client$unlockMenuFps(CallbackInfoReturnable<Integer> cir) {
      if (this.options != null) {
         cir.setReturnValue(this.options.maxFramerate);
      }
   }

   /**
    * 攻击延迟修复（Soar HitDelayFixMod）：每次点击前把 {@code leftClickCounter}
    * （Yarn 里叫 attackCooldown）清零。原版这个计数器会在攻击后压 10 tick，导致连点
    * 时中间有几下完全打不出去；清零后每一 tick 的点击都能生效。
    * 和 Soar 一样只做这一处，不看命中结果。
    */
   @Inject(
      method = {"doAttack"},
      at = {@At("HEAD")}
   )
   private void client$attackGuard(CallbackInfo ci) {
      // 原来客户端就一直在清，这里不再单独给开关，行为和旧实现合并。
      this.attackCooldown = 0;

   }

   /**
    * 动态模糊（累积缓冲模式）：Soar 在 updateDisplay 起点调 glAccum。
    * 这个时机主 framebuffer 已经 blit 到后缓冲、还没 swap，所以累积的是整帧合成图。
    */
   @Inject(
      method = {"updateDisplay"},
      at = {@At("HEAD")}
   )
   private void client$motionBlurAccum(CallbackInfo ci) {
      net.client.feature.MotionBlur.applyAccum();
   }

   @Inject(
      method = {"handleBlockBreaking"},
      at = {@At("HEAD")}
   )
   private void client$oldBlockHitSwing(boolean breaking, CallbackInfo ci) {
      if (breaking) {
         OldBlockHitSwing.keepAlive((MinecraftClient)(Object)this);
      }
      // Soar OldAnimations 的 Pushing：按住右键（举盾/吃东西）同时挖方块时，
      // 每一帧都重新起手，手臂不停挥（1.7 的观感），并持续喷方块碎屑。
      if (!ClientConfig.oldPush || !breaking || this.player == null || this.world == null || this.options == null) {
         return;
      }
      if (this.result == null || this.result.type != BlockHitResult.Type.BLOCK) {
         return;
      }
      if (!this.options.useKey.isPressed() || !this.player.abilities.allowModifyWorld) {
         return;
      }
      BlockPos pos = this.result.getBlockPos();
      if (this.world.getBlockState(pos).getBlock() == Blocks.AIR) {
         return;
      }
      this.particleManager.addBlockBreakingParticles(pos, this.result.direction);
      if (!this.player.handSwinging || this.player.handSwingTicks >= 3 || this.player.handSwingTicks < 0) {
         this.player.handSwingTicks = -1;
         this.player.handSwinging = true;
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void client$onTick(CallbackInfo ci) {
      ClientConfig.ensureLoaded();
      ClientConfig.flushIfDirty();
      boolean shiftDown = Keyboard.isKeyDown(54);
      if (shiftDown && !this.client$shiftWasDown) {
         if (this.currentScreen instanceof ClientScreen) {
            this.setScreen(null);
         } else if (this.currentScreen == null || this.currentScreen instanceof TitleScreen) {
            this.setScreen(new ClientScreen());
         }
      }

      this.client$shiftWasDown = shiftDown;
      RawInputSupport.update((MinecraftClient) (Object) this);
      AfterimageHandler.tick();
      CombatFeatures.tick();
      JumpCircles.tick();
      Breadcrumbs.tick();
      AppleSkinOverlay.tick();
      if (ReplayClient.isReplayActive() || ReplayClient.isReplayCaptureActive()) {
         OldBlockHitSwing.keepAlive((MinecraftClient)(Object)this, true);
      }
      FreelookHandler.tick();

      if (ClientConfig.autoSprint
         && this.currentScreen == null
         && this.player != null
         && this.options != null
         && this.options.forwardKey.isPressed()
         && !this.player.isSneaking()
         && this.player.getHungerManager().getFoodLevel() > 6) {
         this.player.setSprinting(true);
      }
   }
}
