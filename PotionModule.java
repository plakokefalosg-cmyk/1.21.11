package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;

public class PotionModule extends Module {
   public PotionModule() {
      super("potions", "Potion Status", true, 4, 300);
   }

   @Override
   public void render(Draw d) {
      if (d.mc.player == null) {
         return;
      }
      int row = 0;

      for (StatusEffectInstance e : d.mc.player.getStatusEffects()) {
         StatusEffect effect = e.getEffectType().value();
         String name = effect.getName().getString() + " " + (e.getAmplifier() + 1);
         int secs = e.getDuration() / 20;
         String time = e.isInfinite() ? "**:**" : String.format("%d:%02d", secs / 60, secs % 60);
         int c = !e.isInfinite() && secs < 10 ? -43691 : this.col();
         d.text(name + " (" + time + ")", 0, row * 11, c);
         ++row;
      }
   }

   @Override
   public int width(Draw d) {
      return 110;
   }

   @Override
   public int height(Draw d) {
      return 40;
   }
}
