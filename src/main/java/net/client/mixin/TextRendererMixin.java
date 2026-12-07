package net.client.mixin;

import net.client.ui.md3.render.Md3Canvas;
import net.client.ui.md3.render.Md3Fonts;
import net.client.ui.md3.theme.Md3Type;
import net.client.ClientConfig;
import net.client.ui.ChatRenderFlag;
import net.client.ui.ScreenRenderFlag;
import java.nio.FloatBuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.ChatScreen;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


/**
 * “现代字体”开关：接管原版 TextRenderer 的所有文字，包括菜单、HUD、聊天、
 * 物品数量、实体名牌和 F3；使用 8px 高清 Noto MD3 常规字重，视觉尺寸贴近原版 9px 字。
 * § 颜色码按段解析，不再把带颜色码的聊天/名牌整串退回原版。
 */
@Mixin(TextRenderer.class)
public class TextRendererMixin {
   /**
    * 关闭「现代化字体」时仍要让阴影开关生效：直接把原版 draw 的 shadow 参数
    * 改成开关状态，否则主菜单等 drawWithShadow 调用永远带阴影。
    */
   @ModifyVariable(method = "draw(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true)
   private boolean client$fontShadowSwitch(boolean shadow) {
      // 1.0.3_29：字体阴影是独立开关；1.0.3_30 起客户端设置页常开。
      // 1.0.3：不再要求调用方原本就传 shadow=true，否则原版 draw(String,int,int,int)
      // 这类固定传 false 的调用永远拿不到阴影。
      return ScreenRenderFlag.forceFontShadow() || ClientConfig.fontShadow;
   }

   /**
    * 现代化字体接管后，原版 F3 / 聊天面板 / 按钮仍然用 {@code getStringWidth}
    * 算框宽。原来这里返回的是原版像素字宽度，现代字体更宽就会把字顶出框；
    * 现在直接返回现代图集的实际宽度（聊天栏用 CHAT_TEXT），框会按真实字宽收紧。
    */
   @Inject(method = "getStringWidth(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
   private void client$modernStringWidth(String text, CallbackInfoReturnable<Integer> cir) {
      if (text == null || text.isEmpty()) {
         return;
      }
      MinecraftClient client = MinecraftClient.getInstance();
      if (client == null) {
         return;
      }
      boolean forceMd3 = ClientConfig.modernFont
              || (ScreenRenderFlag.active()
                  && ScreenRenderFlag.isMd3Screen(client.currentScreen));
      if (!ClientConfig.modernFont && !forceMd3) {
         return;
      }
      Md3Type type;
      if (client$hasTransformedModelView()) {
         type = Md3Type.WORLD_TEXT;
      } else {
         type = ChatRenderFlag.active() ? Md3Type.CHAT_TEXT : Md3Type.VANILLA_TEXT;
      }
      cir.setReturnValue((int) Math.ceil(Md3Fonts.width(text, type)));
   }

   @Inject(method = "draw(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), cancellable = true)
   private void client$modernFont(String text, float x, float y, int color,
                                        boolean shadow, CallbackInfoReturnable<Integer> cir) {
      client$render(text, x, y, color, shadow, cir);
   }

   @Inject(method = "draw(Ljava/lang/String;III)I", at = @At("HEAD"), cancellable = true)
   private void client$modernFontInt(String text, int x, int y, int color,
                                           CallbackInfoReturnable<Integer> cir) {
      client$render(text, (float) x, (float) y, color, false, cir);
   }

   /**
    * 1.0.3_29：成就 / 教学 Toast 的正文走 drawTrimmed，不经过 draw，所以之前
    * 只有它会留在原版像素字。这里按同样的现代字体路径绘制，并按原调用的 maxWidth
    * 做裁剪，保证不会画出提示框。
    */
   @Inject(method = "drawTrimmed(Ljava/lang/String;IIII)V", at = @At("HEAD"), cancellable = true)
   private void client$modernTrimmed(String text, int x, int y, int maxWidth, int color,
                                     CallbackInfo ci) {
      if (text == null || text.isEmpty() || maxWidth <= 0) {
         return;
      }
      MinecraftClient client = MinecraftClient.getInstance();
      if (client == null) {
         return;
      }
      boolean forceMd3 = ClientConfig.modernFont
              || (ScreenRenderFlag.active()
                  && ScreenRenderFlag.isMd3Screen(client.currentScreen));
      if (!ClientConfig.modernFont && !forceMd3) {
         return;
      }
      int width = client.currentScreen != null ? client.currentScreen.width : client.width;
      int height = client.currentScreen != null ? client.currentScreen.height : client.height;
      boolean preserve = !client$isGuiProjection()
              || client.currentScreen == null
              || client.currentScreen instanceof ChatScreen
              || client$hasTransformedModelView();
      Md3Canvas canvas = new Md3Canvas();
      if (preserve) {
         canvas.beginPreserve(width, height);
      } else {
         // 原版文字（F3、聊天栏、原版界面）不跟随客户端 UI 窗口倍率，
         // 否则 UI 尺寸一改，F3 字和它背后的灰色框就会对不上。
         canvas.beginNoScale(width, height);
      }
      boolean worldText = preserve && client$hasTransformedModelView();
      canvas.pixelSnap = !worldText;
      int base = (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
      int lines = 1;
      for (int i = 0; i < text.length(); i++) {
         if (text.charAt(i) == '\n') {
            lines++;
         }
      }
      Md3Type type = client$vanillaType(worldText);
      canvas.pushClip(x, y - 2f, maxWidth, lines * type.lineHeight + 4f);
      if (ClientConfig.fontShadow || ScreenRenderFlag.forceFontShadow()) {
         // 阴影偏移必须按「当前变换下 1 个物理像素」换算，写死 1.0 个 GUI 单位
         // 在 HUD/界面被 GUI 缩放或模型矩阵缩放时会被一起放大，
         // 看起来就像阴影被甩到了字形外面。
         float off = client$shadowOffset(canvas);
         client$drawShadow(canvas, text, x + off, y - 1.5f + off, worldText);
      }
      client$drawFormatted(canvas, text, x, y - 1.5f, base, worldText);
      canvas.popClip();
      if (preserve) {
         canvas.endPreserve();
      } else {
         canvas.end();
      }
      ci.cancel();
   }

   private void client$render(String text, float x, float y, int color, boolean shadow,
                                     CallbackInfoReturnable<Integer> cir) {
      if (text == null || text.isEmpty()) {
         return;
      }
      MinecraftClient client = MinecraftClient.getInstance();
      if (client == null) {
         return;
      }
      // 客户端设置 / 回放 / 调色盘 / 资源包这些整页 MD3 界面强制使用 MD3 字体，
      // 不受「现代化字体」开关影响；其它原版界面才跟随开关。
      boolean forceMd3 = ClientConfig.modernFont
              || (ScreenRenderFlag.active()
                  && ScreenRenderFlag.isMd3Screen(client.currentScreen));
      if (!ClientConfig.modernFont && !forceMd3) {
         return;
      }

      int width = client.currentScreen != null ? client.currentScreen.width : client.width;
      int height = client.currentScreen != null ? client.currentScreen.height : client.height;

      // 原版计分板文字用 0x20FFFFFF（alpha 仅 0x20）。现代字体图集的抗锯齿
      // 像素本身还有 alpha，两者相乘会把白字再稀释成半透明灰。只针对这种
      // 低 alpha 的纯白文字抬到不透明；彩色/正常 HUD 文字不受影响。
      if (ClientConfig.modernFont && (color & 0x00FFFFFF) == 0x00FFFFFF
            && ((color >>> 24) & 0xFF) > 0 && ((color >>> 24) & 0xFF) < 0x40) {
         color |= 0xFF000000;
      }
      int base = (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
      Md3Canvas canvas = new Md3Canvas();
      // Preserve the caller's matrices for HUD text, chat, world text and the
      // 3D sign model in SignEditScreen.  Plain screen text still resets to a
      // clean ortho pass so depth-enabled GUI states cannot hide it.  Resetting
      // HUD/world matrices was what made chat disappear and sign text vanish.
      boolean preserve = !client$isGuiProjection()
              || client.currentScreen == null
              || client.currentScreen instanceof ChatScreen
              || client$hasTransformedModelView();
      if (preserve) {
         canvas.beginPreserve(width, height);
      } else {
         // 原版文字（F3、聊天栏、原版界面）不跟随客户端 UI 窗口倍率，
         // 否则 UI 尺寸一改，F3 字和它背后的灰色框就会对不上。
         canvas.beginNoScale(width, height);
      }
      // 世界空间的名牌/告示牌文字带有缩放和旋转，禁用 GUI 像素吸附；
      // 聊天栏、F3 和普通界面仍保持像素对齐。
      canvas.pixelSnap = !(preserve && client$hasTransformedModelView());
      // 原版 draw 的 y 是从字形顶部起算；9px 图集自带约 1.5px 的顶部留白，
      // 不补偿会让按钮/聊天/F3 整体看起来向下沉。聊天行额外上移 1.5px，
      // 避免文字贴着聊天面板底边。
      float glyphTop = y - (ChatRenderFlag.active() ? 3.0f : 1.5f);
      boolean worldText = preserve && client$hasTransformedModelView();
      // 阴影只由这里画一层：原版 drawWithShadow 的双层绘制已被 HEAD 取消，
      // Md3Fonts 在这条路径上也不再自动加影，避免出现两层黑边。
      if (ClientConfig.fontShadow || ScreenRenderFlag.forceFontShadow()) {
         float off = client$shadowOffset(canvas);
         client$drawShadow(canvas, text, x + off, glyphTop + off, worldText);
      }
      float drawnEnd = client$drawFormatted(canvas, text, x, glyphTop, base, worldText);
      if (preserve) {
         canvas.endPreserve();
      } else {
         canvas.end();
      }
      // TextRenderer#draw returns the x coordinate after the last glyph;
      // TextFieldWidget uses drawWithShadow's return value to place the caret.
      // Returning 0 made every input box put its caret at the left edge.
      int endX = (int) drawnEnd;
      if (shadow && !text.isEmpty()) endX++;
      cir.setReturnValue(endX);
   }

   /** 聊天栏/输入框单独用更小的字型，其余原版文字仍用 8px。 */
   private static Md3Type client$vanillaType(boolean worldText) {
      if (worldText) {
         return Md3Type.WORLD_TEXT;
      }
      return ChatRenderFlag.active() ? Md3Type.CHAT_TEXT : Md3Type.VANILLA_TEXT;
   }

   private float client$drawFormatted(Md3Canvas canvas, String text, float x, float y,
                                            int base, boolean worldText) {
      Md3Type type = client$vanillaType(worldText);
      int current = base;
      float pen = x;
      float top = y;
      for (int i = 0; i < text.length(); i++) {
         char ch = text.charAt(i);
         if (ch == '\n') {
            pen = x;
            top += type.lineHeight;
            continue;
         }
         if (ch == '\r') {
            continue;
         }
         if (ch == '\u00a7' && i + 1 < text.length()) {
            char code = Character.toLowerCase(text.charAt(++i));
            if (code == 'r') {
               current = base;
            } else {
               int rgb = client$legacyColor(code);
               if (rgb != -1) {
                  current = (base & 0xFF000000) | rgb;
               }
            }
            continue;
         }
         pen += Md3Fonts.draw(canvas, String.valueOf(ch), pen, top, type, current, false);
      }
      return pen;
   }

   /** 只画一层阴影，跳过 § 颜色码，颜色统一为半透明黑。 */
   private void client$drawShadow(Md3Canvas canvas, String text, float x, float y, boolean worldText) {
      Md3Type type = client$vanillaType(worldText);
      float pen = x;
      float top = y;
      for (int i = 0; i < text.length(); i++) {
         char ch = text.charAt(i);
         if (ch == '\n') {
            pen = x;
            top += type.lineHeight;
         } else if (ch == '\r') {
            // skip
         } else if (ch == '\u00a7' && i + 1 < text.length()) {
            i++;
         } else {
            pen += Md3Fonts.draw(canvas, String.valueOf(ch), pen, top, type, 0x99000000, false);
         }
      }
   }

   private static int client$legacyColor(char code) {
      switch (code) {
         case '0': return 0x000000;
         case '1': return 0x0000AA;
         case '2': return 0x00AA00;
         case '3': return 0x00AAAA;
         case '4': return 0xAA0000;
         case '5': return 0xAA00AA;
         case '6': return 0xFFAA00;
         case '7': return 0xAAAAAA;
         case '8': return 0x555555;
         case '9': return 0x5555FF;
         case 'a': return 0x55FF55;
         case 'b': return 0x55FFFF;
         case 'c': return 0xFF5555;
         case 'd': return 0xFF55FF;
         case 'e': return 0xFFFF55;
         case 'f': return 0xFFFFFF;
         default: return -1;
      }
   }



   private static boolean client$isGuiProjection() {
      FloatBuffer projection = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
      return Math.abs(projection.get(0)) < 0.02f && Math.abs(projection.get(5)) < 0.02f;
   }

   /**
    * 当前绘制状态下「1 个物理像素」等于多少 GUI 单位。
    *
    * <p>由画布像素比、客户端 UI 倍率和模型矩阵缩放三者相乘得到。之前的阴影直接
    * 偏移 1.0 个 GUI 单位，HUD 或界面一旦被缩放，这个偏移就跟着放大——高倍率下
    * 会偏出一大截，看起来阴影和字完全不贴合。
    */
   private static float client$shadowOffset(Md3Canvas canvas) {
      float pixel = canvas.pixelScale <= 0f ? 1f : canvas.pixelScale;
      float ui = canvas.uiScale <= 0f ? 1f : canvas.uiScale;
      float model = client$modelScale();
      float physicalPerUnit = pixel * ui * model;
      if (physicalPerUnit < 0.35f) physicalPerUnit = 0.35f;
      return 1f / physicalPerUnit;
   }

   /** 模型矩阵各轴缩放（取 X 轴长度，界面/HUD 基本都是等比缩放）。 */
   private static float client$modelScale() {
      FloatBuffer model = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, model);
      float sx = (float) Math.sqrt(model.get(0) * model.get(0)
              + model.get(1) * model.get(1));
      if (!Float.isFinite(sx) || sx <= 0.0001f) return 1f;
      return sx;
   }

   private static boolean client$hasTransformedModelView() {
      FloatBuffer model = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, model);
      // SignEditScreen draws the sign model with a GUI scale/rotation and then
      // the block renderer applies its own 0.015625 * 0.666 scale, so the net
      // scale is close to 1; detect rotation/translation instead.  Ordinary
      // screen text has an identity model-view here.
      return Math.abs(model.get(0) - 1f) > 0.04f
              || Math.abs(model.get(5) - 1f) > 0.04f
              || Math.abs(model.get(1)) > 0.04f
              || Math.abs(model.get(4)) > 0.04f
              || Math.abs(model.get(12)) > 0.05f
              || Math.abs(model.get(13)) > 0.05f
              || Math.abs(model.get(14)) > 0.05f;
   }
}
