package net.amethystcos.mixin;

import net.amethystcos.render.CosmeticRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 受击残影（{@code net.client.util.AfterimageRenderer}）是把玩家模型重画几遍做出来的，
 * 而本模组的翅膀/帽子挂在 {@code PlayerEntityModel#render} 的 TAIL 上，于是也被一起画进残影：
 * 外扩外壳一层层叠起来，脑袋上就浮出一圈光环。
 *
 * <p>这里在 {@code renderAll} 的进出各打一个标记，残影期间饰品整体跳过，残影恢复成纯剪影。
 * 客户端类不在编译期依赖里，所以用 {@code targets} 字符串 + {@code remap = false}。
 */
@Mixin(targets = "net.client.util.AfterimageRenderer", remap = false)
public class AfterimageRendererMixin {

    @Inject(method = "renderAll", at = @At("HEAD"), remap = false, require = 0)
    private static void amethystcos$beforeAfterimage(CallbackInfo ci) {
        CosmeticRenderer.setRenderingAfterimage(true);
    }

    @Inject(method = "renderAll", at = @At("RETURN"), remap = false, require = 0)
    private static void amethystcos$afterAfterimage(CallbackInfo ci) {
        CosmeticRenderer.setRenderingAfterimage(false);
    }
}
