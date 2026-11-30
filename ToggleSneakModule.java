package dev.valkyr.client.modules;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class ToggleSneakModule extends Module {
   private boolean sneaking;
   private boolean forced;

   public ToggleSneakModule() {
      super("togglesneak", "Toggle Sneak", false, 0, 0);
   }

   @Override
   public boolean isHud() {
      return false;
   }

   @Override
   public void tick(MinecraftClient mc) {
      while (ValkyrClient.sneakKey != null && ValkyrClient.sneakKey.wasPressed()) {
         this.sneaking = !this.sneaking;
      }

      if (this.sneaking && mc.currentScreen == null) {
         mc.options.sneakKey.setPressed(true);
         this.forced = true;
      } else if (this.forced) {
         this.forced = false;
         mc.options.sneakKey.setPressed(false);
      }
   }

   @Override
   public void onDisable(MinecraftClient mc) {
      if (this.forced && mc != null && mc.options != null) {
         mc.options.sneakKey.setPressed(false);
      }

      this.forced = false;
      this.sneaking = false;
   }
}
