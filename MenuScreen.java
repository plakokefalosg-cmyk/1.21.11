package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Theme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Futuristic HUD-style menu: cut-corner panels, neon edges, grid + scanlines, corner brackets, animated sweep. */
public class MenuScreen extends Screen {
    private static final Identifier LOGO = Identifier.fromNamespaceAndPath("valkyr", "textures/gui/logo.png");

    private static final int BG_TOP = 0xF0070C18, BG_BOT = 0xF00B1426;
    private static final int CARD_TOP = 0xD00F1B30, CARD_BOT = 0xD00A1424, CARD_HOT = 0xE0162A48;
    private static final int BTN_TOP = 0xC0122238, BTN_BOT = 0xC00B1626, BTN_HOT = 0xE0183050;
    private static final int TEXT = 0xFFE8F6FF, MUTED = 0xFF7FA3BF, SOFT = 0xFFCFE6F5;
    private static final int MAGENTA = 0xFFFF2BD6, GREEN = 0xFF37FFA0;
    private static final int NORMAL = 0, SELECTED = 1, DANGER = 2;

    private static final String[] TABS = {"MODS", "SETTINGS"};
    private static final String[] CHIPS = {"All", "HUD", "PvP", "Utility", "Performance", "Streamer"};
    private static final int[] PALETTE = {0xFFE8F6FF, 0xFF19E6FF, 0xFF37FFA0, 0xFFFFE066,
            0xFFFF9A1F, 0xFFFF3B5C, 0xFFFF2BD6, 0xFF3B82FF};
    private static final int[] ACCENTS = {0xFF19E6FF, 0xFFFF2BD6, 0xFF9DFF2B, 0xFFFF9A1F,
            0xFFA06BFF, 0xFF3B82FF, 0xFFFF3B5C, 0xFFE8F6FF};

    private record Hit(int x1, int y1, int x2, int y2, Runnable run) {}
    private record Sw(String label, boolean value, Runnable flip) {}

    private final List<Hit> hits = new ArrayList<>();
    private String tab = "MODS";
    private String cat = "All";
    private String search = "";
    private boolean searchFocused;
    private Module open;
    private int scrollRow;
    private int px, py, pw, ph, basePy;
    private int accent;
    private long openedAt;

    public MenuScreen() { super(Component.literal("Valkyr Client")); }

    @Override protected void init() {
        pw = Math.min(width - 16, 470);
        ph = Math.min(height - 16, 256);
        px = (width - pw) / 2;
        basePy = (height - ph) / 2;
        py = basePy;
        openedAt = System.currentTimeMillis();
    }

