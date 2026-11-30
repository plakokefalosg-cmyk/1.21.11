package dev.valkyr.client.module;

import dev.valkyr.client.modules.*;
import dev.valkyr.client.util.Stats;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public class ModuleManager {
   private final List<Module> modules = new ArrayList<>();

   public ModuleManager() {
      MinecraftClient mc = MinecraftClient.getInstance();
      modules.add(new TextModule("fps", "FPS Counter", true, 4, 4, () -> "FPS: " + Stats.fps(mc)));
      modules.add(new TextModule("coords", "Coordinates", true, 4, 24, () -> "XYZ: " + Stats.coords(mc)));
      modules.add(new TextModule("ping", "Ping", false, 4, 44, () -> "Ping: " + Stats.ping(mc) + "ms"));
      modules.add(new ArmorModule());
      modules.add(new KeystrokesModule());
      modules.add(new PotionModule());
      modules.add(new WaypointModule());
      modules.add(new FullbrightModule());
      modules.add(new PotatoModule());
      modules.add(new StreamerModule());
      modules.add(new ToggleSneakModule());
      modules.add(new ToggleSprintModule());
      modules.add(new ZoomModule());
   }

   public List<Module> getModules() {
      return Collections.unmodifiableList(modules);
   }

   public <T extends Module> T get(Class<T> clazz) {
      for (Module m : modules) {
         if (clazz.isInstance(m)) {
            return clazz.cast(m);
         }
      }
      return null;
   }

   public void tickAll(MinecraftClient mc) {
      for (Module m : modules) {
         if (m.enabled) {
            m.tick(mc);
         }
      }
   }
}
