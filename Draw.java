package dev.valkyr.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public class Draw {
   public final DrawContext g;
   public final MinecraftClient mc;

   public Draw(DrawContext g, MinecraftClient mc) {
      this.g = g;
      this.mc = mc;
   }

   public void text(String s, int x, int y, int color) {
      this.g.drawTextWithShadow(this.mc.textRenderer, s, x, y, color);
   }

   public int width(String s) {
      return this.mc.textRenderer.getWidth(s);
   }

   public int lineHeight() {
      return this.mc.textRenderer.fontHeight;
   }

   public void rect(int x1, int y1, int x2, int y2, int argb) {
      this.g.fill(x1, y1, x2, y2, argb);
   }

   public void outline(int x1, int y1, int x2, int y2, int argb) {
      this.rect(x1, y1, x2, y1 + 1, argb);
      this.rect(x1, y2 - 1, x2, y2, argb);
      this.rect(x1, y1, x1 + 1, y2, argb);
      this.rect(x2 - 1, y1, x2, y2, argb);
   }

   public void item(ItemStack s, int x, int y) {
      this.g.drawItem(s, x, y);
      this.g.drawStackOverlay(this.mc.textRenderer, s, x, y);
   }

   public void texture(Identifier tex, int x, int y, int w, int h, int texW, int texH) {
      this.g.drawTexture(RenderLayer::getGuiTextured, tex, x, y, 0.0F, 0.0F, w, h, texW, texH);
   }

   public void rrect(int x1, int y1, int x2, int y2, int r, int argb) {
      r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
      if (r == 0) {
         this.rect(x1, y1, x2, y2, argb);
      } else {
         this.rect(x1, y1 + r, x2, y2 - r, argb);

         for (int i = 0; i < r; ++i) {
            double dy = (double)(r - i) - 0.5D;
            int inset = r - (int)Math.round(Math.sqrt((double)(r * r) - dy * dy));
            this.rect(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, argb);
            this.rect(x1 + inset, y2 - 1 - i, x2 - inset, y2 - i, argb);
         }
      }
   }

   public void textScaled(String s, int x, int y, int color, float scale) {
      Matrix3x2fStack matrices = this.g.getMatrices();
      matrices.pushMatrix();
      matrices.translate((float)x, (float)y);
      matrices.scale(scale, scale);
      this.text(s, 0, 0, color);
      matrices.popMatrix();
   }

   public void centerText(String s, int cx, int y, int color) {
      this.text(s, cx - this.width(s) / 2, y, color);
   }

   public static int lerpColor(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int ar = a >> 16 & 255;
      int ag = a >> 8 & 255;
      int ab = a & 255;
      int br = b >> 16 & 255;
      int bg = b >> 8 & 255;
      int bb = b & 255;
      return -16777216
         | (int)((float)ar + (float)(br - ar) * t) << 16
         | (int)((float)ag + (float)(bg - ag) * t) << 8
         | (int)((float)ab + (float)(bb - ab) * t);
   }

   public static int rainbow(float offset) {
      float h = (float)(((double)System.currentTimeMillis() * 3.0E-4 * (double)Theme.rgbSpeed + (double)offset) % 1.0D);
      if (h < 0.0F) {
         ++h;
      }

      float r = 0.0F;
      float g = 0.0F;
      float b = 0.0F;
      float x = h * 6.0F;
      int i = (int)x;
      float f = x - (float)i;
      float q = 1.0F - f;
      switch (i % 6) {
         case 0 -> {
            r = 1.0F;
            g = f;
         }
         case 1 -> {
            r = q;
            g = 1.0F;
         }
         case 2 -> {
            g = 1.0F;
            b = f;
         }
         case 3 -> {
            g = q;
            b = 1.0F;
         }
         case 4 -> {
            r = f;
            b = 1.0F;
         }
         default -> {
            r = 1.0F;
            b = q;
         }
      }

      return -16777216 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
   }

   public void spaced(String s, int x, int y, int color, int spacing) {
      int cx = x;

      for (int i = 0; i < s.length(); ++i) {
         String c = String.valueOf(s.charAt(i));
         this.text(c, cx, y, color);
         cx += this.width(c) + spacing;
      }
   }

   public int spacedWidth(String s, int spacing) {
      int w = 0;

      for (int i = 0; i < s.length(); ++i) {
         w += this.width(String.valueOf(s.charAt(i))) + spacing;
      }

      return Math.max(0, w - spacing);
   }

   public void spacedCenter(String s, int cx, int y, int color, int spacing) {
      this.spaced(s, cx - this.spacedWidth(s, spacing) / 2, y, color, spacing);
   }
}
