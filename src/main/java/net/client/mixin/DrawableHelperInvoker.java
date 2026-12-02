package net.client.mixin;

import net.minecraft.client.gui.DrawableHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * AppleSkin 需要按 GUI 图标表（{@code textures/gui/icons.png}）的 UV 直接贴图，
 * 而 {@code drawTexture(IIIIII)} 是 DrawableHelper 的实例方法，InGameHud 只是继承。
 */
@Mixin(DrawableHelper.class)
public interface DrawableHelperInvoker {
   @Invoker("drawTexture")
   void client$drawTexture(int x, int y, int u, int v, int width, int height);
}
