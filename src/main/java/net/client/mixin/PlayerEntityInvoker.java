package net.client.mixin;

import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** closeHandledScreen() 是 protected，物品栏里用鼠标关界面时需要一个调用入口。 */
@Mixin(PlayerEntity.class)
public interface PlayerEntityInvoker {
   @Invoker("closeHandledScreen")
   void client$closeHandledScreen();
}
