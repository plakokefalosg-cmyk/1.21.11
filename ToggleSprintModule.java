package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.MinecraftClient;

public class ToggleSprintModule extends Module {
   public ToggleSprintModule() {
      super("togglesprint", "Toggle Sprint", true, 0, 0);
   }

   @Override
   public boolean isHud() {
      return false;
   }

   @Override
   public void tick(MinecraftClient mc) {
      if (mc.currentScreen == null && mc.player != null && mc.options.forwardKey.isPressed() && !mc.player.isSneaking()) {
         mc.options.sprintKey.setPressed(true);
      }
   }
}
