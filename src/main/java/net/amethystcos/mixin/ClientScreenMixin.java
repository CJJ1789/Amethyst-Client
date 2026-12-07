package net.amethystcos.mixin;

import net.amethystcos.AmethystSettings;
import net.amethystcos.CosmeticsAddon;
import net.amethystcos.CosmeticsConfig;
import net.amethystcos.CosmeticsScreen;
import net.amethystcos.YsmModelsScreen;
import net.client.ClientScreen;
import net.client.ui.ClientUi;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 接进 Amethyst Client 1.0.3 的设置界面：
 * <ul>
 *   <li>{@code buildGroups} 末尾往 groups 里插「饰品」分类；</li>
 *   <li>{@code label(int)} 给我们自己的 key 提供文案（中英文跟客户端界面语言走）；</li>
 *   <li>{@code rowAction(RowBox)} 拦下「打开饰品面板」那一行，换成打开 {@link CosmeticsScreen}。</li>
 * </ul>
 *
 * <p>目标类用 targets 字符串声明（remap = false），RowBox 直接按客户端类引用；
 * 三个注入都带 require = 0，客户端再改版时最多「分类不出现 / 点了没反应」，不会把启动打死。
 */
@Mixin(targets = "net.client.ClientScreen", remap = false)
public class ClientScreenMixin {

    @Inject(method = "buildGroups", at = @At("TAIL"), remap = false, require = 0)
    private void amethystcos$addGroup(CallbackInfo ci) {
        AmethystSettings.addGroup(this);
    }

    @Inject(method = "label", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void amethystcos$label(int key, CallbackInfoReturnable<String> cir) {
        String text = AmethystSettings.labelFor(key);
        if (text != null) {
            cir.setReturnValue(text);
        }
    }

    @Inject(method = "rowAction", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void amethystcos$rowAction(ClientScreen.RowBox box, CallbackInfo ci) {
        if (box == null || box.kind != 5) {
            return;
        }
        if (AmethystSettings.isYsmPanelKey(box.key)) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc == null) {
                return;
            }
            try {
                mc.setScreen(new YsmModelsScreen((Screen) (Object) this));
                ClientUi.click();
            } catch (Throwable t) {
                CosmeticsAddon.LOGGER.error("[CheatBreakerCosmetics] failed to open YSM panel", t);
            }
            ci.cancel();
            return;
        }
        if (!AmethystSettings.isOpenPanelKey(box.key)) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null) {
            return;
        }
        try {
            // 打开面板 = 要戴饰品了：启用饰品。
            CosmeticsConfig.enabled = true;
            mc.setScreen(new CosmeticsScreen((Screen) (Object) this));
            ClientUi.click();
        } catch (Throwable t) {
            CosmeticsAddon.LOGGER.error("[CheatBreakerCosmetics] failed to open cosmetics panel", t);
        }
        ci.cancel();
    }
}
