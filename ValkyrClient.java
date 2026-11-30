package dev.valkyr.client;

import dev.valkyr.client.gui.MenuScreen;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.module.ModuleManager;
import dev.valkyr.client.util.Cps;
import dev.valkyr.client.util.Draw;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ValkyrClient implements ClientModInitializer {
   public static final String MOD_ID = "valkyrclient";
   public static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

   public static KeyBinding menuKey;
   public static KeyBinding sneakKey;
   public static KeyBinding waypointKey;
   public static KeyBinding zoomKey;

   private static ModuleManager moduleManager;

   public static ModuleManager moduleManager() {
      return moduleManager;
   }

   @Override
   public void onInitializeClient() {
      moduleManager = new ModuleManager();

      menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
         "key.valkyrclient.menu",
         InputUtil.Type.KEYSYM,
         GLFW.GLFW_KEY_RIGHT_SHIFT,
         CATEGORY
      ));
      sneakKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
         "key.valkyrclient.toggle_sneak",
         InputUtil.Type.KEYSYM,
         GLFW.GLFW_KEY_V,
         CATEGORY
      ));
      waypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
         "key.valkyrclient.waypoint",
         InputUtil.Type.KEYSYM,
         GLFW.GLFW_KEY_N,
         CATEGORY
      ));
      zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
         "key.valkyrclient.zoom",
         InputUtil.Type.KEYSYM,
         GLFW.GLFW_KEY_C,
         CATEGORY
      ));

      ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
      HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc.player == null || mc.options.hudHidden || mc.currentScreen instanceof MenuScreen || mc.currentScreen instanceof dev.valkyr.client.gui.HudEditorScreen) {
            return;
         }
         Draw d = new Draw(drawContext, mc);
         for (Module m : moduleManager.getModules()) {
            if (m.enabled && m.isHud()) {
               drawContext.getMatrices().pushMatrix();
               drawContext.getMatrices().translate((float)m.x, (float)m.y);
               m.render(d);
               drawContext.getMatrices().popMatrix();
            }
         }
      });
   }

   private void onClientTick(MinecraftClient mc) {
      Cps.poll(mc);

      while (menuKey.wasPressed()) {
         if (mc.currentScreen == null) {
            mc.setScreen(new MenuScreen());
         }
      }

      moduleManager.tickAll(mc);
   }
}
