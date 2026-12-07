package net.client;

import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.UiScale;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Text;
import net.client.util.HudLayout;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

/**
 * HUD 位置 / 大小编辑页。
 *
 * <p>1.0.7 把可编辑的面板从三块扩到七块：聊天栏 / 计分板 / 药水效果 / 连击 / CPS /
 * 指南针 / 按键显示。页面本身仍然只有这些直角方框 —— 没有遮罩、没有标题栏，
 * 拖框体改位置，拖右下角的小方块改大小（等价于设置里的「大小」滑杆）。
 * 百分比是「可移动范围的百分比」，所以拖到正中就是 50%。</p>
 *
 * <p>聊天栏的 Y 是底边锚点（文字从下往上堆），其余六块都是左上角锚点。</p>
 */
public class HudLayoutScreen extends Screen {
   private static final int CHAT = 0;
   private static final int SCORE = 1;
   private static final int POTION = 2;
   private static final int COMBO = 3;
   private static final int CPS = 4;
   private static final int COMPASS = 5;
   private static final int KEYS = 6;
   private static final int ARMOR = 7;
   private static final int FPS = 8;
   private static final int COUNT = 9;

   /** 缩到极小时仍然能被点中的最小方框边长。 */
   private static final float MIN_BOX = 12f;
   private static final float HANDLE = 10f;

   private static final float[] BASE_W = {
      HudLayout.CHAT_BOX_W, HudLayout.SCORE_BOX_W, HudLayout.POTION_BOX_W,
      HudLayout.COMBO_BOX_W, HudLayout.CPS_BOX_W, HudLayout.COMPASS_BOX_W,
      HudLayout.KEYS_BOX_W, HudLayout.ARMOR_BOX_W, HudLayout.FPS_BOX_W
   };
   private static final float[] BASE_H = {
      HudLayout.CHAT_BOX_H, HudLayout.SCORE_BOX_H, HudLayout.POTION_BOX_H,
      HudLayout.COMBO_BOX_H, HudLayout.CPS_BOX_H, HudLayout.COMPASS_BOX_H,
      HudLayout.KEYS_BOX_H, HudLayout.ARMOR_BOX_H, HudLayout.FPS_BOX_H
   };

   private final Screen parent;
   private final Md3Canvas canvas = new Md3Canvas();

   private int dragging = -1;
   private boolean resizing;
   /** 进编辑页时把原版 HUD 藏掉，免得准星这类大图标压在方框上面。 */
   private boolean prevHudHidden;
   private float grabDX;
   private float grabDY;
   private float resizeBase;

   private float resetX;
   private float resetY;
   private float resetW;
   private float resetH;
   private float doneX;
   private float doneY;
   private float doneW;
   private float doneH;

   public HudLayoutScreen(Screen parent) {
      this.parent = parent;
   }

   @Override
   public void init() {
      super.init();
      if (this.client != null && this.client.options != null) {
         this.prevHudHidden = this.client.options.hudHidden;
         this.client.options.hudHidden = true;
      }
      Keyboard.enableRepeatEvents(true);
      this.buttons.clear();
      boolean compact = this.height < 300f;
      float bw = compact ? 92f : 108f;
      float bh = compact ? 28f : 40f;
      float margin = compact ? 8f : 12f;
      this.resetW = bw;
      this.resetH = bh;
      this.doneW = bw;
      this.doneH = bh;
      this.doneX = (float)this.width - margin - bw;
      this.doneY = (float)this.height - margin - bh;
      this.resetX = this.doneX - 8f - bw;
      this.resetY = this.doneY;
   }

   @Override
   public void removed() {
      super.removed();
      Keyboard.enableRepeatEvents(false);
      if (this.client != null && this.client.options != null) {
         this.client.options.hudHidden = this.prevHudHidden;
      }
   }

   /* ---------------- 每块面板的参考尺寸 / 缩放 ---------------- */

