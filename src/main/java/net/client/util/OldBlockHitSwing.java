package net.client.util;

import net.client.ClientConfig;
import net.client.mixin.LivingEntitySwingAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;

public final class OldBlockHitSwing {
   private OldBlockHitSwing() {
   }

   public static void keepAlive(MinecraftClient mc) {
      keepAlive(mc, false);
   }

   /**
    * @param replayContext 回放/导出时没有真实右键和准星，不能再要求 useKey/result，
    *                      否则快照里的 FLAG_USING_ITEM 永远无法变成格挡挥刀动画。
    */
   public static void keepAlive(MinecraftClient mc, boolean replayContext) {
      if (mc != null && ClientConfig.blockHitAnim) {
         PlayerEntity player = mc.player;
         if (player != null) {
            boolean useInput = replayContext
                  || (mc.options != null && mc.options.useKey.isPressed()
                  && mc.result != null && mc.result.type == BlockHitResult.Type.BLOCK);
            if (player.isUsingItem() && useInput) {
               int fullTicks = ((LivingEntitySwingAccessor)player).client$swingDuration();
               int halfTicks = Math.max(1, fullTicks / 2);
               boolean notStarted = !player.handSwinging || player.handSwingTicks < 0;
               boolean pastHalf = player.handSwingTicks >= halfTicks;
               if (notStarted || pastHalf) {
                  player.handSwingTicks = -1;
                  player.handSwinging = true;
               }
            }
         }
      }
   }
}
