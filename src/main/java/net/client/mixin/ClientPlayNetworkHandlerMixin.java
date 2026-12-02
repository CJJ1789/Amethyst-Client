package net.client.mixin;

import net.client.feature.ClientBrand;
import net.client.feature.CombatFeatures;
import net.client.feature.KillEffects;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.util.PacketByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端品牌伪装（Soar ClientSpooferMod）。
 *
 * <p>进服时 {@code onGameJoin} 会构造 {@code MC|Brand} 包：</p>
 * <pre>new CustomPayloadC2SPacket("MC|Brand", new PacketByteBuf(...).writeString(ClientBrandRetriever.getClientModName()))</pre>
 * <p>这里只拦 {@code writeString} 这一次调用，把品牌换成 vanilla/FML；选 Legacy Fabric
 * 时直接走原值，等价于关掉功能。</p>
 */
@Mixin({ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerMixin {
   @Redirect(
      method = {"onGameJoin"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/PacketByteBuf;writeString(Ljava/lang/String;)Lnet/minecraft/util/PacketByteBuf;"
      )
   )
   private PacketByteBuf client$spoofBrand(PacketByteBuf buf, String brand) {
      String spoofed = ClientBrand.spoofedBrand();
      return buf.writeString(spoofed == null ? brand : spoofed);
   }

   /** 进新世界/新服务器时清掉上一次的击杀目标、待确认受击音效和圆环。 */
   @Inject(method = {"onGameJoin"}, at = {@At("TAIL")})
   private void client$resetCombatFeatures(CallbackInfo ci) {
      CombatFeatures.reset();
      KillEffects.onWorldLoad();
   }
}
