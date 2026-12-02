package net.client;

import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.theme.Md3Colors;
import net.client.ui.md3.theme.Md3Theme;
import net.client.ui.md3.theme.Md3Type;
import net.client.ui.md3.widget.Md3IconButton;
import net.client.ui.md3.widget.Md3Progress;
import net.client.ui.md3.widget.Md3Text;
import net.client.ui.md3.widget.Md3TextField;
import java.util.concurrent.Callable;
import net.client.ime.ImeBridge;
import net.client.ui.ClientTheme;
import net.client.ui.ClientUi;
import net.client.util.Accounts;
import net.client.util.Auth;
import net.client.ui.UiScale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.lwjgl.input.Keyboard;

/**
 * Token 登录对话框（MD3）。
 *
 * <p>1.0.3_x：按需求删掉了离线、微软正版（设备码流程）和皮肤站三个登录入口，
 * 只保留 Token：粘贴令牌 → 校验 → 写入账号列表。类型参数保留在签名里，
 * 老调用点传 "offline"/"microsoft" 之类的值也会被当成 Token 处理。</p>
 */
public class AccountLoginScreen extends Screen {
   private final Screen parent;
   private final Md3Canvas canvas = new Md3Canvas();
   private final Md3IconButton closeButton = new Md3IconButton();
   private final Md3TextField tokenField = new Md3TextField();

   private boolean focused = true;
   private float cardX;
   private float cardY;
   private float cardW;
   private float cardH;
   private String status = "";
   private boolean busy;

   private long lastNanos;
   private float dt;
   private boolean mouseDown;
   private float time;

   public AccountLoginScreen(Screen parent, String type) {
      this.parent = parent;
   }

   @Override
   public void init() {
      this.buttons.clear();
      this.tokenField.variant = Md3TextField.Variant.FILLED;
      this.tokenField.label = Lang.tr("acc.f.token");
      this.tokenField.supporting = "";
      this.tokenField.masked = true;
      this.tokenField.maxLength = 256;
      this.tokenField.text = "";

      this.cardW = Math.min(440f, this.width - 24f);
      float desired = 64f + 52f + 8f + 34f + 84f;
      this.cardH = Math.min(desired, this.height - 16f);
      this.cardX = (this.width - this.cardW) / 2f;
      this.cardY = (this.height - this.cardH) / 2f;

      this.tokenField.setBounds(this.cardX + 24f, this.cardY + 64f, this.cardW - 48f, 52f);
      this.tokenField.surface = ClientTheme.get().colors.surfaceContainerHigh;

      this.closeButton.variant = Md3IconButton.Variant.STANDARD;
      this.closeButton.icon = "close";
      this.closeButton.setBounds(this.cardX + this.cardW - 50f, this.cardY + 12f, 38f, 38f);
   }

   @Override
   public void render(int mouseX, int mouseY, float tickDelta) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      long now = System.nanoTime();
      this.dt = this.lastNanos == 0L ? 0.016f : Math.min(0.05f, (now - this.lastNanos) / 1.0E9f);
      this.lastNanos = now;
      this.time += this.dt;

      super.render(mouseX, mouseY, tickDelta);
      Md3Theme t = ClientTheme.get();
      this.canvas.begin(this.width, this.height);
      ClientUi.backdrop(this.canvas, t, this.width, this.height,
              this.client != null && this.client.world != null);

      this.canvas.shadow(this.cardX, this.cardY, this.cardW, this.cardH, 28f, 4);
      this.canvas.roundRect(this.cardX, this.cardY, this.cardW, this.cardH, 28f,
              t.colors.surfaceContainerHigh);

      float iconX = this.cardX + 24f;
      float iconY = this.cardY + 18f;
      this.canvas.roundRect(iconX, iconY, 36f, 36f, 12f, t.colors.primaryContainer);
      this.canvas.icon("vpn_key", iconX + 8f, iconY + 8f, 20f, t.colors.onPrimaryContainer);
      this.canvas.text(Lang.tr("acc.token"), iconX + 46f, iconY + 9f,
              Md3Type.TITLE_LARGE, t.colors.onSurface);

      this.closeButton.surface = t.colors.surfaceContainerHigh;
      this.closeButton.render(this.canvas, t, mouseX, mouseY, this.mouseDown, this.dt);
      if (this.closeButton.consumeClick()) {
         this.back();
      }

      this.tokenField.focused = this.focused;
      this.tokenField.surface = t.colors.surfaceContainerHigh;
      this.tokenField.render(this.canvas, t, mouseX, mouseY, this.mouseDown, this.dt);
      if (this.focused) {
         ImeBridge.onFieldRender((int) this.tokenField.x + 16, (int) this.tokenField.y + 28,
                 (int) this.tokenField.w - 32, this.tokenField.text,
                 this.tokenField.text.length(), true);
      }

      float infoY = this.cardY + 64f + 60f + 2f;
      this.renderStatus(t, infoY);

      float by = this.cardY + this.cardH - 20f - 40f;
      float bw = 100f;
      float okX = this.cardX + this.cardW - 24f - bw;
      float cancelX = okX - 8f - bw;
      boolean okHot = ClientUi.hit(mouseX, mouseY, okX, by, bw, 40f);
      int okBase = this.busy ? Md3Colors.composite(
              Md3Colors.alpha(t.colors.onSurface, 0.12f), t.colors.primary) : t.colors.primary;
      if (okHot && !this.busy) {
         okBase = Md3Colors.composite(Md3Colors.alpha(t.colors.onPrimary, 0.12f),
                 t.colors.primary);
      }
      this.canvas.roundRect(okX, by, bw, 40f, 20f, okBase);
      String okLabel = this.busy ? Lang.tr("acc.waiting") : Lang.tr("acc.ok");
      Md3Text.centered(this.canvas, ClientUi.fit(this.canvas, okLabel, Md3Type.LABEL_LARGE, bw - 16f),
              okX + bw / 2f, by + 20f, Md3Type.LABEL_LARGE,
              this.busy ? Md3Colors.alpha(t.colors.onPrimary, 0.7f) : t.colors.onPrimary);

