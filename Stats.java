package dev.valkyr.client.util;

import net.minecraft.client.MinecraftClient;

public class Stats {
   public static int fps(MinecraftClient mc) {
      return mc != null ? mc.getCurrentFps() : 0;
   }

   public static String coords(MinecraftClient mc) {
      if (mc == null || mc.player == null) {
         return "0, 0, 0";
      }
      int x = (int)Math.floor(mc.player.getX());
      int y = (int)Math.floor(mc.player.getY());
      int z = (int)Math.floor(mc.player.getZ());
      return x + ", " + y + ", " + z;
   }

   public static long ping(MinecraftClient mc) {
      if (mc == null || mc.getNetworkHandler() == null || mc.player == null) {
         return 0L;
      }
      var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
      return entry != null ? entry.getLatency() : 0L;
   }
}
