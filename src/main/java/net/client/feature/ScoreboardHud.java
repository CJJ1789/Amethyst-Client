package net.client.feature;

import java.util.ArrayList;
import java.util.List;

import net.client.ClientConfig;
import net.client.util.HudFill;
import net.client.util.HudLayout;
import net.client.util.HudTheme;
import net.client.util.ScoreboardMetrics;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;

/**
 * 自定义计分板：构建/量宽按 100ms 节流缓存，绘制只做 font.draw。
 *
 * <p>26.12.06_6：从 InGameHudMixin 里搬出来。原来这个类里有一个 public static 的
 * 预览方法，Mixin 规定混入类的静态方法必须 private 或 @Unique，而 @Unique 在这套
 * 加载器上仍然被拒（InvalidMixinException: contains non-private static method），
 * 直接把客户端卡死在类加载阶段。所以整块渲染逻辑改成普通工具类，混入类里只剩
 * 回调，反复踩同一个坑的机会就此清零。</p>
 */
public final class ScoreboardHud {

   private static final long SCOREBOARD_CACHE_MS = 100L;

   private static long sbCacheAt;
   private static ScoreboardObjective sbObjective;
   private static int sbSignature;
   private static String[] sbLeft = new String[0];
   private static String[] sbRight = new String[0];
   private static int[] sbRightWidth = new int[0];
   private static int sbWidth;
   private static int sbSeparatorWidth;
   private static String sbTitle = "";
   private static boolean sbShowTitle;

   private static int signature() {
      int h = 7;
      h = h * 31 + (ClientConfig.scoreboardCustom ? 1 : 0);
      h = h * 31 + ClientConfig.scorePanelStyle;
      h = h * 31 + ClientConfig.scoreboardMaxLines;
      h = h * 31 + (ClientConfig.scoreboardShowNames ? 1 : 0);
      h = h * 31 + (ClientConfig.scoreboardShowScores ? 1 : 0);
      h = h * 31 + (ClientConfig.scoreboardShowTitle ? 1 : 0);
      h = h * 31 + (ClientConfig.hideScoreNumbers ? 1 : 0);
      h = h * 31 + (ClientConfig.lightTheme ? 1 : 0);
      h = h * 31 + (ClientConfig.scoreboardText == null ? 0 : ClientConfig.scoreboardText.hashCode());
      h = h * 31 + (ClientConfig.scoreboardTitle == null ? 0 : ClientConfig.scoreboardTitle.hashCode());
      return h;
   }

   private static void rebuild(ScoreboardObjective objective) {
      MinecraftClient mc = MinecraftClient.getInstance();
      TextRenderer font = mc == null ? null : mc.textRenderer;
      if (font == null) {
         sbLeft = new String[0];
         sbRight = new String[0];
         sbRightWidth = new int[0];
         sbWidth = 0;
         sbTitle = "";
         sbShowTitle = false;
         return;
      }

      int maxLines = ClientConfig.scoreboardMaxLines;
      if (maxLines < 1) {
         maxLines = 1;
      } else if (maxLines > 15) {
         maxLines = 15;
      }

      List<String[]> rows = new ArrayList<String[]>();
      String customText = ClientConfig.scoreboardText;
      boolean literal = customText != null && !customText.trim().isEmpty();
      if (literal) {
         String[] split = customText.replace("\r", "").split("\n");
         List<String> lines = new ArrayList<String>();
         for (String raw : split) {
            if (raw != null && !raw.trim().isEmpty()) {
               lines.add(raw.trim());
            }
         }
         if (lines.size() > maxLines) {
            lines = new ArrayList<String>(lines.subList(0, maxLines));
         }
         for (String line : lines) {
            int colon = line.indexOf(':');
            if (colon > 0 && colon < line.length() - 1) {
               if (ClientConfig.hideScoreNumbers) {
                  rows.add(new String[]{line.substring(0, colon).trim(), null});
               } else {
                  rows.add(new String[]{line.substring(0, colon).trim(), line.substring(colon + 1).trim()});
               }
            } else {
               rows.add(new String[]{line, null});
            }
         }
      } else {
         if (objective == null) {
            sbLeft = new String[0];
            sbRight = new String[0];
            sbRightWidth = new int[0];
            sbWidth = 0;
            return;
         }

         Scoreboard scoreboard = objective.getScoreboard();
         List<ScoreboardPlayerScore> scores = new ArrayList<ScoreboardPlayerScore>();
         for (ScoreboardPlayerScore score : scoreboard.getAllPlayerScores(objective)) {
            if (score != null && score.getPlayerName() != null && !score.getPlayerName().startsWith("#")) {
               scores.add(score);
            }
         }
         if (scores.size() > maxLines) {
            scores = new ArrayList<ScoreboardPlayerScore>(scores.subList(scores.size() - maxLines, scores.size()));
         }

         boolean showNames = ClientConfig.scoreboardShowNames;
         boolean showScores = ClientConfig.scoreboardShowScores;
         if (!showNames && !showScores) {
            showNames = true;
         }
         for (ScoreboardPlayerScore score : scores) {
            String name = Team.decorateName(scoreboard.getPlayerTeam(score.getPlayerName()), score.getPlayerName());
            boolean wantNames = showNames;
            boolean wantScores = showScores && !ClientConfig.hideScoreNumbers;
            if (!wantNames && !wantScores) {
               wantNames = true;
            }
            if (wantNames && wantScores) {
               rows.add(new String[]{name, "\u00a7c" + score.getScore()});
            } else if (wantNames) {
               rows.add(new String[]{name, null});
            } else {
               rows.add(new String[]{null, "\u00a7c" + score.getScore()});
            }
         }
      }

      String title = ClientConfig.scoreboardTitle;
      if (title == null || title.trim().isEmpty()) {
         title = objective == null ? "" : objective.getDisplayName();
      }
      boolean showTitle = ClientConfig.scoreboardShowTitle && title != null && !title.isEmpty();

      int separator = font.getStringWidth("  ");
      int width = showTitle && title != null ? font.getStringWidth(title) : 0;
      String[] left = new String[rows.size()];
      String[] right = new String[rows.size()];
      int[] rightWidth = new int[rows.size()];
      for (int i = 0; i < rows.size(); i++) {
         String[] row = rows.get(i);
         left[i] = row[0];
         right[i] = row[1];
         int lineWidth = row[0] == null ? 0 : font.getStringWidth(row[0]);
         if (row[1] != null) {
            rightWidth[i] = font.getStringWidth(row[1]);
            lineWidth += separator + rightWidth[i];
         }
         width = Math.max(width, lineWidth);
      }

      sbLeft = left;
      sbRight = right;
      sbRightWidth = rightWidth;
      sbSeparatorWidth = separator;
      sbWidth = width;
      sbTitle = title == null ? "" : title;
      sbShowTitle = showTitle;
   }

