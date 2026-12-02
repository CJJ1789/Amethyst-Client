package net.client.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 物品栏居中要改 guiLeft（1.8.9 的 x）和界面宽度，这两个都是 protected。 */
@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
   @Accessor("x")
   int client$getX();

   @Accessor("x")
   void client$setX(int x);

   @Accessor("backgroundWidth")
   int client$getBackgroundWidth();
}
