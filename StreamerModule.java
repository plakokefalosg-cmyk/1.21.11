package dev.valkyr.client.modules;

import dev.valkyr.client.module.Module;

public class StreamerModule extends Module {
   public final Module.Opt hide = this.opt("hide", "Hide coordinates, server IP & waypoints", true);

   public StreamerModule() {
      super("streamer", "Streamer Mode", false, 0, 0);
   }

   @Override
   public boolean isHud() {
      return false;
   }
}
