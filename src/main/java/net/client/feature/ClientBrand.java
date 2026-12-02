package net.client.feature;

import net.client.ClientConfig;

/**
 * 客户端品牌伪装——Soar 的 ClientSpooferMod 移植。
 *
 * <p>1.8.9 进服时客户端会发一条 {@code MC|Brand} 自定义包，内容是
 * {@code ClientBrandRetriever.getClientModName()}（Fabric 下就是 {@code fabric}）。
 * Soar 的做法是把这个包里的品牌字符串换掉：</p>
 * <ul>
 *    <li><b>Vanilla</b> → {@code vanilla}；</li>
 *    <li><b>Forge</b> → {@code FML}（老服务端的反作弊看到 FML 会按 Forge 客户端对待）；</li>
 *    <li><b>Legacy Fabric（不伪装）</b> → 原样发送（等于关掉这个功能）。</li>
 * </ul>
 * <p>只改包里的字符串，不动 {@code ClientBrandRetriever} 本身，所以 F3 调试屏里的
 * 品牌仍然是真实的，不影响排查问题。</p>
 */
public final class ClientBrand {
   public static final int VANILLA = 0;
   public static final int FORGE = 1;
   public static final int LEGACY_FABRIC = 2;

   private ClientBrand() {
   }

   /** @return 需要写进 MC|Brand 包的字符串；null 表示沿用原值。 */
   public static String spoofedBrand() {
      switch (ClientConfig.brandMode) {
         case VANILLA:
            return "vanilla";
         case FORGE:
            return "FML";
         default:
            return null;
      }
   }
}
