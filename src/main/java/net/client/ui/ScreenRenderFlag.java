package net.client.ui;

import net.client.AccountLoginScreen;
import net.client.ClientConfig;
import net.client.ClientScreen;
import net.client.ModListScreen;
import net.client.NameTagSettingsScreen;
import net.client.ScoreboardSettingsScreen;
import net.client.replay.gui.ReplayControlScreen;
import net.client.replay.gui.ReplayEditorScreen;
import net.client.replay.gui.ReplayFfmpegMissingScreen;
import net.client.replay.gui.ReplayProgressScreen;
import net.client.replay.gui.ReplayScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

/**
 * 标记「当前是否正在渲染某个 Screen（菜单壳）」。
 *
 * <p>浅色主题会把原版白色/浅灰字改成 onSurface 深色，这个映射只应该作用于菜单里的原版文字。
 * HUD、聊天栏、世界里的名字牌/告示牌同样走 TextRenderer，但它们底色是游戏画面，
 * 改成深色就会看不见，所以那类绘制不能进这个区间。</p>
 *
 * <p>1.0.3_29：字体阴影已是独立开关，整页 MD3 界面不再屏蔽文字阴影，这里只保留
 * 「当前是否在 Screen 渲染区间」与 MD3 整页界面判断。</p>
 */
public final class ScreenRenderFlag {

   private static int depth;

   private ScreenRenderFlag() {
   }

   public static void begin() {
      depth++;
   }

   public static void end() {
      if (depth > 0) {
         depth--;
      }
   }

   public static boolean active() {
      return depth > 0;
   }

   /**
    * 哪些界面算「整页 MD3」：背景是 MD3 表面、主体控件也是 MD3 的那批。
    * 原版界面（含标题界面的全景背景）不在名单里，阴影开关对它们保持原来的行为。
    */
   public static boolean isMd3Screen(Screen screen) {
      if (screen == null) {
         return false;
      }
      return screen instanceof ClientScreen
              || screen instanceof AccountLoginScreen
              || screen instanceof ModListScreen
              || screen instanceof NameTagSettingsScreen
              || screen instanceof ScoreboardSettingsScreen
              || screen instanceof ReplayScreen
              || screen instanceof ReplayControlScreen
              || screen instanceof ReplayProgressScreen
              || screen instanceof ReplayEditorScreen
              || screen instanceof ReplayFfmpegMissingScreen
              || screen instanceof com.mcpacks.gui.GuiFastResourcePacks
              || screen instanceof com.mcpacks.gui.GuiCreateFolderDialog;
   }

   /**
    * 1.0.3_30：客户端设置页的文字阴影常开。
    * 只作用于 {@link ClientScreen}（含它的详情页与调色盘），不影响游戏内 HUD、
    * 聊天、标题菜单，也不改变全局「字体阴影」开关的保存值。
    */
   public static boolean forceFontShadow() {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client == null || client.currentScreen == null) {
         return false;
      }
      // 1.0.3：设置页打开时，HUD / 聊天 / 计分板 / OptiFine 的 FPS 显示
      // 仍然由 InGameHud 绘制，不在 Screen.render 区间内。这里只在真正渲染
      // MD3 页面内容时强制阴影，避免把 HUD 一起带上阴影。
      if (client.currentScreen instanceof ClientScreen && !active()) {
         return false;
      }
      // 设置页自身仍保持白字 + 阴影；亮色页面也保留。
      return client.currentScreen instanceof ClientScreen || ClientConfig.lightTheme;
   }
}
