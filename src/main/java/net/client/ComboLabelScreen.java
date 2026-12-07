package net.client;

import net.client.ime.ImeBridge;
import net.client.settings.SettingsSpec;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.ui.UiScale;
import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3Text;
import net.client.ui.md3.widget.Md3TextField;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

/**
 * 1.0.7：连击计数器的文字输入页。
 *
 * <p>连击文字默认是 "Combo"，这里允许改成任意短字符串（比如「滚木」），改完直接显示成
 * 「6 滚木」——数字永远在前，文字只是替换标签部分，具体排版由「连击显示格式」决定。</p>
 *
 * <p>中文输入沿用登录框那套 {@link ImeBridge}：Windows 下走原生 IMM32，
 * 其他平台能不能打中文取决于系统输入法，这一点和客户端其它输入框完全一致。</p>
 */
public class ComboLabelScreen extends Screen {
   private final Screen parent;
   /** 哪一个 HUD 的标签：连击 / CPS / FPS 共用一个输入页。 */
   private final int targetKey;
   private final Md3Canvas canvas = new Md3Canvas();
   private final Md3TextField field = new Md3TextField();

   private float cardX;
   private float cardY;
   private float cardW;
   private float cardH;
   private boolean focused = true;
   private boolean mouseDown;
   private long lastNanos;
   private float dt;

   public ComboLabelScreen(Screen parent) {
      this(parent, SettingsSpec.COMBO_TEXT);
   }

   public ComboLabelScreen(Screen parent, int targetKey) {
      this.parent = parent;
      this.targetKey = targetKey;
   }

   private String title() {
      if (this.targetKey == SettingsSpec.CPS_TEXT) {
         return ClientConfig.t("CPS 文字", "CPS label");
      }
      if (this.targetKey == SettingsSpec.FPS_TEXT) {
         return ClientConfig.t("FPS 文字", "FPS label");
      }
      return ClientConfig.t("连击文字", "Combo label");
   }

   private String current() {
      if (this.targetKey == SettingsSpec.CPS_TEXT) {
         return ClientConfig.cpsText;
      }
      if (this.targetKey == SettingsSpec.FPS_TEXT) {
         return ClientConfig.fpsText;
      }
      return ClientConfig.comboText;
   }

   @Override
   public void init() {
      this.buttons.clear();
      this.field.variant = Md3TextField.Variant.FILLED;
      this.field.label = "显示文字";
      this.field.supporting = "";
      this.field.maxLength = 16;
      // 26.12.06_2：不再回落成 "Combo"——FPS/CPS 页打开时就是它们自己当前的值，空就是空。
      String cur = this.current();
      this.field.text = cur == null ? "" : cur;

      this.cardW = Math.min(380f, this.width - 24f);
      this.cardH = 190f;
      this.cardX = (this.width - this.cardW) / 2f;
      this.cardY = (this.height - this.cardH) / 2f;
      this.field.setBounds(this.cardX + 24f, this.cardY + 62f, this.cardW - 48f, 52f);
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

      this.canvas.shadow(this.cardX, this.cardY, this.cardW, this.cardH, 28f, 4);
      this.canvas.roundRect(this.cardX, this.cardY, this.cardW, this.cardH, 28f,
            t.colors.surfaceContainerHigh);

      this.canvas.text(this.title(), this.cardX + 24f, this.cardY + 22f,
            Md3Type.TITLE_LARGE, t.colors.onSurface);

      this.field.focused = this.focused;
      this.field.surface = t.colors.surfaceContainerHigh;
      this.field.render(this.canvas, t, mouseX, mouseY, this.mouseDown, this.dt);
      if (this.focused) {
         ImeBridge.onFieldRender((int)this.field.x + 16, (int)this.field.y + 28,
               (int)this.field.w - 32, this.field.text, this.field.text.length(), true);
      }

      float bw = 92f;
      float by = this.cardY + this.cardH - 20f - 40f;
      float okX = this.cardX + this.cardW - 24f - bw;
      float cancelX = okX - 8f - bw;

      boolean okHot = ClientUi.hit(mouseX, mouseY, okX, by, bw, 40f);
      this.canvas.roundRect(okX, by, bw, 40f, 20f,
            okHot ? Md3Colors.composite(Md3Colors.alpha(t.colors.onPrimary, 0.12f), t.colors.primary)
                  : t.colors.primary);
      Md3Text.centered(this.canvas, "完成", okX + bw / 2f, by + 20f, Md3Type.LABEL_LARGE,
            t.colors.onPrimary);

      boolean cancelHot = ClientUi.hit(mouseX, mouseY, cancelX, by, bw, 40f);
      this.canvas.roundRect(cancelX, by, bw, 40f, 20f,
            cancelHot ? t.colors.surfaceContainerHighest : t.colors.surfaceContainerLow);
      Md3Text.centered(this.canvas, "取消", cancelX + bw / 2f, by + 20f, Md3Type.LABEL_LARGE,
            t.colors.onSurface);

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
         this.focused = true;
         return;
      }
      float bw = 92f;
      float by = this.cardY + this.cardH - 20f - 40f;
      float okX = this.cardX + this.cardW - 24f - bw;
      float cancelX = okX - 8f - bw;
      if (ClientUi.hit(mouseX, mouseY, okX, by, bw, 40f)) {
         ClientUi.click();
         this.submit();
         return;
      }
      if (ClientUi.hit(mouseX, mouseY, cancelX, by, bw, 40f)) {
         ClientUi.click();
         this.back();
      }
   }

   @Override
   protected void mouseReleased(int mouseX, int mouseY, int button) {
      this.mouseDown = false;
   }

   @Override
   protected void keyPressed(char id, int code) {
      if (code == 1) {
         this.back();
         return;
      }
      if (code == Keyboard.KEY_RETURN || code == 156) {
         this.submit();
         return;
      }
      if (ImeBridge.handleKey(id, code)) {
         return;
      }
      if (code == Keyboard.KEY_BACK) {
         this.field.backspace();
      } else if (id >= 32 && id != 127) {
         this.field.typeChar(id);
      }
   }

   private void submit() {
      // 什么都不输入就真的什么字符都不显示（数字照常画）。
      String text = this.field.text == null ? "" : this.field.text.trim();
      if (this.targetKey == SettingsSpec.CPS_TEXT) {
         ClientConfig.cpsText = text;
      } else if (this.targetKey == SettingsSpec.FPS_TEXT) {
         ClientConfig.fpsText = text;
      } else {
         ClientConfig.comboText = text;
      }
      ClientConfig.save();
      this.back();
   }

   private void back() {
      if (this.parent != null) {
         this.client.setScreen(this.parent);
      } else {
         this.client.setScreen(null);
      }
   }
}
