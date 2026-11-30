package dev.valkyr.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * ALL version-sensitive rendering calls live here. If a Minecraft update renames
 * something (GuiGraphics, drawString, fill, renderItem...), this is the only file to fix.
 */
public class Draw {
    public final GuiGraphics g;
    public final Minecraft mc;

    public Draw(GuiGraphics g, Minecraft mc) { this.g = g; this.mc = mc; }

    public void text(String s, int x, int y, int color) { g.drawString(mc.font, s, x, y, color, true); }
    public int width(String s) { return mc.font.width(s); }
    public int lineHeight() { return mc.font.lineHeight; }
    public void rect(int x1, int y1, int x2, int y2, int argb) { g.fill(x1, y1, x2, y2, argb); }
    public void outline(int x1, int y1, int x2, int y2, int argb) {
        rect(x1, y1, x2, y1 + 1, argb); rect(x1, y2 - 1, x2, y2, argb);
        rect(x1, y1, x1 + 1, y2, argb); rect(x2 - 1, y1, x2, y2, argb);
    }
    public void item(ItemStack s, int x, int y) {
        g.renderItem(s, x, y);
        g.renderItemDecorations(mc.font, s, x, y);
    }

    /** Draws a whole texture (texW x texH) at the given size. */
    public void texture(Identifier tex, int x, int y, int w, int h, int texW, int texH) {
        g.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, 0f, 0f, w, h, texW, texH);
    }

    /** Rounded rectangle (stepped corners). */
    public void rrect(int x1, int y1, int x2, int y2, int r, int argb) {
        r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
        if (r == 0) { rect(x1, y1, x2, y2, argb); return; }
        rect(x1, y1 + r, x2, y2 - r, argb);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            rect(x1 + inset, y1 + i, x2 - inset, y1 + i + 1, argb);
            rect(x1 + inset, y2 - 1 - i, x2 - inset, y2 - i, argb);
        }
    }

    public void textScaled(String s, int x, int y, int color, float scale) {
        var pose = g.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);
        text(s, 0, 0, color);
        pose.popMatrix();
    }

    public void centerText(String s, int cx, int y, int color) { text(s, cx - width(s) / 2, y, color); }

    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return 0xFF000000 | ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    /** Smooth rainbow colour. offset shifts the hue (0..1) so neighbouring things can form a wave. */
    public static int rainbow(float offset) {
        float h = (float) (((System.currentTimeMillis() * 0.0003 * Theme.rgbSpeed) + offset) % 1.0);
        if (h < 0) h += 1f;
        float r = 0, g = 0, b = 0;
        float x = h * 6f; int i = (int) x; float f = x - i;
        float q = 1f - f;
        switch (i % 6) {
            case 0 -> { r = 1; g = f; }
            case 1 -> { r = q; g = 1; }
            case 2 -> { g = 1; b = f; }
            case 3 -> { g = q; b = 1; }
            case 4 -> { r = f; b = 1; }
            default -> { r = 1; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    /** Text with extra letter spacing (the wide, tracked-out look). */
    public void spaced(String s, int x, int y, int color, int spacing) {
        int cx = x;
        for (int i = 0; i < s.length(); i++) {
            String c = String.valueOf(s.charAt(i));
            text(c, cx, y, color);
            cx += width(c) + spacing;
        }
    }
    public int spacedWidth(String s, int spacing) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += width(String.valueOf(s.charAt(i))) + spacing;
        return Math.max(0, w - spacing);
    }
    public void spacedCenter(String s, int cx, int y, int color, int spacing) {
        spaced(s, cx - spacedWidth(s, spacing) / 2, y, color, spacing);
    }

    /** HUD panel: dark translucent body with cut corners and a thin accent edge. */
    public void glass(int x1, int y1, int x2, int y2, int r, int argb) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0) a = 0xFF;
        int cut = Math.max(2, r + 1);
        chamfer(x1, y1, x2, y2, cut, 0, cut, 0, argb, argb, withAlpha(Theme.accent(), Math.min(255, a / 2 + 0x50)));
    }

    private static int cornerInset(int i, int r) {
        double dy = r - i - 0.5;
        return r - (int) Math.round(Math.sqrt(Math.max(0, r * r - dy * dy)));
    }

    public static int withAlpha(int rgb, int alpha) { return ((alpha & 255) << 24) | (rgb & 0xFFFFFF); }

    public static int lerpArgb(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = a >>> 24 & 255, ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int ba = b >>> 24 & 255, br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    /** Rounded glass panel: vertical gradient body (top -> bottom) with a 1px bright outline. */
    public void panel(int x1, int y1, int x2, int y2, int r, int topArgb, int botArgb, int borderArgb) {
        int h = y2 - y1;
        if (h < 2 || x2 - x1 < 2) return;
        r = Math.max(0, Math.min(r, Math.min((x2 - x1) / 2, h / 2)));
        for (int row = 0; row < h; row++) {
            int idx = row < r ? row : (row >= h - r ? h - 1 - row : -1);
            int inset = idx >= 0 ? cornerInset(idx, r) : 0;
            int lx = x1 + inset, rx = x2 - inset, y = y1 + row;
            int body = lerpArgb(topArgb, botArgb, row / (float) (h - 1));
            if (row == 0 || row == h - 1) { rect(lx, y, rx, y + 1, borderArgb); continue; }
            int bw = 1;
            if (idx > 0) bw = Math.max(1, cornerInset(idx - 1, r) - inset);
            if (rx - lx <= 2 * bw) { rect(lx, y, rx, y + 1, borderArgb); continue; }
            rect(lx, y, lx + bw, y + 1, borderArgb);
            rect(rx - bw, y, rx, y + 1, borderArgb);
            rect(lx + bw, y, rx - bw, y + 1, body);
        }
    }

    /** Fully rounded (capsule) glass button. */
    public void pill(int x1, int y1, int x2, int y2, int topArgb, int botArgb, int borderArgb) {
        panel(x1, y1, x2, y2, (y2 - y1) / 2, topArgb, botArgb, borderArgb);
    }

    private static int chamferInset(int row, int h, int top, int bot) {
        return Math.max(0, Math.max(top - row, bot - (h - 1 - row)));
    }

    /** Cut-corner (sci-fi) panel. tl/tr/br/bl are the corner cut sizes in pixels. */
    public void chamfer(int x1, int y1, int x2, int y2, int tl, int tr, int br, int bl,
                        int topArgb, int botArgb, int borderArgb) {
        int h = y2 - y1;
        if (h < 2 || x2 - x1 < 2) return;
        for (int row = 0; row < h; row++) {
            int li = chamferInset(row, h, tl, bl), ri = chamferInset(row, h, tr, br);
            int lx = x1 + li, rx = x2 - ri, y = y1 + row;
            if (row == 0 || row == h - 1) { rect(lx, y, rx, y + 1, borderArgb); continue; }
            int pl = chamferInset(row - 1, h, tl, bl), pr = chamferInset(row - 1, h, tr, br);
            int lb = (li > 0 || pl > 0) ? 2 : 1, rb = (ri > 0 || pr > 0) ? 2 : 1;
            if (rx - lx <= lb + rb) { rect(lx, y, rx, y + 1, borderArgb); continue; }
            rect(lx, y, lx + lb, y + 1, borderArgb);
            rect(rx - rb, y, rx, y + 1, borderArgb);
            rect(lx + lb, y, rx - rb, y + 1, lerpArgb(topArgb, botArgb, row / (float) (h - 1)));
        }
    }

    /** L-shaped corner bracket. dx/dy (+1 or -1) say which way the arms point from (x, y). */
    public void bracket(int x, int y, int len, int th, int dx, int dy, int color) {
        rect(dx > 0 ? x : x - len, dy > 0 ? y : y - th, dx > 0 ? x + len : x, dy > 0 ? y + th : y, color);
        rect(dx > 0 ? x : x - th, dy > 0 ? y : y - len, dx > 0 ? x + th : x, dy > 0 ? y + len : y, color);
    }
}
