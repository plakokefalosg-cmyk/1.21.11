package dev.valkyr.client.module;

import dev.valkyr.client.util.Draw;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;

public abstract class Module {
   public final String id;
   public final String name;
   public boolean enabled;
   public int x;
   public int y;
   public int color = 0xFFFFFFFF;
   public boolean background = true;
   public float opacity = 0.9F;
   public final List<Opt> options = new ArrayList<>();

   protected Module(String id, String name, boolean enabled, int x, int y) {
      this.id = id;
      this.name = name;
      this.enabled = enabled;
      this.x = x;
      this.y = y;
   }

   public boolean isHud() {
      return true;
   }

   public void tick(MinecraftClient mc) {
   }

   public void onEnable(MinecraftClient mc) {
   }

   public void onDisable(MinecraftClient mc) {
   }

   public void render(Draw d) {
   }

   public int width(Draw d) {
      return 80;
   }

   public int height(Draw d) {
      return 16;
   }

   public int col() {
      return this.color;
   }

   public void setEnabled(boolean enabled, MinecraftClient mc) {
      if (this.enabled == enabled) {
         return;
      }
      this.enabled = enabled;
      if (enabled) {
         this.onEnable(mc);
      } else {
         this.onDisable(mc);
      }
   }

   protected Opt opt(String id, String label, boolean defaultValue) {
      Opt o = new Opt(id, label, defaultValue);
      this.options.add(o);
      return o;
   }

   public static class Opt {
      public final String id;
      public final String label;
      public boolean value;

      public Opt(String id, String label, boolean value) {
         this.id = id;
         this.label = label;
         this.value = value;
      }
   }
}