   private float baseW(int index) {
      if (index == COMBO) {
         float real = net.client.feature.HudExtras.comboPanelWidth(this.client);
         if (real > 0f) {
            return real;
         }
      }
      if (index == CPS) {
         float real = net.client.feature.HudExtras.cpsPanelWidth(this.client);
         if (real > 0f) {
            return real;
         }
      }
      if (index == FPS) {
         float real = net.client.feature.HudStats.fpsPanelWidth(this.client);
         if (real > 0f) {
            return real;
         }
      }
      if (index == SCORE) {
         // 计分板宽度随内容变化，框必须用真实宽度，否则和画出来的面板对不上。
         int real = net.client.util.ScoreboardMetrics.width();
         if (real > 0) {
            return (float)real;
         }
      }
      return BASE_W[index];
   }

   private float baseH(int index) {
      if (index == SCORE) {
         int real = net.client.util.ScoreboardMetrics.height();
         if (real > 0) {
            return (float)real;
         }
      }
      return BASE_H[index];
   }

   private float scale(int index) {
      switch (index) {
         case CHAT:
            return HudLayout.clampScale(ClientConfig.chatHudScale);
         case SCORE:
            return HudLayout.clampScale(ClientConfig.scoreHudScale);
         case POTION:
            return HudLayout.clampScale(ClientConfig.potionHudScale);
         case COMBO:
            return HudLayout.clampScale(ClientConfig.comboHudScale);
         case CPS:
            return HudLayout.clampScale(ClientConfig.cpsHudScale);
         case COMPASS:
            return HudLayout.clampScale(ClientConfig.compassHudScale);
         case KEYS:
            return HudLayout.clampScale(ClientConfig.keysHudScale);
         case ARMOR:
            return HudLayout.clampScale(ClientConfig.armorHudScale);
         default:
            return HudLayout.clampScale(ClientConfig.fpsHudScale);
      }
   }

   private void setScale(int index, float value) {
      value = HudLayout.clampScale(value);
      switch (index) {
         case CHAT:
            ClientConfig.chatHudScale = value;
            break;
         case SCORE:
            ClientConfig.scoreHudScale = value;
            break;
         case POTION:
            ClientConfig.potionHudScale = value;
            break;
         case COMBO:
            ClientConfig.comboHudScale = value;
            break;
         case CPS:
            ClientConfig.cpsHudScale = value;
            break;
         case COMPASS:
            ClientConfig.compassHudScale = value;
            break;
         case KEYS:
            ClientConfig.keysHudScale = value;
            break;
         case ARMOR:
            ClientConfig.armorHudScale = value;
            break;
         default:
            ClientConfig.fpsHudScale = value;
            break;
      }
   }

   private float boxW(int index) {
      // 再大的面板也不能大过屏幕，否则框本身就没有可以完整摆放的位置了。
      return Math.min((float)this.width, Math.max(MIN_BOX, this.baseW(index) * this.scale(index)));
   }

   private float boxH(int index) {
      return Math.min((float)this.height, Math.max(MIN_BOX, this.baseH(index) * this.scale(index)));
   }