    // ================= widgets =================
    private boolean over(int mx, int my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private void btn(Draw d, int x, int y, int w, int h, String label, int style, int spacing, int mx, int my, Runnable r) {
        boolean hov = over(mx, my, x, y, w, h);
        int cut = Math.min(4, h / 3), top, bot, edge, txt;
        if (style == SELECTED) {
            top = Draw.withAlpha(accent, hov ? 0x70 : 0x4C); bot = Draw.withAlpha(accent, 0x1E);
            edge = accent; txt = Draw.lerpColor(accent, 0xFFFFFFFF, 0.4f);
        } else if (style == DANGER) {
            top = Draw.withAlpha(MAGENTA, hov ? 0x70 : 0x46); bot = Draw.withAlpha(MAGENTA, 0x1A);
            edge = Draw.withAlpha(MAGENTA, hov ? 0xFF : 0xC8); txt = 0xFFFFB8F0;
        } else {
            top = hov ? BTN_HOT : BTN_TOP; bot = hov ? BTN_HOT : BTN_BOT;
            edge = Draw.withAlpha(accent, hov ? 0xFF : 0x78); txt = hov ? TEXT : SOFT;
        }
        d.chamfer(x, y, x + w, y + h, cut, 0, cut, 0, top, bot, edge);
        if (!label.isEmpty()) d.spacedCenter(label, x + w / 2, y + (h - d.lineHeight()) / 2 + 1, txt, spacing);
        if (r != null) hits.add(new Hit(x, y, x + w, y + h, r));
    }

    private void gear(Draw d, int cx, int cy) {
        int c = accent;
        d.rect(cx - 1, cy - 4, cx + 2, cy + 5, c);
        d.rect(cx - 4, cy - 1, cx + 5, cy + 2, c);
        d.rect(cx - 3, cy - 3, cx + 4, cy + 4, c);
        d.rect(cx - 1, cy - 1, cx + 2, cy + 2, 0xFF0A1424);
    }

    private void toggle(Draw d, int x, int y, float t, Runnable r) {
        int edge = Draw.lerpArgb(Draw.withAlpha(accent, 0x70), accent, t);
        d.chamfer(x, y, x + 26, y + 12, 3, 0, 3, 0,
                Draw.lerpArgb(0xC0101C2E, Draw.withAlpha(accent, 0x60), t),
                Draw.lerpArgb(0xC00A1220, Draw.withAlpha(accent, 0x28), t), edge);
        int kx = x + 3 + Math.round(t * 13);
        d.rect(kx, y + 3, kx + 7, y + 9, Draw.lerpColor(0xFF5F7C94, 0xFFFFFFFF, t));
        hits.add(new Hit(x - 2, y - 2, x + 28, y + 14, r));
    }

    private float animate(Module m) {
        float target = m.enabled ? 1f : 0f;
        if (!Theme.animations) { m.anim = target; return target; }
        m.anim += (target - m.anim) * 0.35f;
        if (Math.abs(target - m.anim) < 0.02f) m.anim = target;
        return m.anim;
    }

    // ================= main render =================
    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        hits.clear();
        Draw d = new Draw(g, minecraft);
        accent = Theme.accent();
        long now = System.currentTimeMillis();

        float t = 1f;
        if (Theme.animations) {
            t = Math.min(1f, (now - openedAt) / 260f);
            t = 1f - (1f - t) * (1f - t) * (1f - t);
        }
        py = basePy + Math.round((1f - t) * 20f);
        d.rect(0, 0, width, height, ((int) (0x80 * t) << 24));

        // glow, body, edge
        d.chamfer(px - 2, py - 2, px + pw + 2, py + ph + 2, 16, 0, 16, 0, 0, 0, Draw.withAlpha(accent, 0x22));
        d.chamfer(px - 1, py - 1, px + pw + 1, py + ph + 1, 15, 0, 15, 0, 0, 0, Draw.withAlpha(accent, 0x44));
        d.chamfer(px, py, px + pw, py + ph, 14, 0, 14, 0, BG_TOP, BG_BOT, Draw.withAlpha(accent, 0xE0));

        // faint grid + scanlines
        for (int x = px + 22; x < px + pw - 14; x += 18) d.rect(x, py + 36, x + 1, py + ph - 8, Draw.withAlpha(accent, 0x0C));
        for (int y = py + 40; y < py + ph - 8; y += 18) d.rect(px + 12, y, px + pw - 12, y + 1, Draw.withAlpha(accent, 0x0C));
        for (int y = py + 36; y < py + ph - 12; y += 3) d.rect(px + 14, y, px + pw - 14, y + 1, 0x14000000);

        // HUD corner brackets
        int bc = Draw.withAlpha(accent, 0xFF);
        d.bracket(px - 4, py - 4, 16, 2, 1, 1, bc);
        d.bracket(px + pw + 4, py - 4, 16, 2, -1, 1, bc);
        d.bracket(px - 4, py + ph + 4, 16, 2, 1, -1, bc);
        d.bracket(px + pw + 4, py + ph + 4, 16, 2, -1, -1, bc);

        drawHeader(d, mx, my, now);
        drawProfiles(d, mx, my);

        int cx = px + 90, cw = pw - 98;
        if (tab.equals("SETTINGS")) drawTheme(d, cx, py + 46, cw, mx, my);
        else if (open != null) drawSettings(d, cx, py + 46, cw, mx, my);
        else drawMods(d, cx, py + 42, cw, mx, my);

        // sweeping scan line
        if (Theme.animations) {
            int sy = py + 36 + (int) ((now % 3600) / 3600f * (ph - 44));
            for (int k = 0; k < 12; k++) {
                int yy = sy - k;
                if (yy > py + 36 && yy < py + ph - 8)
                    d.rect(px + 15, yy, px + pw - 15, yy + 1, Draw.withAlpha(accent, (int) (0x34 * (1f - k / 12f))));
            }
        }
    }

