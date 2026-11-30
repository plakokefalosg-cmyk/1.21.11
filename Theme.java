package dev.valkyr.client.util;

public class Theme {
   public static float rgbSpeed = 1.0F;
   public static int accentColor = 0xFF38BDF8;
   public static int panelBg = 0xCC111318;
   public static int panelBorder = 0xFF2A2F3A;
   public static int textPrimary = 0xFFFFFFFF;
   public static int textMuted = 0xFF9CA3AF;

   public static int accent(float alpha) {
      int a = Math.max(0, Math.min(255, (int)(alpha * 255.0F)));
      return (a << 24) | (accentColor & 0x00FFFFFF);
   }
}
