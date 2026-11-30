package dev.valkyr.client.modules;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public class WaypointModule extends Module {
   private final List<double[]> pts = new ArrayList<>();

   public WaypointModule() {
      super("waypoints", "Waypoints", false, 4, 190);
   }

   @Override
   public void tick(MinecraftClient mc) {
      if (mc.player == null) {
         return;
      }
      while (ValkyrClient.waypointKey != null && ValkyrClient.waypointKey.wasPressed()) {
         if (mc.player.isSneaking()) {
            this.pts.clear();
         } else {
            this.pts.add(new double[]{mc.player.getX(), mc.player.getY(), mc.player.getZ()});
         }
      }
   }

   @Override
   public void render(Draw d) {
      ClientPlayerEntity p = d.mc.player;
      if (p == null) {
         return;
      }
      if (this.pts.isEmpty()) {
         d.text("No waypoints (press N)", 0, 0, -7693912);
      } else {
         for (int i = 0; i < Math.min(6, this.pts.size()); ++i) {
            double[] w = this.pts.get(i);
            double dx = w[0] - p.getX();
            double dy = w[1] - p.getY();
            double dz = w[2] - p.getZ();
            int dist = (int)Math.sqrt(dx * dx + dy * dy + dz * dz);
            d.text("WP" + (i + 1) + ": " + dist + "m  (" + (int)w[0] + ", " + (int)w[1] + ", " + (int)w[2] + ")", 0, i * 11, this.col());
         }
      }
   }

   @Override
   public int width(Draw d) {
      return 130;
   }

   @Override
   public int height(Draw d) {
      return 40;
   }
}
