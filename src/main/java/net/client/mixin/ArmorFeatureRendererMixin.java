package net.client.mixin;

import net.client.ClientConfig;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 26.12.06_3：护甲/玩家身上的附魔光效换色。
 *
 * <p>物品栏、掉落物、手持物的光效走 {@code ItemRenderer.renderGlint}，那边已经由
 * {@link ItemRendererMixin} 接管；但穿在身上的护甲是 {@code ArmorFeatureRenderer.renderGlint}
 * 自己画的一层四边形，不经过 ItemRenderer，所以之前改了颜色护甲还是原版紫色。</p>
 *
 * <p>这个方法里 {@code GlStateManager.color} 被调用两次：第 0 次把底色定成
 * {@code 0.5/0.5/0.5}，第 1 次才是真正上光效的紫色 {@code 0.38/0.19/0.608}（原版常量
 * 0.5*0.76、0.25*0.76、0.8*0.76）。这里只接管第 1 次，其余保持原样，避免把收尾的
 * 颜色复位也改掉。</p>
 */
@Mixin(
   value = {ArmorFeatureRenderer.class},
   priority = 1200
)
public abstract class ArmorFeatureRendererMixin {
   @Redirect(
      method = {"renderGlint"},
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/GlStateManager;color(FFFF)V",
         ordinal = 1
      )
   )
   private static void client$armorGlintColor(float r, float g, float b, float a) {
      if (ClientConfig.customGlint) {
         int argb = ClientConfig.glintColor;
         com.mojang.blaze3d.platform.GlStateManager.color(
               ((argb >> 16) & 0xFF) / 255f, ((argb >> 8) & 0xFF) / 255f,
               (argb & 0xFF) / 255f, a);
         return;
      }
      com.mojang.blaze3d.platform.GlStateManager.color(r, g, b, a);
   }
}