    // ================= header =================
    private void drawHeader(Draw d, int mx, int my, long now) {
        d.texture(LOGO, px + 16, py + 6, 30, 24, 372, 300);
        d.textScaled("VALKYR", px + 50, py + 6, accent, 1.3f);
        d.spaced("CLIENT // CORE", px + 50, py + 20, MUTED, 1);

        int total = 0;
        for (String t : TABS) total += d.spacedWidth(t, 2) + 20;
        total += 4 * (TABS.length - 1);
        int tx = px + pw / 2 - total / 2;
        for (String t : TABS) {
            int w = d.spacedWidth(t, 2) + 20;
            final String tt = t;
            btn(d, tx, py + 9, w, 16, t, t.equals(tab) ? SELECTED : NORMAL, 2, mx, my,
                    () -> { tab = tt; open = null; scrollRow = 0; searchFocused = false; });
            tx += w + 4;
        }
        btn(d, px + pw - 34, py + 9, 18, 16, "X", DANGER, 0, mx, my, this::onClose);

        // status readout with a pulsing LED
        String status = "SYS ONLINE";
        int sx = px + pw - 42 - d.spacedWidth(status, 1);
        if (sx > tx + 8) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(now / 260.0);
            d.rect(sx - 8, py + 15, sx - 4, py + 19, Draw.withAlpha(GREEN, 0x70 + (int) (0x8F * pulse)));
            d.spaced(status, sx, py + 14, GREEN, 1);
        }

