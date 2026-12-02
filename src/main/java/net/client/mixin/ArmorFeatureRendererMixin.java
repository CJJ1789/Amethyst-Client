package net.client.mixin;

import net.client.ClientConfig;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 旧版盔甲损坏（Soar OldAnimations 的 Armor Damage）：1.8 把两件同款盔甲的破损纹理
 * 合成一张，1.7 以前是每件单独一层。这里直接把 combineTextures() 的返回值改成开关值。
 */
@Mixin({ArmorFeatureRenderer.class})
public abstract class ArmorFeatureRendererMixin {
   @Inject(method = {"combineTextures"}, at = {@At("HEAD")}, cancellable = true)
   private void client$oldArmorDamage(CallbackInfoReturnable<Boolean> cir) {
      cir.setReturnValue(ClientConfig.oldArmor);
   }
}
