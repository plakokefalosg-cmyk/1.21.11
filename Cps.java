package dev.valkyr.client.util;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

public class Cps {
   private static final Deque<Long> left = new ArrayDeque<>();
   private static final Deque<Long> right = new ArrayDeque<>();
   private static boolean lastL;
   private static boolean lastR;

   public static void poll(MinecraftClient mc) {
      if (mc == null || mc.getWindow() == null) {
         return;
      }
      long w = mc.getWindow().getHandle();
      boolean l = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
      boolean r = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
      long now = System.currentTimeMillis();
      if (l && !lastL) {
         left.add(now);
      }

      if (r && !lastR) {
         right.add(now);
      }

      lastL = l;
      lastR = r;
      prune(left, now);
      prune(right, now);
   }

   private static void prune(Deque<Long> q, long now) {
      while (!q.isEmpty() && now - q.peekFirst() > 1000L) {
         q.pollFirst();
      }
   }

   public static int left() {
      return left.size();
   }

   public static int right() {
      return right.size();
   }
}