   public static void render(ScoreboardObjective objective, Window window) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null || window == null) {
         return;
      }

      TextRenderer font = mc.textRenderer;
      if (font == null) {
         return;
      }

      long now = System.currentTimeMillis();
      int signature = signature();
      if (objective != sbObjective || signature != sbSignature
            || now - sbCacheAt >= SCOREBOARD_CACHE_MS) {
         sbObjective = objective;
         sbSignature = signature;
         sbCacheAt = now;
         rebuild(objective);
      }

      int rows = sbLeft.length;
      if (sbWidth <= 0 || rows == 0) {
         return;
      }

      int fontHeight = font.fontHeight;
      int sw = (int)window.getScaledWidth();
      int sh = (int)window.getScaledHeight();
      int y;
      int x;
      int right;
      int panelTop;
      float scale = net.client.util.HudLayout.clampScale(ClientConfig.scoreHudScale);
      // 1.0.5：位置按「参考面板尺寸」的可移动范围取百分比（0 = 贴边，0.5 = 正中）。
      // 参考尺寸取 HudLayout.SCORE_BOX_*，编辑器里的框用的也是同一套，
      // 所以滑杆上的 50% 和编辑器里拖到正中是同一个位置。默认值 = 原版右上角。
      int titleH = sbShowTitle ? fontHeight + 1 : 0;
      int totalH = rows * fontHeight + titleH;
      // 位置按「真实面板尺寸」换算，编辑器用的是同一对数字，框和内容才会严格重合。
      int panelW = sbWidth + 6;
      int panelH = totalH + 3;
      net.client.util.ScoreboardMetrics.set(panelW, panelH);
      panelTop = (int)net.client.util.HudLayout.px(ClientConfig.scorePosY, (float)sh,
            panelH * scale);
      x = (int)net.client.util.HudLayout.px(ClientConfig.scorePosX, (float)sw,
            panelW * scale);
      right = x + sbWidth + 4;
      y = panelTop + totalH;
      int bg = ClientConfig.scoreboardBgColor;

      // 1.0.5：大小缩放。以面板左上角为锚点缩放，位置不动。
      boolean scaled = scale != 1.0f;
      if (scaled) {
         com.mojang.blaze3d.platform.GlStateManager.pushMatrix();
         com.mojang.blaze3d.platform.GlStateManager.translate((float)x, (float)panelTop, 0.0f);
         com.mojang.blaze3d.platform.GlStateManager.scale(scale, scale, 1.0f);
         com.mojang.blaze3d.platform.GlStateManager.translate((float)(-x), (float)(-panelTop), 0.0f);
      }

      // HUD Theme Vanilla：整块淡黑圆角面板 + 阴影，替代原来逐行的分段底色。
      if (ClientConfig.scorePanelStyle != 0) {
         HudTheme.hudPanel(ClientConfig.scorePanelStyle, x - 4f, (float)panelTop - 2f,
               right - x + 5f, y - panelTop + 3f, 1f);
      }

      int textColor = 0xFFFFFFFF;
      for (int i = 0; i < rows; i++) {
         int lineY = y - (i + 1) * fontHeight;
         if (ClientConfig.scorePanelStyle == 0) {
            HudFill.fill(x - 2, lineY, right, lineY + fontHeight, bg);
         }
         if (sbLeft[i] != null) {
            font.draw(sbLeft[i], x, lineY, textColor);
         }
         if (sbRight[i] != null) {
            font.draw(sbRight[i], right - sbRightWidth[i] - 1, lineY, textColor);
         }
      }

      if (sbShowTitle) {
         int titleY = y - rows * fontHeight - fontHeight - 1;
         if (ClientConfig.scorePanelStyle == 0) {
            HudFill.fill(x - 2, titleY, right, y - rows * fontHeight - 1, bg);
         }
         int titleX = x + (sbWidth - font.getStringWidth(sbTitle)) / 2;
         font.draw(sbTitle, titleX, titleY, textColor);
      }

      if (scaled) {
         com.mojang.blaze3d.platform.GlStateManager.popMatrix();
      }
   }

   /** 编辑器预览：按当前世界里的计分板再画一遍（不看 hideScoreboard）。 */
   public static void renderPreview(Window window) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc == null || mc.player == null || mc.world == null || window == null) {
         return;
      }
      render(mc.world.getScoreboard().getObjectiveForSlot(1), window);
   }
}
