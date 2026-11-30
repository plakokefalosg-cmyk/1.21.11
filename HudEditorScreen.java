package dev.valkyr.client.gui;

import dev.valkyr.client.ValkyrClient;
import dev.valkyr.client.module.Module;
import dev.valkyr.client.util.Draw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Drag HUD elements around. Scroll wheel over an element resizes it. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private Module dragging;
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Edit HUD"));
        this.parent = parent;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        Draw d = new Draw(g, minecraft);
        d.text("Drag elements to move them. Scroll to resize. ESC to finish.", 6, height - 14, 0xFFAAAAAA);
        for (Module m : ValkyrClient.modules.all) {
            if (!m.enabled || !m.isHud()) continue;
            var pose = g.pose();
            pose.pushPose();
            pose.translate(m.x, m.y, 0);
            pose.scale(m.scale, m.scale, 1);
            m.render(d);
            pose.popPose();
            int w = (int) (m.width(d) * m.scale), h = (int) (m.height(d) * m.scale);
            d.outline(m.x - 2, m.y - 2, m.x + w + 2, m.y + h + 2, m == dragging ? dev.valkyr.client.util.Theme.accent() : 0xFF888888);
        }
    }

    private Module hit(double mx, double my) {
        Draw d = new Draw(null, minecraft);
        var list = ValkyrClient.modules.all;
        for (int i = list.size() - 1; i >= 0; i--) {
            Module m = list.get(i);
            if (!m.enabled || !m.isHud()) continue;
            int w = (int) (m.width(d) * m.scale), h = (int) (m.height(d) * m.scale);
            if (mx >= m.x - 2 && mx <= m.x + w + 2 && my >= m.y - 2 && my <= m.y + h + 2) return m;
        }
        return null;
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Module m = hit(mouseX, mouseY);
        if (m != null) { dragging = m; offX = (int) mouseX - m.x; offY = (int) mouseY - m.y; return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging != null) {
            dragging.x = Math.max(0, Math.min(width - 10, (int) mouseX - offX));
            dragging.y = Math.max(0, Math.min(height - 10, (int) mouseY - offY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override public boolean mouseReleased(double mouseX, double mouseY, int button) { dragging = null; return super.mouseReleased(mouseX, mouseY, button); }

    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        Module m = hit(mx, my);
        if (m != null) { m.scale = (float) Math.max(0.5, Math.min(3.0, m.scale + sy * 0.1)); return true; }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override public void onClose() {
        ValkyrClient.modules.save();
        minecraft.setScreen(parent);
    }
}
