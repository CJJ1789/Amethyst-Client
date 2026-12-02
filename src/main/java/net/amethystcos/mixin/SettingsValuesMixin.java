package net.amethystcos.mixin;

import net.amethystcos.AmethystSettings;
import net.amethystcos.CosmeticsConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 开关的两条通路：绘制开关走 {@code isOn}，点击走 {@code toggle}。
 *
 * <p>Amethyst 1.0.2 起把设置的取值/写入集中到了 {@code net.client.settings.SettingsValues}
 * 的静态方法（按 key 分派），所以只要在方法头上把我们的 key 截下来，
 * 「启用饰品 / 显示他人饰品」两行就完全像客户端自己的开关一样工作，不需要改 ClientScreen。
 *
 * <p>目标类不是 MC 的映射类，全部 remap = false；require = 0 保证客户端改签名时不影响启动。
 */
@Mixin(targets = "net.client.settings.SettingsValues", remap = false)
public class SettingsValuesMixin {

    @Inject(method = "isOn", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void amethystcos$isOn(int key, CallbackInfoReturnable<Boolean> cir) {
        Boolean on = AmethystSettings.toggleState(key);
        if (on != null) {
            cir.setReturnValue(on);
        }
    }

    @Inject(method = "toggle", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void amethystcos$toggle(int key, CallbackInfo ci) {
        if (AmethystSettings.toggle(key)) {
            CosmeticsConfig.save();
            ci.cancel();
        }
    }
}
