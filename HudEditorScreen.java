package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditorScreen extends Screen {
   private Module dragging = null;
   private int dragOffsetX;
   private int dragOffsetY;

   public HudEditorScreen() {
      super(Text.literal("Valkyr HUD Editor"));
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      MinecraftClient mc = MinecraftClient.getInstance();
      Draw d = new Draw(context, mc);
      d.centerText("HUD Editor - Drag modules (ESC to save)", this.width / 2, 12, 0xFFFFFFFF);

      for (Module m : ValkyrClient.moduleManager().getModules()) {
         if (!m.enabled || !m.isHud()) {
            continue;
         }
         int w = m.width(d);
         int h = m.height(d);
         d.outline(m.x - 1, m.y - 1, m.x + w + 1, m.y + h + 1, 0xAA38BDF8);
         context.getMatrices().pushMatrix();
         context.getMatrices().translate((float)m.x, (float)m.y);
         m.render(d);
         context.getMatrices().popMatrix();
      }
   }

   @Override
   public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
      double mouseX = click.x();
      double mouseY = click.y();
      MinecraftClient mc = MinecraftClient.getInstance();
      Draw d = new Draw(new DrawContext(mc, mc.getBufferBuilders().getEntityVertexConsumers()), mc);

      for (Module m : ValkyrClient.moduleManager().getModules()) {
         if (!m.enabled || !m.isHud()) {
            continue;
         }
         int w = m.width(d);
         int h = m.height(d);
         if (mouseX >= m.x && mouseX <= m.x + w && mouseY >= m.y && mouseY <= m.y + h) {
            this.dragging = m;
            this.dragOffsetX = (int)mouseX - m.x;
            this.dragOffsetY = (int)mouseY - m.y;
            return true;
         }
      }
      return super.mouseClicked(click, doubled);
   }

   @Override
   public boolean mouseDragged(net.minecraft.client.gui.Click click, double deltaX, double deltaY) {
      if (this.dragging != null) {
         this.dragging.x = (int)click.x() - this.dragOffsetX;
         this.dragging.y = (int)click.y() - this.dragOffsetY;
         return true;
      }
      return super.mouseDragged(click, deltaX, deltaY);
   }

   @Override
   public boolean mouseReleased(net.minecraft.client.gui.Click click) {
      if (this.dragging != null) {
         this.dragging = null;
         return true;
      }
      return super.mouseReleased(click);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }
}
