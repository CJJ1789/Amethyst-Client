package net.client;

import net.client.ime.ImeBridge;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Surfaces;
import net.client.ui.md3.widget.Md3Text;
import net.client.ui.md3.widget.Md3TextField;
import net.client.ui.UiScale;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

/** 自定义自身名称编辑器：只影响本客户端看到的名牌，不修改服务器数据。 */
public class NameTagSettingsScreen extends Screen {
   private final Screen parent;
   private final Md3Canvas canvas = new Md3Canvas();
   private final Md3TextField field = new Md3TextField();

   private float cardX;
   private float cardY;
   private float cardW;
   private float cardH;
   private boolean compact;
   private boolean mouseDown;
   private long lastNanos;
   private float dt;

   public NameTagSettingsScreen(Screen parent) {
      this.parent = parent;
   }

   @Override
   public void init() {
      Keyboard.enableRepeatEvents(true);
      this.buttons.clear();
      this.compact = this.height < 300f;
      this.cardW = Math.min(520f, this.width - 24f);
      this.cardH = Math.min(this.compact ? 168f : 220f, this.height - 16f);
      this.cardX = (this.width - this.cardW) / 2f;
      this.cardY = (this.height - this.cardH) / 2f;

      this.field.variant = Md3TextField.Variant.FILLED;
      this.field.label = ClientConfig.t("自身名称", "Own name");
      this.field.supporting = ClientConfig.t("仅自己客户端可见，支持 § 颜色码", "Only visible on your client; § color codes supported");
      this.field.maxLength = 32;
      this.field.surface = ClientTheme.get().colors.surfaceContainerHigh;
      this.field.text = ClientConfig.customSelfNameText == null ? "" : ClientConfig.customSelfNameText;
      this.field.setBounds(this.cardX + 24f, this.cardY + (this.compact ? 50f : 64f),
            this.cardW - 48f, this.compact ? 48f : 56f);
      this.field.focused = true;
   }

   @Override
   public void render(int mouseX, int mouseY, float tickDelta) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      long now = System.nanoTime();
      this.dt = this.lastNanos == 0L ? 0.016f : Math.min(0.05f, (now - this.lastNanos) / 1.0E9f);
      this.lastNanos = now;

      super.render(mouseX, mouseY, tickDelta);
      Md3Theme t = ClientTheme.get();
      this.canvas.begin(this.width, this.height);
      ClientUi.backdrop(this.canvas, t, this.width, this.height,
            this.client != null && this.client.world != null);
      this.canvas.fill(0f, 0f, this.width, this.height, Md3Colors.alpha(t.colors.scrim, 0.58f));
      Md3Surfaces.dialog(this.canvas, t, this.cardX, this.cardY, this.cardW, this.cardH);

      this.canvas.text(ClientConfig.t("自定义自身名称", "Custom own name"),
            this.cardX + 24f, this.cardY + (this.compact ? 16f : 22f), Md3Type.TITLE_MEDIUM, t.colors.onSurface);
      this.field.render(this.canvas, t, mouseX, mouseY, this.mouseDown, this.dt);

      if (this.field.focused) {
         ImeBridge.onFieldRender((int)this.field.x + 16, (int)this.field.y + 28,
               (int)this.field.w - 32, this.field.text, this.field.text.length(), true);
      }

      float bw = this.compact ? 88f : 104f;
      float bh = this.compact ? 28f : 40f;
      float by = this.cardY + this.cardH - (this.compact ? 46f : 60f);
      float saveX = this.cardX + this.cardW - 24f - bw;
      float cancelX = saveX - 8f - bw;
      boolean saveHot = ClientUi.hit(mouseX, mouseY, saveX, by, bw, bh);
      this.canvas.roundRect(saveX, by, bw, bh, bh / 2f,
            saveHot ? Md3Colors.composite(Md3Colors.alpha(t.colors.onPrimary, 0.12f), t.colors.primary) : t.colors.primary);
      Md3Text.centered(this.canvas, ClientConfig.t("保存", "Save"), saveX + bw / 2f, by + bh / 2f,
            Md3Type.LABEL_LARGE, t.colors.onPrimary);

      boolean cancelHot = ClientUi.hit(mouseX, mouseY, cancelX, by, bw, bh);
      this.canvas.roundRect(cancelX, by, bw, bh, bh / 2f,
            cancelHot ? t.colors.surfaceContainerHighest : t.colors.surfaceContainerLow);
      Md3Text.centered(this.canvas, ClientConfig.t("取消", "Cancel"), cancelX + bw / 2f, by + bh / 2f,
            Md3Type.LABEL_LARGE, t.colors.onSurface);
      this.canvas.end();
   }

   @Override
   protected void mouseClicked(int mouseX, int mouseY, int button) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      if (button == 0) {
         this.mouseDown = true;
      }
      if (button != 0) {
         return;
      }

      if (ClientUi.hit(mouseX, mouseY, this.field.x, this.field.y, this.field.w, this.field.h)) {
         this.field.focused = true;
         return;
      }

      float bw = this.compact ? 88f : 104f;
      float bh = this.compact ? 28f : 40f;
      float by = this.cardY + this.cardH - (this.compact ? 46f : 60f);
      float saveX = this.cardX + this.cardW - 24f - bw;
      float cancelX = saveX - 8f - bw;
      if (ClientUi.hit(mouseX, mouseY, saveX, by, bw, bh)) {
         this.saveAndClose();
      } else if (ClientUi.hit(mouseX, mouseY, cancelX, by, bw, bh)) {
         this.close();
      }
   }

   @Override
   protected void mouseReleased(int mouseX, int mouseY, int button) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      this.mouseDown = false;
   }

   @Override
   protected void keyPressed(char ch, int code) {
      if (code == 28 || code == 156) {
         this.saveAndClose();
      } else if (code == 1) {
         this.close();
      } else if (ImeBridge.handleKey(ch, code)) {
         // consumed by the IME
      } else if (code == 14) {
         this.field.backspace();
      } else if (ch >= 32 && ch != 127) {
         this.field.typeChar(ch);
      }
   }

   private void saveAndClose() {
      String name = this.field.text == null ? "" : this.field.text.trim();
      if (name.length() > 32) {
         name = name.substring(0, 32);
      }
      ClientConfig.customSelfNameText = name;
      ClientConfig.customSelfName = !name.isEmpty();
      ClientConfig.validate();
      ClientConfig.save();
      this.close();
   }

   private void close() {
      Keyboard.enableRepeatEvents(false);
      if (this.client != null) {
         this.client.setScreen(this.parent);
      }
   }
}
