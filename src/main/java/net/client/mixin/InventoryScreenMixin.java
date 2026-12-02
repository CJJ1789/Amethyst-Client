package net.client.mixin;

import net.client.ClientConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 「阻止药水效果移屏」：原版身上有药水效果时 {@code applyStatusEffectOffset()}
 * 会把整个界面往左推 124px 给药水图标让位，开了这个开关就永远居中（Soar 的同名功能）。
 */
@Mixin({InventoryScreen.class})
public abstract class InventoryScreenMixin {
   @Inject(method = {"applyStatusEffectOffset"}, at = {@At("HEAD")}, cancellable = true)
   private void client$preventPotionShift(CallbackInfo ci) {
      if (ClientConfig.invPreventPotion) {
         Screen self = (Screen)(Object)this;
         int bgWidth = ((HandledScreenAccessor)(Object)this).client$getBackgroundWidth();
         ((HandledScreenAccessor)(Object)this).client$setX((self.width - bgWidth) / 2);
         ci.cancel();
      }
   }
}