      boolean cancelHot = ClientUi.hit(mouseX, mouseY, cancelX, by, bw, 40f);
      this.canvas.roundRect(cancelX, by, bw, 40f, 20f,
              cancelHot ? t.colors.surfaceContainerHighest : t.colors.surfaceContainerLow);
      Md3Text.centered(this.canvas, Lang.tr("acc.cancel"), cancelX + bw / 2f, by + 20f,
              Md3Type.LABEL_LARGE, t.colors.onSurface);

      this.canvas.end();
   }

   private void renderStatus(Md3Theme t, float y) {
      if (this.busy) {
         Md3Progress.circular(this.canvas, this.cardX + 32f, y + 8f, 16f, 3f,
                 t.colors.primary, t.colors.surfaceContainerHighest, 0f, true, this.time);
         Md3Text.leftMiddle(this.canvas, ClientUi.fit(this.canvas, this.status, Md3Type.BODY_MEDIUM,
                 this.cardW - 72f), this.cardX + 52f, y + 8f, Md3Type.BODY_MEDIUM,
                 t.colors.onSurfaceVariant);
         return;
      }
      if (!this.status.isEmpty()) {
         boolean error = this.status.startsWith(Lang.tr("acc.err")) || this.status.startsWith("失败");
         Md3Text.leftMiddle(this.canvas, ClientUi.fit(this.canvas, this.status, Md3Type.BODY_MEDIUM,
                 this.cardW - 48f), this.cardX + 24f, y + 8f, Md3Type.BODY_MEDIUM,
                 error ? t.colors.error : t.colors.onSurfaceVariant);
      }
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
      if (ClientUi.hit(mouseX, mouseY, this.closeButton.x, this.closeButton.y,
              this.closeButton.w, this.closeButton.h)) {
         return;
      }
      if (ClientUi.hit(mouseX, mouseY, this.tokenField.x, this.tokenField.y,
              this.tokenField.w, this.tokenField.h)) {
         this.focused = true;
         return;
      }

      float by = this.cardY + this.cardH - 20f - 40f;
      float bw = 100f;
      float okX = this.cardX + this.cardW - 24f - bw;
      float cancelX = okX - 8f - bw;
      if (ClientUi.hit(mouseX, mouseY, okX, by, bw, 40f)) {
         if (!this.busy) {
            ClientUi.click();
            this.submit();
         }
         return;
      }
      if (ClientUi.hit(mouseX, mouseY, cancelX, by, bw, 40f)) {
         ClientUi.click();
         this.back();
      }
   }

   @Override
   protected void mouseReleased(int mouseX, int mouseY, int button) {
      mouseX = UiScale.mouseX(mouseX, this.width);
      mouseY = UiScale.mouseY(mouseY, this.height);
      this.mouseDown = false;
   }

   @Override
   protected void keyPressed(char id, int code) {
      if (code == 1) {
         this.back();
         return;
      }
      if (code == 28 || code == 156) {
         this.submit();
         return;
      }
      if (ImeBridge.handleKey(id, code)) {
         return;
      }
      if (code == 14) {
         this.tokenField.backspace();
      } else if (id >= 32 && id != 127) {
         this.tokenField.typeChar(id);
      }
   }

   private void back() {
      // 1.0.3_12：多账号管理页整页删除，账号入口直接就是本登录弹窗，
      // 登录完 / 点关闭都回上一层（没有上一层就回标题界面）。
      if (this.parent != null) {
         this.client.setScreen(this.parent);
      } else {
         this.client.setScreen(new net.minecraft.client.gui.screen.TitleScreen());
      }
   }

   private void submit() {
      if (this.busy) {
         return;
      }
      final String token = this.tokenField.text == null ? "" : this.tokenField.text.trim();
      if (token.isEmpty()) {
         this.status = Lang.tr("acc.err.token");
         return;
      }
      this.busy = true;
      this.status = Lang.tr("acc.waiting");
      Thread thread = new Thread(new Runnable() {
         @Override
         public void run() {
            try {
               final Accounts.Account account = Auth.fromToken(token);
               MinecraftClient.getInstance().execute(new Callable<Void>() {
                  public Void call() {
                     AccountLoginScreen.this.finish(account);
                     return null;
                  }
               });
            } catch (Exception e) {
               final String message = e.getMessage() == null
                       ? e.getClass().getSimpleName() : e.getMessage();
               MinecraftClient.getInstance().execute(new Callable<Void>() {
                  public Void call() {
                     AccountLoginScreen.this.busy = false;
                     AccountLoginScreen.this.status = Lang.tr("acc.err") + ": " + message;
                     return null;
                  }
               });
            }
         }
      }, "Client-TokenLogin");
      thread.setDaemon(true);
      thread.start();
   }

   private void finish(Accounts.Account account) {
      this.busy = false;
      Accounts.add(account);
      this.back();
   }

   @Override
   public boolean shouldPauseGame() {
      return false;
   }
}
