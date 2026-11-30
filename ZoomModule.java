package dev.valkyr.client.modules;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class ZoomModule extends Module {
   private Integer saved = null;

   public ZoomModule() {
      super("zoom", "Zoom", true, 0, 0);
   }

   @Override
   public boolean isHud() {
      return false;
   }

   @Override
   public void tick(MinecraftClient mc) {
      boolean zooming = ValkyrClient.zoomKey != null && ValkyrClient.zoomKey.isPressed() && mc.currentScreen == null;
      if (zooming && this.saved == null) {
         this.saved = mc.options.getFov().getValue();
         mc.options.getFov().setValue(30);
      } else if (!zooming && this.saved != null) {
         mc.options.getFov().setValue(this.saved);
         this.saved = null;
      }
   }

   @Override
   public void onDisable(MinecraftClient mc) {
      if (this.saved != null && mc != null && mc.options != null) {
         mc.options.getFov().setValue(this.saved);
         this.saved = null;
      }
   }
}
