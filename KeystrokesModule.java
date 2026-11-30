package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.option.GameOptions;

public class KeystrokesModule extends Module {
   private static final int S = 22;
   private static final int GAP = 2;
   private final Module.Opt mouse = this.opt("mouse", "Mouse buttons", true);
   private final Module.Opt cps = this.opt("cps", "Show CPS on buttons", true);
   private final Module.Opt space = this.opt("space", "Space bar", true);
   private final Module.Opt extra = this.opt("extra", "Shift & Sprint keys", false);
   private final Module.Opt fade = this.opt("fade", "Press fade animation", true);
   private final Map<String, Float> fades = new HashMap<>();

   public KeystrokesModule() {
      super("keystrokes", "Keystrokes", true, 4, 130);
      this.color = -12594992;
   }

   @Override
   public void render(Draw d) {
      GameOptions o = d.mc.options;
      int w = 70;
      this.key(d, "w", "W", 24, 0, 22, 22, o.forwardKey.isPressed());
      this.key(d, "a", "A", 0, 24, 22, 22, o.leftKey.isPressed());
      this.key(d, "s", "S", 24, 24, 22, 22, o.backKey.isPressed());
      this.key(d, "d", "D", 48, 24, 22, 22, o.rightKey.isPressed());
      int y = 48;
      int half = (w - 2) / 2;
      if (this.mouse.value) {
         String lmbLabel = "LMB" + (this.cps.value ? " " + Cps.left() : "");
         String rmbLabel = "RMB" + (this.cps.value ? " " + Cps.right() : "");
         this.key(d, "lmb", lmbLabel, 0, y, half, 18, o.attackKey.isPressed());
         this.key(d, "rmb", rmbLabel, half + 2, y, half, 18, o.useKey.isPressed());
         y += 20;
      }

      if (this.extra.value) {
         this.key(d, "shift", "SHIFT", 0, y, half, 18, o.sneakKey.isPressed());
         this.key(d, "sprint", "SPRINT", half + 2, y, half, 18, o.sprintKey.isPressed());
         y += 20;
      }

      if (this.space.value) {
         this.key(d, "space", "SPACE", 0, y, w, 12, o.jumpKey.isPressed());
      }
   }

   private void key(Draw d, String id, String label, int x, int y, int w, int h, boolean down) {
      float f = this.fades.getOrDefault(id, 0.0F);
      f += ((down ? 1.0F : 0.0F) - f) * (this.fade.value ? 0.35F : 1.0F);
      if (Math.abs((down ? 1.0F : 0.0F) - f) < 0.02F) {
         f = down ? 1.0F : 0.0F;
      }

      this.fades.put(id, f);
      int pressed = this.col();
      int rgbPart = Draw.lerpColor(-15854565, pressed, f) & 16777215;
      int alpha = (int)((this.background ? 160.0F * this.opacity / 0.9F : 48.0F) + 64.0F * f) & 255;
      d.rrect(x, y, x + w, y + h, 2, alpha << 24 | rgbPart);
      int text = Draw.lerpColor(-1, -16772072, f);
      d.text(label, x + (w - d.width(label)) / 2, y + (h - d.lineHeight()) / 2 + 1, text);
   }

   @Override
   public int width(Draw d) {
      return 70;
   }

   @Override
   public int height(Draw d) {
      return 48 + (this.mouse.value ? 20 : 0) + (this.extra.value ? 20 : 0) + (this.space.value ? 14 : 0);
   }
}
