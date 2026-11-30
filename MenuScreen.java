package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
   public MenuScreen() {
      super(Text.literal("Valkyr Client"));
   }

   @Override
   public void render(DrawContext context, int mouseX, int mouseY, float delta) {
      super.render(context, mouseX, mouseY, delta);
      MinecraftClient mc = MinecraftClient.getInstance();
      Draw d = new Draw(context, mc);

      int panelW = 240;
      int panelH = Math.min(this.height - 40, 260);
      int px = (this.width - panelW) / 2;
      int py = (this.height - panelH) / 2;

      d.rrect(px, py, px + panelW, py + panelH, 4, 0xE6111318);
      d.outline(px, py, px + panelW, py + panelH, 0xFF38BDF8);
      d.centerText("VALKYR CLIENT (1.21.11)", this.width / 2, py + 10, 0xFFFFFFFF);

      int y = py + 28;
      for (Module m : ValkyrClient.moduleManager().getModules()) {
         if (y + 16 > py + panelH - 28) {
            break;
         }
         int rowBg = m.enabled ? 0x5522C55E : 0x551F2937;
         d.rect(px + 10, y, px + panelW - 10, y + 14, rowBg);
         d.text(m.name, px + 16, y + 3, 0xFFFFFFFF);
         d.text(m.enabled ? "ON" : "OFF", px + panelW - 36, y + 3, m.enabled ? 0xFF4ADE80 : 0xFFF87171);
         y += 17;
      }

      d.rect(px + 10, py + panelH - 22, px + panelW - 10, py + panelH - 8, 0xFF2563EB);
      d.centerText("Open HUD Editor", this.width / 2, py + panelH - 19, 0xFFFFFFFF);
   }

   @Override
   public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
      double mouseX = click.x();
      double mouseY = click.y();
      MinecraftClient mc = MinecraftClient.getInstance();

      int panelW = 240;
      int panelH = Math.min(this.height - 40, 260);
      int px = (this.width - panelW) / 2;
      int py = (this.height - panelH) / 2;

      if (mouseX >= px + 10 && mouseX <= px + panelW - 10 && mouseY >= py + panelH - 22 && mouseY <= py + panelH - 8) {
         mc.setScreen(new HudEditorScreen());
         return true;
      }

      int y = py + 28;
      for (Module m : ValkyrClient.moduleManager().getModules()) {
         if (y + 16 > py + panelH - 28) {
            break;
         }
         if (mouseX >= px + 10 && mouseX <= px + panelW - 10 && mouseY >= y && mouseY <= y + 14) {
            m.setEnabled(!m.enabled, mc);
            return true;
         }
         y += 17;
      }

      return super.mouseClicked(click, doubled);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }
}
