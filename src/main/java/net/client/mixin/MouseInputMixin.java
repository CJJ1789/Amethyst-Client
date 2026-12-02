package net.client.mixin;

import net.client.ClientConfig;
import net.client.input.RawInputSupport;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 「原始鼠标输入」的**回退路径**，只在真正的 raw 输入接管失败时生效。
 *
 * <p>真 raw 输入由 {@link net.client.input.RawMouseInput} 覆写 {@code updateMouse()} 实现
 * （走 JInput 直读设备增量，移植自 awruff/RawMouseInput）。它接管后
 * {@code MouseInput#updateMouse} 不会被调用，所以这里的曲线调整不会重复叠加。
 *
 * <p>只有当平台/驱动不支持 JInput（Linux/macOS、或有安全软件拦截 DirectInput）时，
 * 才沿用旧方案：跳过原版灵敏度三次曲线（g = f^3 * 8），改成线性（g = f * 2）。
 * 这样「原始鼠标输入」在这些平台上至少还有改善手感的作用，而不是变成空开关。
 */
@Mixin({MouseInput.class})
public class MouseInputMixin {
   @Shadow
   public int x;
   @Shadow
   public int y;

   @Inject(method = {"updateMouse"}, at = {@At("RETURN")})
   private void client$rawMouseFallback(CallbackInfo ci) {
      if (!ClientConfig.rawInput || RawInputSupport.isRawActive()) {
         return;
      }
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null || mc.options == null) {
         return;
      }
      float f = mc.options.sensitivity * 0.6F + 0.2F;
      if (f <= 0.0F) {
         return;
      }
      // 原版曲线 g = f^3 * 8；回退模式目标 g = f * 2；比值 = 1 / (4 * f^2)
      float ratio = 1.0F / (4.0F * f * f);
      this.x = Math.round(this.x * ratio);
      this.y = Math.round(this.y * ratio);
   }
}
