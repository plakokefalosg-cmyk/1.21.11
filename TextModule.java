package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import java.util.function.Supplier;

public class TextModule extends Module {
   private final Supplier<String> textSupplier;

   public TextModule(String id, String name, boolean enabled, int x, int y, Supplier<String> textSupplier) {
      super(id, name, enabled, x, y);
      this.textSupplier = textSupplier;
   }

   @Override
   public void render(Draw d) {
      String label = this.textSupplier.get();
      if (this.background) {
         d.rrect(0, 0, this.width(d), this.height(d), 2, ((int)(this.opacity * 180.0F) << 24) | 0x111318);
      }
      d.text(label, 4, (this.height(d) - d.lineHeight()) / 2 + 1, this.col());
   }

   @Override
   public int width(Draw d) {
      return Math.max(48, d.width(this.textSupplier.get()) + 8);
   }

   @Override
   public int height(Draw d) {
      return d.lineHeight() + 6;
   }
}
