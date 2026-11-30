package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;

public abstract class OptionBoostModule extends Module {
   protected static final Map<String, Object> saved = new HashMap<>();

   protected OptionBoostModule(String id, String name) {
      super(id, name, false, 0, 0);
   }

   @Override
   public boolean isHud() {
      return false;
   }

   @SuppressWarnings("unchecked")
   protected <T> void apply(String key, SimpleOption<T> inst, boolean on, UnaryOperator<T> f) {
      if (inst == null) {
         return;
      }
      if (on) {
         if (!saved.containsKey(key)) {
            saved.put(key, inst.getValue());
         }

         T target = f.apply((T)saved.get(key));
         if (!target.equals(inst.getValue())) {
            inst.setValue(target);
         }
      } else if (saved.containsKey(key)) {
         inst.setValue((T)saved.remove(key));
      }
   }

   protected abstract void applyAll(MinecraftClient mc, boolean master);

   @Override
   public void tick(MinecraftClient mc) {
      this.applyAll(mc, true);
   }

   @Override
   public void onDisable(MinecraftClient mc) {
      this.applyAll(mc, false);
   }
}