        // header rule with a bright lead-in segment
        for (int x = px + 14; x < px + pw - 14; x += 3) {
            float u = (x - px) / (float) pw;
            int a = 0x50 + (int) (0x40 * Math.sin(Math.PI * u));
            int c = Theme.rgb ? Draw.rainbow(u) : accent;
            d.rect(x, py + 33, Math.min(x + 3, px + pw - 14), py + 34, Draw.withAlpha(c, a));
        }
        d.rect(px + 14, py + 33, px + 64, py + 35, accent);
    }

    // ================= profiles =================
    private void drawProfiles(Draw d, int mx, int my) {
        d.chamfer(px + 8, py + 40, px + 82, py + ph - 8, 8, 0, 8, 0, 0xB0091426, 0xB0070E1C, Draw.withAlpha(accent, 0x70));
        d.text("PROFILES", px + 12, py + 44, MUTED);
        int y = py + 56;
        var mgr = ValkyrClient.modules;
        for (String name : new ArrayList<>(mgr.profiles.keySet())) {
            if (y > py + ph - 62) break;
            boolean sel = name.equals(mgr.profile);
            boolean canDelete = !name.equals("Default");
            int w = canDelete ? 48 : 66;
            final String n = name;
            btn(d, px + 12, y, w, 14, trim(d, (sel ? "> " : "") + name, w - 6), sel ? SELECTED : NORMAL, 0, mx, my,
                    () -> mgr.switchProfile(n, minecraft));
            if (canDelete) btn(d, px + 62, y, 14, 14, "x", DANGER, 0, mx, my, () -> mgr.deleteProfile(n, minecraft));
            y += 17;
        }
        btn(d, px + 12, py + ph - 46, 66, 15, "NEW PROFILE", NORMAL, 0, mx, my, () -> ValkyrClient.modules.saveAsNewProfile());
        btn(d, px + 12, py + ph - 27, 66, 16, "EDIT HUD", SELECTED, 1, mx, my,
                () -> minecraft.setScreen(new HudEditorScreen(this)));
    }

    private String trim(Draw d, String s, int maxW) {
        if (d.width(s) <= maxW) return s;
        while (s.length() > 1 && d.width(s + "..") > maxW) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    // ================= MODS tab =================
    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT);
        for (Module m : ValkyrClient.modules.all) {
            if (!cat.equals("All") && !m.category.equals(cat)) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    private void drawMods(Draw d, int cx, int top, int cw, int mx, int my) {
        int spacing = 1, total = 0;
        for (String c : CHIPS) total += d.spacedWidth(c.toUpperCase(Locale.ROOT), spacing) + 12 + 3;
        if (total > cw - 60) spacing = 0;
        int x = cx;
        for (String c : CHIPS) {
            String label = c.toUpperCase(Locale.ROOT);
            int w = d.spacedWidth(label, spacing) + 12;
            final String cc = c;
            btn(d, x, top, w, 14, label, c.equals(cat) ? SELECTED : NORMAL, spacing, mx, my, () -> { cat = cc; scrollRow = 0; });
            x += w + 3;
        }
        int sx = x + 2, sw = cx + cw - sx;
        if (sw >= 36) {
            d.chamfer(sx, top, sx + sw, top + 14, 4, 0, 4, 0, 0xC0081020, 0xC0060C18,
                    searchFocused ? accent : Draw.withAlpha(accent, 0x70));
            boolean caret = searchFocused && (System.currentTimeMillis() / 500) % 2 == 0;
            boolean empty = search.isEmpty() && !searchFocused;
            String shown = empty ? "SEARCH" : search + (caret ? "_" : "");
            d.text(trim(d, shown, sw - 12), sx + 6, top + 3, empty ? MUTED : TEXT);
            hits.add(new Hit(sx, top, sx + sw, top + 14, () -> searchFocused = true));
        }

        List<Module> mods = visible();
        int gridTop = top + 20, gridBottom = py + ph - 10;
        int cols = 3, gap = 4, barW = 9, cardH = 76;
        int cardW = (cw - barW - gap * (cols - 1)) / cols;
        int rowsVisible = Math.max(1, (gridBottom - gridTop + gap) / (cardH + gap));
        int totalRows = (mods.size() + cols - 1) / cols;
        scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, totalRows - rowsVisible)));

        if (mods.isEmpty()) d.text("NO MODULES FOUND", cx + 6, gridTop + 6, MUTED);

        for (int i = 0; i < mods.size(); i++) {
            int row = i / cols - scrollRow;
            if (row < 0 || row >= rowsVisible) continue;
            drawCard(d, mods.get(i), cx + (i % cols) * (cardW + gap), gridTop + row * (cardH + gap), cardW, cardH, mx, my);
        }

        // scrollbar: hairline track + block thumb
        int trackX = cx + cw - 4, trackH = gridBottom - gridTop;
        d.rect(trackX + 1, gridTop, trackX + 2, gridBottom, Draw.withAlpha(accent, 0x40));
        if (totalRows > rowsVisible) {
            int thumbH = Math.max(16, trackH * rowsVisible / totalRows);
            int thumbY = gridTop + (trackH - thumbH) * scrollRow / (totalRows - rowsVisible);
            d.chamfer(trackX, thumbY, trackX + 4, thumbY + thumbH, 2, 0, 2, 0, accent, accent, accent);
        }
    }

    private void drawCard(Draw d, Module m, int x, int y, int w, int h, int mx, int my) {
        boolean hov = over(mx, my, x, y, w, h);
        float ht = hov ? 1f : 0f;
        if (Theme.animations) { m.hover += (ht - m.hover) * 0.3f; ht = m.hover; } else m.hover = ht;

        int edgeA = Math.min(255, 0x55 + (int) (ht * 0x90) + (m.enabled ? 0x40 : 0));
        if (m.enabled) d.chamfer(x - 1, y - 1, x + w + 1, y + h + 1, 9, 0, 9, 0, 0, 0, Draw.withAlpha(accent, 0x30));
        d.chamfer(x, y, x + w, y + h, 8, 0, 8, 0, Draw.lerpArgb(CARD_TOP, CARD_HOT, ht), Draw.lerpArgb(CARD_BOT, CARD_HOT, ht),
                Draw.withAlpha(accent, edgeA));

        // status LED + index tag
        d.rect(x + 8, y + 6, x + 12, y + 10, m.enabled ? GREEN : Draw.withAlpha(MAGENTA, 0xC0));
        String idx = String.format("%02d", ValkyrClient.modules.all.indexOf(m) + 1);
        d.text(idx, x + w - d.width(idx) - 7, y + 5, Draw.withAlpha(accent, 0xB0));

        d.textScaled(m.name.substring(0, 1), x + w / 2 - 6, y + 10, m.enabled ? accent : MUTED, 2.4f);
        String name = trim(d, m.name.toUpperCase(Locale.ROOT), w - 10);
        d.text(name, x + (w - d.width(name)) / 2, y + 33, m.enabled ? TEXT : MUTED);

        Runnable openIt = () -> open = m;
        btn(d, x + 5, y + 45, w - 25, 12, "OPTIONS", NORMAL, 2, mx, my, openIt);
        btn(d, x + w - 18, y + 45, 13, 12, "", NORMAL, 0, mx, my, openIt);
        gear(d, x + w - 12, y + 51);

        animate(m);
        btn(d, x + 5, y + 60, w - 10, 12, m.enabled ? "ENABLED" : "DISABLED", m.enabled ? SELECTED : DANGER, 2, mx, my,
                () -> m.toggle(minecraft));
    }

    // ================= shared settings widgets =================
    private int switchGrid(Draw d, int cx, int cw, int y, List<Sw> list) {
        int colW = cw / 2;
        for (int i = 0; i < list.size(); i++) {
            Sw s = list.get(i);
            int x0 = cx + (i % 2) * colW, yy = y + (i / 2) * 20;
            d.text(s.label(), x0, yy + 2, TEXT);
            toggle(d, x0 + colW - 34, yy, s.value() ? 1f : 0f, s.flip());
        }
        return y + ((list.size() + 1) / 2) * 20;
    }

    private void stepper(Draw d, int x0, int colW, int y, String label, Runnable minus, Runnable plus, int mx, int my) {
        d.text(label, x0, y + 3, TEXT);
        btn(d, x0 + colW - 40, y, 16, 15, "-", NORMAL, 0, mx, my, minus);
        btn(d, x0 + colW - 22, y, 16, 15, "+", NORMAL, 0, mx, my, plus);
    }

    private void swatch(Draw d, int sx, int y, int c, boolean selected, Runnable onPick) {
        d.chamfer(sx, y, sx + 14, y + 14, 3, 0, 3, 0, Draw.withAlpha(c, 0xE0), Draw.withAlpha(c, 0xA0), Draw.withAlpha(c, 0xFF));
        if (selected) {
            d.bracket(sx - 3, y - 3, 5, 1, 1, 1, 0xFFFFFFFF);
            d.bracket(sx + 17, y - 3, 5, 1, -1, 1, 0xFFFFFFFF);
            d.bracket(sx - 3, y + 17, 5, 1, 1, -1, 0xFFFFFFFF);
            d.bracket(sx + 17, y + 17, 5, 1, -1, -1, 0xFFFFFFFF);
        }
        hits.add(new Hit(sx, y, sx + 14, y + 14, onPick));
    }

    // ================= per-mod OPTIONS page =================
    private void drawSettings(Draw d, int cx, int top, int cw, int mx, int my) {
        Module m = open;
        btn(d, cx, top - 2, 46, 15, "< BACK", NORMAL, 1, mx, my, () -> open = null);
        d.textScaled(m.name.toUpperCase(Locale.ROOT), cx + 54, top, accent, 1.4f);
        d.text(m.description, cx, top + 18, MUTED);

        List<Sw> sw = new ArrayList<>();
        sw.add(new Sw("ENABLED", m.enabled, () -> m.toggle(minecraft)));
        if (m.isHud()) {
            sw.add(new Sw("RAINBOW (RGB)", m.rgb, () -> m.rgb = !m.rgb));
            sw.add(new Sw("BACKGROUND", m.background, () -> m.background = !m.background));
        }
        for (Module.Opt o : m.opts) sw.add(new Sw(o.label.toUpperCase(Locale.ROOT), o.value, () -> o.value = !o.value));

        int y = switchGrid(d, cx, cw, top + 34, sw) + 4;
        animate(m);

        if (m.isHud()) {
            d.text("COLOR", cx, y + 3, TEXT);
            for (int i = 0; i < PALETTE.length; i++) {
                int c = PALETTE[i];
                swatch(d, cx + 50 + i * 18, y, c, m.color == c && !m.rgb, () -> { m.color = c; m.rgb = false; });
            }
            y += 22;
            int colW = cw / 2;
            stepper(d, cx, colW, y, String.format("SCALE  %.1fx", m.scale),
                    () -> m.scale = Math.max(0.5f, Math.round((m.scale - 0.1f) * 10f) / 10f),
                    () -> m.scale = Math.min(3.0f, Math.round((m.scale + 0.1f) * 10f) / 10f), mx, my);
            stepper(d, cx + colW, colW, y, String.format("OPACITY  %d%%", Math.round(m.opacity * 100)),
                    () -> m.opacity = Math.max(0.1f, Math.round((m.opacity - 0.1f) * 10f) / 10f),
                    () -> m.opacity = Math.min(1.0f, Math.round((m.opacity + 0.1f) * 10f) / 10f), mx, my);
            y += 22;
            btn(d, cx, y, 104, 15, "RESET POSITION", NORMAL, 1, mx, my, () -> { m.x = m.defX; m.y = m.defY; m.scale = 1f; });
        }
    }

    // ================= SETTINGS tab =================
    private void drawTheme(Draw d, int cx, int top, int cw, int mx, int my) {
        d.textScaled("SETTINGS", cx, top - 2, accent, 1.4f);
        d.text("Customize how Valkyr Client looks.", cx, top + 14, MUTED);

        int y = top + 32;
        d.text("ACCENT COLOR", cx, y + 3, TEXT);
        for (int i = 0; i < ACCENTS.length; i++) {
            int c = ACCENTS[i];
            swatch(d, cx + 76 + i * 18, y, c, Theme.accent == c && !Theme.rgb, () -> { Theme.accent = c; Theme.rgb = false; });
        }
        y += 24;
        List<Sw> sw = new ArrayList<>();
        sw.add(new Sw("RGB ACCENT", Theme.rgb, () -> Theme.rgb = !Theme.rgb));
        sw.add(new Sw("MENU ANIMATIONS", Theme.animations, () -> Theme.animations = !Theme.animations));
        y = switchGrid(d, cx, cw, y, sw) + 4;

        stepper(d, cx, cw / 2, y, String.format("RGB SPEED  %.1fx", Theme.rgbSpeed),
                () -> Theme.rgbSpeed = Math.max(0.5f, Math.round((Theme.rgbSpeed - 0.5f) * 10f) / 10f),
                () -> Theme.rgbSpeed = Math.min(4.0f, Math.round((Theme.rgbSpeed + 0.5f) * 10f) / 10f), mx, my);
        y += 28;
        d.text("Per-mod colors, RGB, opacity and scale: open a mod's OPTIONS.", cx, y, MUTED);
        d.text("Profiles (left) save your whole setup. Settings save automatically.", cx, y + 12, MUTED);
    }

    // ================= input =================
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        searchFocused = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (e.x() >= h.x1() && e.x() < h.x2() && e.y() >= h.y1() && e.y() < h.y2()) {
                h.run().run();
                return true;
            }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override public boolean charTyped(CharacterEvent e) {
        if (searchFocused && tab.equals("MODS") && open == null && e.codepoint() >= 32 && search.length() < 24) {
            search += new String(Character.toChars(e.codepoint()));
            scrollRow = 0;
            return true;
        }
        return super.charTyped(e);
    }

    @Override public boolean keyPressed(KeyEvent e) {
        if (searchFocused) {
            if (e.key() == 259) {
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                scrollRow = 0;
                return true;
            }
            if (e.key() == 256 || e.key() == 257) { searchFocused = false; return true; }
        }
        return super.keyPressed(e);
    }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (tab.equals("MODS") && open == null) { scrollRow -= (int) Math.signum(sy); return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override public void onClose() {
        ValkyrClient.modules.save();
        minecraft.setScreen(null);
    }
}
