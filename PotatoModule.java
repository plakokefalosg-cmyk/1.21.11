package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

public class PotatoModule extends OptionBoostModule {
   public static boolean active = false;
   private final Module.Opt lowDist = this.opt("lowdist", "Lowest render distance (4)", true);
   private final Module.Opt effects = this.opt("effects", "Cut view bob, hurt cam & FOV effects", true);
   private final Module.Opt mips = this.opt("mips", "Mipmaps off", true);

   public PotatoModule() {
      super("potato", "Potato Mode");
   }

   @Override
   protected void applyAll(MinecraftClient mc, boolean master) {
      active = master;
      GameOptions o = mc.options;
      this.apply("rd", o.getViewDistance(), master && this.lowDist.value, (v) -> Math.min(v, 4));
      this.apply("sd", o.getSimulationDistance(), master, (v) -> Math.min(v, 5));
      this.apply("shadow", o.getEntityShadows(), master, (v) -> false);
      this.apply("blend", o.getBiomeBlendRadius(), master, (v) -> 0);
      this.apply("scale", o.getEntityDistanceScaling(), master, (v) -> Math.min(v, 0.5D));
      this.apply("vsync", o.getEnableVsync(), master, (v) -> false);
      this.apply("fps", o.getMaxFps(), master, (v) -> 260);
      this.apply("mips", o.getMipmapLevels(), master && this.mips.value, (v) -> 0);
      this.apply("bob", o.getBobView(), master && this.effects.value, (v) -> false);
      this.apply("fovfx", o.getFovEffectScale(), master && this.effects.value, (v) -> 0.0D);
      this.apply("screenfx", o.getDistortionEffectScale(), master && this.effects.value, (v) -> 0.0D);
      this.apply("hurt", o.getDamageTiltStrength(), master && this.effects.value, (v) -> 0.0D);
   }
}
