package net.client.mixin;

import net.minecraft.item.FoodItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 苹果皮肤要判断「这块食物是不是带负面效果」，原版把药水 id 藏在 FoodItem 里没有 getter。 */
@Mixin(FoodItem.class)
public interface FoodItemAccessor {
   @Accessor("statusEffectId")
   int client$statusEffectId();
}