   @Override
   public void render(int mouseX, int mouseY, float tickDelta) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);

      // 故意不调用 super.render：它会把原版 dirt / 渐变遮罩铺满整屏，
      // 而这一页要的就是「只有几个框，直接叠在游戏画面上」。
      // 但在标题/主菜单这类没有世界可刷新的地方，背景是上一帧残留的静态画面，
      // 拖框会留下残影；这里把父页面逐帧重画一遍当背景（世界里不需要，世界本身每帧重绘）。
      if (this.client != null && this.client.world == null && this.parent != null) {
         try {
            this.parent.render(0, 0, tickDelta);
         } catch (Throwable ignored) {
         }
      }
      // 先把真实 HUD 画出来：框里看到的就是游戏里那块面板的实际内容。
      this.renderHudPreview();
      // 预览用的是 HUD 那套原始 GL 绘制，会把纹理/混合/颜色留在半截状态；
      // 不还原的话，后面的方框会画成不透明纯色、文字也发灰。
      com.mojang.blaze3d.platform.GlStateManager.color(1f, 1f, 1f, 1f);
      com.mojang.blaze3d.platform.GlStateManager.enableTexture();
      com.mojang.blaze3d.platform.GlStateManager.enableBlend();
      com.mojang.blaze3d.platform.GlStateManager.disableDepthTest();
      com.mojang.blaze3d.platform.GlStateManager.depthMask(false);

      Md3Theme t = ClientTheme.get();
      this.canvas.beginNoScale(this.width, this.height);

      for (int i = COUNT - 1; i >= 0; i--) {
         if (this.enabled(i)) {
            this.drawBox(i, t, mouseX, mouseY);
         }
      }

      // 拖动时给一条屏幕中线，方便校准到正中。
      if (this.dragging >= 0 && !this.resizing) {
         int guide = Md3Colors.alpha(t.colors.primary, 0.30f);
         this.canvas.fill((float)this.width / 2f, 0f, 1f, (float)this.height, guide);
         this.canvas.fill(0f, (float)this.height / 2f, (float)this.width, 1f, guide);
      }

      boolean resetHot = ClientUi.hit(mouseX, mouseY, this.resetX, this.resetY, this.resetW, this.resetH);
      this.canvas.roundRect(this.resetX, this.resetY, this.resetW, this.resetH, this.resetH / 2f,
            resetHot ? t.colors.surfaceContainerHighest : t.colors.surfaceContainerLow);
      Md3Text.centered(this.canvas, ClientConfig.t("恢复原版", "Reset"),
            this.resetX + this.resetW / 2f, this.resetY + this.resetH / 2f,
            Md3Type.LABEL_LARGE, t.colors.onSurface);

      boolean doneHot = ClientUi.hit(mouseX, mouseY, this.doneX, this.doneY, this.doneW, this.doneH);
      this.canvas.roundRect(this.doneX, this.doneY, this.doneW, this.doneH, this.doneH / 2f,
            doneHot ? Md3Colors.composite(Md3Colors.alpha(t.colors.onPrimary, 0.12f), t.colors.primary)
                  : t.colors.primary);
      Md3Text.centered(this.canvas, ClientConfig.t("完成", "Done"),
            this.doneX + this.doneW / 2f, this.doneY + this.doneH / 2f,
            Md3Type.LABEL_LARGE, t.colors.onPrimary);

      this.canvas.end();
   }

   private void drawBox(int index, Md3Theme t, int mouseX, int mouseY) {
      float[] at = this.position(index);
      float w = this.boxW(index);
      float h = this.boxH(index);
      // 最后一道保险：框的四条边必须在屏幕内。
      float x = Math.max(0f, Math.min((float)this.width - w, at[0]));
      float y = Math.max(0f, Math.min((float)this.height - h, at[1]));
      // 功能被关掉时，框画淡一点，提示它暂时不会出现。
      boolean enabled = this.enabled(index);
      boolean hot = ClientUi.hit(mouseX, mouseY, x, y, w, h);

      int border = Md3Colors.alpha(t.colors.primary, enabled ? (hot ? 1f : 0.85f) : 0.40f);
      int fill = enabled ? Md3Colors.alpha(t.colors.primary, hot ? 0.22f : 0.14f)
            : Md3Colors.alpha(t.colors.surfaceContainerHighest, 0.16f);

      // 直角填充 + 四条各占满整条边的描边，四个角由相邻两条边互相补齐。
      this.canvas.fill(x, y, w, h, fill);
      this.canvas.fill(x, y, w, 1f, border);
      this.canvas.fill(x, y + h - 1f, w, 1f, border);
      this.canvas.fill(x, y, 1f, h, border);
      this.canvas.fill(x + w - 1f, y, 1f, h, border);

      // 右下角的缩放手柄。
      int handleColor = Md3Colors.alpha(t.colors.primary, enabled ? 1f : 0.45f);
      this.canvas.fill(x + w - HANDLE / 2f, y + h - HANDLE / 2f, HANDLE / 2f, HANDLE / 2f, handleColor);

      // 校准读数：位置百分比 + 当前缩放（名称仍然不画）。
      String readout = String.format(java.util.Locale.US, "%.0f%% / %.0f%%  x%.2f",
            this.pctX(index) * 100f, this.pctY(index) * 100f, this.scale(index));
      // 贴顶的框把读数挪到下面，免得顶出屏幕。
      float textY = y >= 22f ? y - 11f : y + h + 3f;
      Md3Text.centered(this.canvas, readout, x + w / 2f, textY, Md3Type.LABEL_SMALL,
            Md3Colors.alpha(t.colors.onSurface, 0.72f));
   }

   /** 编辑页里把真实 HUD 叠在框下面画一遍（关掉 hudHidden 再画，画完还原）。 */
   private void renderHudPreview() {
      if (this.client == null || this.client.player == null || this.client.options == null) {
         return;
      }
      boolean hidden = this.client.options.hudHidden;
      this.client.options.hudHidden = false;
      try {
         net.minecraft.client.util.Window window = net.client.util.HudMetrics.window(this.client);
         net.client.feature.HudExtras.render(this.client, window);
         net.client.feature.HudStats.render(this.client, window);
         net.client.feature.PotionHud.render(this.client, window);
         net.client.feature.ScoreboardHud.renderPreview(window);
      } catch (Throwable ignored) {
         // 预览失败不能影响编辑
      }
      this.client.options.hudHidden = hidden;
      // 预览里各 HUD 直接走 Tessellator / 固定管线，画完必须把批次冲掉、
      // 状态复位；否则它们的顶点会混进后面的画布批次，变成大块紫色、拖影。
      try {
         net.minecraft.client.render.Tessellator.getInstance().draw();
      } catch (Throwable ignored) {
      }
      com.mojang.blaze3d.platform.GlStateManager.color(1f, 1f, 1f, 1f);
      com.mojang.blaze3d.platform.GlStateManager.enableTexture();
      com.mojang.blaze3d.platform.GlStateManager.enableBlend();
      com.mojang.blaze3d.platform.GlStateManager.depthMask(true);
   }

   private boolean enabled(int index) {
      switch (index) {
         case POTION:
            return ClientConfig.potionHud;
         case COMBO:
            return ClientConfig.comboHud;
         case CPS:
            return ClientConfig.cpsHud;
         case COMPASS:
            return ClientConfig.compassHud;
         case KEYS:
            return ClientConfig.keysHud;
         case ARMOR:
            return ClientConfig.armorHud;
         case FPS:
            return ClientConfig.fpsHud;
         default:
            return true;
      }
   }

   private String label(int index) {
      switch (index) {
         case CHAT:
            return ClientConfig.t("聊天栏", "Chat");
         case SCORE:
            return ClientConfig.t("计分板", "Scoreboard");
         case POTION:
            return ClientConfig.t("药水效果", "Potion effects");
         case COMBO:
            return ClientConfig.t("连击", "Combo");
         case CPS:
            return ClientConfig.t("CPS", "CPS");
         case COMPASS:
            return ClientConfig.t("指南针", "Compass");
         case KEYS:
            return ClientConfig.t("按键显示", "Keystrokes");
         case ARMOR:
            return ClientConfig.t("护甲耐久", "Armor & held");
         default:
            return ClientConfig.t("FPS", "FPS");
      }
   }

   private float pctX(int index) {
      switch (index) {
         case CHAT:
            return ClientConfig.chatPosX;
         case SCORE:
            return ClientConfig.scorePosX;
         case POTION:
            return ClientConfig.potionPosX;
         case COMBO:
            return ClientConfig.comboPosX;
         case CPS:
            return ClientConfig.cpsPosX;
         case COMPASS:
            return ClientConfig.compassPosX;
         case KEYS:
            return ClientConfig.keysPosX;
         case ARMOR:
            return ClientConfig.armorPosX;
         default:
            return ClientConfig.fpsPosX;
      }
   }

   private float pctY(int index) {
      switch (index) {
         case CHAT:
            return ClientConfig.chatPosY;
         case SCORE:
            return ClientConfig.scorePosY;
         case POTION:
            return ClientConfig.potionPosY;
         case COMBO:
            return ClientConfig.comboPosY;
         case CPS:
            return ClientConfig.cpsPosY;
         case COMPASS:
            return ClientConfig.compassPosY;
         case KEYS:
            return ClientConfig.keysPosY;
         case ARMOR:
            return ClientConfig.armorPosY;
         default:
            return ClientConfig.fpsPosY;
      }
   }

   private void setPct(int index, float x, float y) {
      switch (index) {
         case CHAT:
            ClientConfig.chatPosX = x;
            ClientConfig.chatPosY = y;
            break;
         case SCORE:
            ClientConfig.scorePosX = x;
            ClientConfig.scorePosY = y;
            break;
         case POTION:
            ClientConfig.potionPosX = x;
            ClientConfig.potionPosY = y;
            break;
         case COMBO:
            ClientConfig.comboPosX = x;
            ClientConfig.comboPosY = y;
            break;
         case CPS:
            ClientConfig.cpsPosX = x;
            ClientConfig.cpsPosY = y;
            break;
         case COMPASS:
            ClientConfig.compassPosX = x;
            ClientConfig.compassPosY = y;
            break;
         case KEYS:
            ClientConfig.keysPosX = x;
            ClientConfig.keysPosY = y;
            break;
         case ARMOR:
            ClientConfig.armorPosX = x;
            ClientConfig.armorPosY = y;
            break;
         default:
            ClientConfig.fpsPosX = x;
            ClientConfig.fpsPosY = y;
            break;
      }
   }

   /** 方框左上角。 */
   private float[] position(int index) {
      float w = this.boxW(index);
      float h = this.boxH(index);
      if (index == CHAT) {
         // 聊天栏的 Y 是底边锚点（文字块往上堆），其余六块是左上角锚点。
         float anchor = HudLayout.bottom(this.pctY(index), (float)this.height, h);
         return new float[]{HudLayout.px(this.pctX(index), (float)this.width, w), anchor - h};
      }
      return new float[]{HudLayout.px(this.pctX(index), (float)this.width, w),
            HudLayout.px(this.pctY(index), (float)this.height, h)};
   }

   @Override
   protected void mouseClicked(int mouseX, int mouseY, int button) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      if (button != 0) {
         return;
      }

      if (ClientUi.hit(mouseX, mouseY, this.resetX, this.resetY, this.resetW, this.resetH)) {
         this.resetAll();
         ClientUi.click();
         return;
      }
      if (ClientUi.hit(mouseX, mouseY, this.doneX, this.doneY, this.doneW, this.doneH)) {
         this.saveAndClose();
         ClientUi.click();
         return;
      }

      // 后画的在上面，命中检测也要从后往前。
      for (int i = COUNT - 1; i >= 0; i--) {
         if (!this.enabled(i)) {
            continue;
         }
         float[] at = this.position(i);
         float w = this.boxW(i);
         float h = this.boxH(i);
         if (!ClientUi.hit(mouseX, mouseY, at[0], at[1], w, h)) {
            continue;
         }
         this.dragging = i;
         this.grabDX = mouseX - at[0];
         this.grabDY = mouseY - at[1];
         // 右下角 10×10 是缩放手柄，其余区域拖位置。
         this.resizing = mouseX >= at[0] + w - HANDLE && mouseY >= at[1] + h - HANDLE
               && w > MIN_BOX + 4f && h > MIN_BOX + 4f;
         this.resizeBase = this.scale(i);
         ClientUi.click();
         return;
      }
   }

   @Override
   protected void mouseDragged(int mouseX, int mouseY, int button, long mouseLastClicked) {
      if (this.dragging < 0) {
         return;
      }
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      int i = this.dragging;
      float[] at = this.position(i);

      if (this.resizing) {
         float sx = (float)mouseX - at[0];
         float sy = (float)mouseY - at[1];
         float s = Math.max(sx / this.baseW(i), sy / this.baseH(i));
         this.setScale(i, s);
         ClientConfig.validate();
         return;
      }

      float x = mouseX - this.grabDX;
      float y = mouseY - this.grabDY;
      float w = this.boxW(i);
      float h = this.boxH(i);

      // 靠近正中时吸附（新语义下的 50% 就是正中）。
      float midX = ((float)this.width - w) / 2f;
      float midY = ((float)this.height - h) / 2f;
      if (Math.abs(x - midX) < 6f) {
         x = midX;
      }
      if (Math.abs(y - midY) < 6f) {
         y = midY;
      }

      float pctX = Math.min(1f, Math.max(0f, HudLayout.pct(x, (float)this.width, w)));
      float pctY;
      if (i == CHAT) {
         pctY = HudLayout.bottomPct(Math.max(h, Math.min((float)this.height, y + h)),
               (float)this.height, h);
      } else {
         pctY = Math.min(1f, Math.max(0f, HudLayout.pct(y, (float)this.height, h)));
      }
      pctY = Math.min(1f, Math.max(0f, pctY));
      this.setPct(i, pctX, pctY);
   }

   @Override
   protected void mouseReleased(int mouseX, int mouseY, int button) {
      if (this.dragging >= 0) {
         this.dragging = -1;
         this.resizing = false;
         // 玩家亲手挪过之后才记位置，否则下次启动仍会被压回 (0,0)。
         ClientConfig.hudPosUserSet = true;
         ClientConfig.validate();
         ClientConfig.save();
      }
   }

   @Override
   protected void keyPressed(char ch, int code) {
      if (code == 1) {
         this.saveAndClose();
      }
   }

   private void resetAll() {
      ClientConfig.chatPosX = HudLayout.CHAT_X;
      ClientConfig.chatPosY = HudLayout.CHAT_Y;
      ClientConfig.scorePosX = HudLayout.SCORE_X;
      ClientConfig.scorePosY = HudLayout.SCORE_Y;
      ClientConfig.potionPosX = HudLayout.POTION_X;
      ClientConfig.potionPosY = HudLayout.POTION_Y;
      ClientConfig.comboPosX = HudLayout.COMBO_X;
      ClientConfig.comboPosY = HudLayout.COMBO_Y;
      ClientConfig.cpsPosX = HudLayout.CPS_X;
      ClientConfig.cpsPosY = HudLayout.CPS_Y;
      ClientConfig.compassPosX = HudLayout.COMPASS_X;
      ClientConfig.compassPosY = HudLayout.COMPASS_Y;
      ClientConfig.keysPosX = HudLayout.KEYS_X;
      ClientConfig.keysPosY = HudLayout.KEYS_Y;
      ClientConfig.armorPosX = HudLayout.ARMOR_X;
      ClientConfig.armorPosY = HudLayout.ARMOR_Y;
      ClientConfig.fpsPosX = HudLayout.FPS_X;
      ClientConfig.fpsPosY = HudLayout.FPS_Y;
      ClientConfig.chatHudScale = 1f;
      ClientConfig.scoreHudScale = 1f;
      ClientConfig.potionHudScale = 1f;
      ClientConfig.comboHudScale = 1f;
      ClientConfig.cpsHudScale = 1f;
      ClientConfig.compassHudScale = 1f;
      ClientConfig.keysHudScale = 1f;
      ClientConfig.armorHudScale = 1f;
      ClientConfig.fpsHudScale = 1f;
      ClientConfig.validate();
      ClientConfig.save();
   }

   private void saveAndClose() {
      ClientConfig.validate();
      ClientConfig.save();
      Keyboard.enableRepeatEvents(false);
      if (this.client != null) {
         this.client.setScreen(this.parent);
      }
   }
}
