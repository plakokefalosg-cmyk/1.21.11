package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class FullbrightModule extends Module {
   public FullbrightModule() {
      super("fullbright", "Fullbright", false, 0, 0);
   }

   @Override
   public boolean isHud() {
      return false;
   }

   @Override
   public void tick(MinecraftClient mc) {
      if (mc.player == null) {
         return;
      }
      StatusEffectInstance cur = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
      if (cur == null || cur.getDuration() < 400) {
         mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
      }
   }

   @Override
   public void onDisable(MinecraftClient mc) {
      if (mc != null && mc.player != null) {
         mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
      }
   }
}
