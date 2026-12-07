package net.client.mixin;

import java.util.ArrayList;
import java.util.List;
import net.client.ClientConfig;
import net.client.feature.AppleSkinOverlay;
import net.client.feature.ModernHotbar;
import net.client.util.HudFill;
import net.client.util.HudTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {InGameHud.class},
   priority = 1200
)
public class InGameHudMixin {
   /** 原版受击/回血时的心形闪动计时器（1.8.9 InGameHud#heartJumpEndTick）。 */
   @Shadow
   private long heartJumpEndTick;

   /**
    * 「关闭受击闪烁」：原版在掉血/回血时把 heartJumpEndTick 设成 ticks + 20/+10，
    * 之后 renderStatusBars 里的 bl 就会让心形左右抖动并叠加闪白的那一帧。
    * 该开关开启时每帧先把计时器清零，bl 恒为 false，血条就不再闪。
    */
   @Inject(method = {"renderStatusBars"}, at = {@At("HEAD")}, require = 1)
   private void client$noHeartBlink(Window window, CallbackInfo ci) {
      if (ClientConfig.hurtBlinkOff) {
         this.heartJumpEndTick = 0L;
      }
   }
   /** 苹果皮肤：饥饿条画完之后在同一坐标系叠加「吃完这块食物」的预览。 */
   /**
    * 苹果皮：画在整帧 HUD 的最后（原版饥饿条之后），并且只在有状态条的生存/冒险模式里画。
    * 之前挂在 renderStatusBars 的 TAIL 上，一旦注入点没落到方法体（或被别的 HUD 重写挡住）
    * 就完全不执行，所以改到必定会跑的 render 尾部。
    */
   @Inject(method = {"render"}, at = {@At("TAIL")})
   private void client$appleSkin(float tickDelta, CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!ClientConfig.appleSkin || mc == null || mc.player == null) {
         return;
      }
      if (mc.interactionManager == null || !mc.interactionManager.hasStatusBars()) {
         return;
      }
      AppleSkinOverlay.render((InGameHud)(Object)this, net.client.util.HudMetrics.window(mc),
            ((InGameHudAccessor)(Object)this).client$ticks());
   }

   /** 关掉 Tab 后由 HUD 每帧推进收起动画（Tab render 本身不会再被调用）。 */
   @Inject(method = {"render"}, at = {@At("TAIL")})
   private void client$tabPanelFade(float tickDelta, CallbackInfo ci) {
      net.client.util.TabPanel.tickClosed(System.currentTimeMillis());
   }

   /**
    * 1.0.5：药水效果 HUD。
    *
    * <p>1.8.9 原版 HUD 没有药水效果列表（只有物品栏界面里有），所以这里不是
    * 「替换原版」，而是新增一层；样式与聊天栏 / 计分板共用 HudTheme 的九种面板。</p>
    */
   @Inject(method = {"render"}, at = {@At("TAIL")})
   private void client$potionHud(float tickDelta, CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc != null && mc.player != null) {
         net.client.feature.PotionHud.render(mc, net.client.util.HudMetrics.window(mc));
      }
   }

   /** 1.0.7：连击 / CPS / 指南针 / 按键显示（同样在 HUD 最上层绘制）。 */
   @Inject(method = {"render"}, at = {@At("TAIL")})
   private void client$extrasHud(float tickDelta, CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc != null && mc.player != null) {
         net.client.feature.HudExtras.render(mc, net.client.util.HudMetrics.window(mc));
      }
   }

   /** 26.12.06：护甲/手持物品耐久 + FPS 显示。 */
   @Inject(method = {"render"}, at = {@At("TAIL")})
   private void client$statsHud(float tickDelta, CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc != null && mc.player != null) {
         net.client.feature.HudStats.render(mc, net.client.util.HudMetrics.window(mc));
      }
   }

   /** 现代热键栏：整条原版热键栏（底板 + 物品 + 数量）都换成自绘版本。 */
   @Inject(method = {"renderHotbar"}, at = {@At("HEAD")}, cancellable = true)
   private void client$modernHotbar(Window window, float tickDelta, CallbackInfo ci) {
      if (ClientConfig.modernHotbar) {
         ModernHotbar.render((InGameHud)(Object)this, window, tickDelta);
         ci.cancel();
      }
   }

   /**
    * 经验条：以前「现代热键栏」会无条件把它取消掉（Bug），现在改成由
    * 「热键栏 → 状态条显示 → 经验条」这个开关控制，默认显示。
    */
   @Inject(method = {"renderExperienceBar"}, at = {@At("HEAD")}, cancellable = true)
   private void client$expBarToggle(Window window, int x, CallbackInfo ci) {
      if (!ClientConfig.statusExp) {
         ci.cancel();
      }
   }

   /* ------------------------------------------------------------------ */
   /* 26.12.06_5：血条 / 饥饿条 / 护甲条 / 氧气条 的独立开关              */
   /*                                                                      */
   /* renderStatusBars 是一个大方法，四条都在里面画。原版自己用 Profiler  */
   /* 把它们分成了 armor / health / food / mountHealth / air 五段，这里接 */
   /* 管 push / swap 记下当前段名，再把每一笔 drawTexture 按段决定画不画。 */
   /* ------------------------------------------------------------------ */

   @Unique
   private static String client$statusSection = "";

   @Unique
   private static boolean client$statusHidden() {
      // 26.12.06_7：不再用「全部隐藏」总开关做闸门——每个条自己说了算，
      // 开哪一项就只隐藏哪一项。
      String section = client$statusSection;
      if ("armor".equals(section)) {
         return !ClientConfig.statusArmor;
      }
      if ("health".equals(section) || "mountHealth".equals(section)) {
         return !ClientConfig.statusHealth;
      }
      if ("food".equals(section)) {
         return !ClientConfig.statusFood;
      }
      if ("air".equals(section)) {
         return !ClientConfig.statusAir;
      }
      return false;
   }

   @Redirect(
      method = {"renderStatusBars"},
      at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/profiler/Profiler;push(Ljava/lang/String;)V"),
      require = 0
   )
   private void client$statusPush(net.minecraft.util.profiler.Profiler profiler, String name) {
      client$statusSection = name;
      profiler.push(name);
   }

   @Redirect(
      method = {"renderStatusBars"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V"),
      require = 0
   )
   private void client$statusSwap(net.minecraft.util.profiler.Profiler profiler, String name) {
      client$statusSection = name;
      profiler.swap(name);
   }

   @Redirect(
      method = {"renderStatusBars"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/hud/InGameHud;drawTexture(IIIIII)V"),
      require = 0
   )
   private static void client$statusTexture(InGameHud hud, int x, int y, int u, int v,
         int w, int h) {
      if (client$statusHidden()) {
         return;
      }
      hud.drawTexture(x, y, u, v, w, h);
   }

   /** 现代热键栏下隐藏「手持物品名称」提示（Soar 的 EventRenderTooltip 取消）。 */
   @Inject(method = {"renderHeldItemName"}, at = {@At("HEAD")}, cancellable = true)
   private void client$modernHotbarTooltip(Window window, CallbackInfo ci) {
      if (ClientConfig.modernHotbar) {
         ci.cancel();
      }
   }

   @Redirect(
      method = {"renderScoreboardObjective"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameHud;fill(IIIII)V"
      )
   )
   private static void client$scoreboardBackground(int x1, int y1, int x2, int y2, int color) {
      // 1.0.3_28：默认面板下直接用「计分板背景颜色」，不再有背景开关/透明度滑块。
      color = ClientConfig.scoreboardBgColor;

      HudFill.fill(x1, y1, x2, y2, color);
   }

   @Inject(
      method = {"renderScoreboardObjective"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0
   )
   private void client$hideScoreboard(ScoreboardObjective objective, Window window, CallbackInfo ci) {
      if (ClientConfig.hideScoreboard) {
         ci.cancel();
         return;
      }

      // 1.0.1：自定义计分板由下面的渲染器接管，这里直接取消原版绘制，避免
      // 两套计分板叠在一起；仍然尊重「隐藏计分板」开关。
      // 1.0.5：位置改成始终由 HudLayout 决定（默认值 = 原版位置），所以原版这条
      // 渲染路径始终要让位；否则同一块计分板会出现两份。
      ci.cancel();
   }

   /**
    * 现代字体接管后，原版计分板文字色 0x20FFFFFF 的 alpha 会再乘一次字体图集的
    * 抗锯齿 alpha，看起来像被整块稀释。只在计分板这条渲染路径里把文字 alpha
    * 抬到 FF；其它 HUD 颜色不受影响。
    */
   @Redirect(
      method = {"renderScoreboardObjective"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/font/TextRenderer;draw(Ljava/lang/String;III)I"
      ),
      require = 0
   )
   private int client$hideRedNumbers(TextRenderer fontRenderer, String text, int x, int y, int color) {
      if (ClientConfig.hideScoreNumbers && text != null && text.startsWith("§c")) {
         return 0;
      }

      return fontRenderer.draw(text, x, y, color);
   }

   /* ------------------------------------------------------------------ */
   /* 1.0.4 perf：自定义计分板缓存                                        */
   /*                                                                     */
   /* 原来是每帧重建 rows、split 文本、Team.decorateName、对每行调两次     */
   /* getStringWidth，再加若干 ArrayList/String[] 垃圾。计分板内容一秒最多 */
   /* 变几次，没必要每帧算一遍。这里把「构建 + 量宽」按 100ms 节流，并把   */
   /* 每行左右两列的宽度一起缓存，绘制阶段只剩下 font.draw。              */
   /* ------------------------------------------------------------------ */

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void client$renderCustomScoreboardEarly(float tickDelta, CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!ClientConfig.hideScoreboard
            && mc != null && mc.world != null && mc.player != null
            && !mc.options.hudHidden) {
         ScoreboardObjective objective = mc.world.getScoreboard().getObjectiveForSlot(1);
         net.client.feature.ScoreboardHud.render(objective, net.client.util.HudMetrics.window(mc));
      }
   }

   @Inject(
      method = {"showCrosshair"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void client$hideVanillaCrosshair(CallbackInfoReturnable<Boolean> cir) {
      if (ClientConfig.customCrosshair) {
         cir.setReturnValue(false);
      }
   }

   /* 1.0.5 修：开自定义准星后准星整个消失。
    *
    * 1.0.4 的「批量顶点」版本自己起了 Tessellator + POSITION_COLOR 直接画，
    * 和原版 DrawableHelper.fill 的混合/纹理状态不一样：在带光影（或某些 GL 状态
    * 残留）时这批发出去的四边形被丢掉，而原版准星又已经被 showCrosshair 关掉，
    * 结果就是「一个准星都看不到」。
    *
    * 现在改回叠两层保险：
    *  1) 掩码解析仍然缓存（split 每帧一次是白给的垃圾），并且容忍非法掩码
    *     （行数不足 9 补齐、超过 9 居中裁剪、整块为空则用默认十字），
    *     不再因为长度不对就直接 return 什么都不画；
    *  2) 绘制走 DrawableHelper.fill（原版 fill，状态自洽），但把同一行里连续的
    *     格子合并成一段，通常一行只有 1~3 段，比逐像素 81 次少一个数量级。
    */
   private static String crosshairMaskSource;
   private static String[] crosshairMaskRows = new String[0];
   /** 同一行里连续亮格合并后的区间：每行最多 5 段（起始列、结束列）。 */
   private static final int[][] crosshairRuns = new int[9][10];
   private static final int[] crosshairRunCount = new int[9];
   private static final String CROSSHAIR_FALLBACK =
         "000010000/000010000/000010000/000010000/111111111/000010000/000010000/000010000/000010000";

   private static void client$parseCrosshair(String mask) {
      String src = mask == null || mask.trim().isEmpty() ? CROSSHAIR_FALLBACK : mask;
      String[] raw = src.split("/");
      String[] rows = new String[9];
      for (int r = 0; r < 9; r++) {
         String row = r < raw.length ? raw[r].trim() : "";
         StringBuilder sb = new StringBuilder(9);
         // 居中对齐：宽度不足 9 时左右补 0，超过 9 时裁掉两端。
         int pad = (9 - row.length()) / 2;
         for (int c = 0; c < 9; c++) {
            int at = c - pad;
            char ch = at >= 0 && at < row.length() ? row.charAt(at) : '0';
            sb.append(ch == '1' ? '1' : '0');
         }
         rows[r] = sb.toString();
      }
      crosshairMaskRows = rows;
      for (int r = 0; r < 9; r++) {
         int count = 0;
         int c = 0;
         while (c < 9) {
            if (rows[r].charAt(c) != '1') {
               c++;
               continue;
            }
            int start = c;
            while (c < 9 && rows[r].charAt(c) == '1') {
               c++;
            }
            if (count < 5) {
               crosshairRuns[r][count * 2] = start;
               crosshairRuns[r][count * 2 + 1] = c;
               count++;
            }
         }
         crosshairRunCount[r] = count;
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void client$drawCrosshair(float delta, CallbackInfo ci) {
      if (!ClientConfig.customCrosshair) {
         return;
      }
      MinecraftClient client = MinecraftClient.getInstance();
      if (client == null || client.world == null || client.player == null || client.options.hudHidden) {
         return;
      }

      String mask = ClientConfig.crosshairMask;
      if (!client$crosshairKey(mask).equals(crosshairMaskSource)) {
         crosshairMaskSource = client$crosshairKey(mask);
         client$parseCrosshair(mask);
      }
      if (crosshairMaskRows.length != 9) {
         // 理论上走不到这里；保底也要把默认准星画出来。
         client$parseCrosshair(CROSSHAIR_FALLBACK);
      }

      Window window = net.client.util.HudMetrics.window(client);
      int cx = (int)window.getScaledWidth() / 2 - 4;
      int cy = (int)window.getScaledHeight() / 2 - 4;

      int color = ClientConfig.crosshairColor;
      // 老版本的颜色选择器可能只存了 RGB，alpha 位是 0 -> 看起来就是「准星没了」。
      if ((color >>> 24 & 0xFF) < 8) {
         color = color | 0xFF000000;
      }
      int fill = color;

      for (int r = 0; r < 9; r++) {
         int count = crosshairRunCount[r];
         for (int i = 0; i < count; i++) {
            int start = crosshairRuns[r][i * 2];
            int end = crosshairRuns[r][i * 2 + 1];
            HudFill.fill(cx + start, cy + r, cx + end, cy + r + 1, fill);
         }
      }
   }

   /** 掩码缓存键：null 也当成一个稳定值，避免每帧反复解析。 */
   private static String client$crosshairKey(String mask) {
      return mask == null ? "" : mask;
   }
}
