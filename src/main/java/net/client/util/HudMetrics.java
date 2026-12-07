package net.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import org.lwjgl.opengl.Display;

/**
 * 1.0.4 perf：每帧只算一次的 ScaledResolution。
 *
 * <p>1.8.9 的 {@code Window}（原版 ScaledResolution）在构造时会把 GUI 缩放重新算一遍。
 * HUD 里聊天栏、计分板、苹果皮、准星各自 {@code new Window(mc)} 一次，一帧就是
 * 4~5 个对象 + 5 次缩放计算，全部落在渲染线程上。这里按时间片缓存（默认 25ms，
 * 即每秒最多重算 40 次），既消掉了每帧的垃圾对象，GUI 缩放改动也会在一两帧内
 * 跟上，肉眼无感。</p>
 */
public final class HudMetrics {
   private static final long REFRESH_MS = 25L;

   private static Window cached;
   private static long cachedAt;
   private static int cachedWidth = -1;
   private static int cachedHeight = -1;

   private HudMetrics() {
   }

   /** 取当前可用的 Window（最多 25ms 陈旧）；分辨率变化时立即重建。 */
   public static Window window(MinecraftClient client) {
      long now = System.currentTimeMillis();
      int width = Display.getWidth();
      int height = Display.getHeight();
      if (cached == null || now - cachedAt > REFRESH_MS
            || width != cachedWidth || height != cachedHeight) {
         cached = new Window(client);
         cachedAt = now;
         cachedWidth = width;
         cachedHeight = height;
      }
      return cached;
   }

   public static int scaledWidth(MinecraftClient client) {
      return (int)window(client).getScaledWidth();
   }

   public static int scaledHeight(MinecraftClient client) {
      return (int)window(client).getScaledHeight();
   }
}
