package net.client;

import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.client.settings.SettingsSpec;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Client implements ClientModInitializer {
   public static final String MOD_ID = "client";
   public static final Logger LOGGER = LogManager.getLogger("Client");

   public void onInitializeClient() {
      ClientConfig.ensureLoaded();
      List<String> specProblems = SettingsSpec.validate();
      if (!specProblems.isEmpty()) {
         LOGGER.error("[Client] 设置表自检失败: {}", new Object[]{specProblems});
      }

      // 1.0.3 起的 Soar 移植项太多，出问题时只看截图没法定位，这里把开着的项目打一行。
      StringBuilder on = new StringBuilder();
      append(on, ClientConfig.appleSkin, "appleSkin");
      append(on, ClientConfig.highlightBlock, "blockHighlight");
      append(on, ClientConfig.bloodParticles, "blood");
      append(on, ClientConfig.bloodSound, "bloodSound");
      append(on, ClientConfig.hitDelayFix, "hitDelayFix");
      append(on, ClientConfig.jumpCircle, "jumpCircle");
      append(on, ClientConfig.killEffects, "killEffects");
      append(on, ClientConfig.slowSwing, "slowSwing(" + ClientConfig.slowSwingDelay + "t)");
      append(on, ClientConfig.clickEffect, "clickEffect");
      append(on, ClientConfig.modernHotbar, "modernHotbar");
      append(on, ClientConfig.motionBlur, "motionBlur(" + (ClientConfig.blurStyle == 0 ? "accum" : "shader") + ")");
      append(on, ClientConfig.breadcrumbs, "breadcrumbs");
      append(on, ClientConfig.oldRod, "oldRod");
      append(on, ClientConfig.oldSneak, "oldSneak");
      append(on, ClientConfig.oldArmor, "oldArmor");
      append(on, ClientConfig.oldPush, "oldPush");
      if (ClientConfig.gradientTheme) {
         append(on, true, "gradientTheme(" + net.client.ui.SoarAccents.get(ClientConfig.gradientPreset).nameEn + ")");
      }
      if (ClientConfig.chatPanelStyle != 0) {
         append(on, true, "chatPanelStyle(" + ClientConfig.chatPanelStyle + ")");
      }
      if (ClientConfig.scorePanelStyle != 0) {
         append(on, true, "scorePanelStyle(" + ClientConfig.scorePanelStyle + ")");
      }
      append(on, ClientConfig.fogModify, "fogModify");
      append(on, ClientConfig.customCrosshair, "customCrosshair");
      append(on, ClientConfig.scoreboardCustom, "scoreboardCustom");
      LOGGER.info("[Client] 已开启的功能: {}", on.length() == 0 ? "(全部关闭)" : on.toString());
      LOGGER.info("[Client] initialised, press Right Shift to open the menu");
   }

   private static void append(StringBuilder sb, boolean on, String name) {
      if (!on) {
         return;
      }
      if (sb.length() > 0) {
         sb.append(", ");
      }
      sb.append(name);
   }
}

