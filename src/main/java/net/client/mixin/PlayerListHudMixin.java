package net.client.mixin;

import net.client.ClientConfig;
import net.client.util.HudFill;
import net.client.util.HudTheme;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * HUD Theme Vanilla 套到 Tab 玩家列表上。
 *
 * <p>原版 Tab 是三层「一块一块」的纯黑：表头/表尾各一条、整块行区一条、以及每个玩家
 * 一行 8px 的小条（0x20FFFFFF）。这里按块高区分是谁：</p>
 * <ul>
 *    <li>高度 &gt;= 9 的块（表头、表尾、整块行区）→ 圆角 6 的淡黑面板；</li>
 *    <li>高度 8 的块（每个玩家的行底）→ 直接跳过，由上面那块大面板兜住。</li>
 * </ul>
 */
@Mixin(
   value = {PlayerListHud.class},
   priority = 1200
)
public class PlayerListHudMixin {
   @Inject(method = {"render"}, at = {@At("HEAD")})
   private void client$tabPanelBegin(int width, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
      net.client.util.TabPanel.reset();
      if (ClientConfig.scorePanelStyle != 0) {
         net.client.util.TabPanel.beginFrame(System.currentTimeMillis());
      }
   }

   @Inject(method = {"render"}, at = {@At("TAIL")})
   private void client$tabPanelEnd(int width, Scoreboard scoreboard, ScoreboardObjective objective, CallbackInfo ci) {
      if (ClientConfig.scorePanelStyle != 0) {
         net.client.util.TabPanel.endFrame();
      }
   }

   @Redirect(
      method = {"render"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/PlayerListHud;fill(IIIII)V"
      )
   )
   private static void client$themeFill(int x1, int y1, int x2, int y2, int color) {
      if (ClientConfig.scorePanelStyle == 0) {
         HudFill.fill(x1, y1, x2, y2, color);
         return;
      }
      // 所有块只记录包围盒，由 TabPanel 合成一张整面板；不再按块分开画。
      net.client.util.TabPanel.collect(x1, y1, x2, y2);
   }
}
