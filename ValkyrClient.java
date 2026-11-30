package dev.valkyr.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.valkyr.client.gui.MenuScreen;
import dev.valkyr.client.module.ModuleManager;
import dev.valkyr.client.util.Draw;
import dev.valkyr.client.util.Stats;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;
import net.fabricmc.api.ClientModInitializer;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class ValkyrClient implements ClientModInitializer {
    public static final String ID = "valkyr";
    public static ModuleManager modules;
    public static KeyMapping menuKey, zoomKey, sneakKey, waypointKey;
    private static boolean lastRightShift;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        modules.load();
        System.out.println("[Valkyr] Client loaded with " + modules.all.size() + " modules");

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, cat));

        sneakKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.sneak", InputConstants.Type.KEYSYM, InputConstants.KEY_G, cat));

        waypointKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.valkyr.waypoint", InputConstants.Type.KEYSYM, InputConstants.KEY_N, cat));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            Minecraft mc = Minecraft.getInstance();
            if (player == mc.player) {
                Stats.lastReach = Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
                Stats.combo++;
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) openMenu(mc, "keybind");
            // Backup trigger: read Right Shift straight from the keyboard, in case the keybind misbehaves.
            long win = mc.getWindow().handle();
            boolean rs = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (rs && !lastRightShift && mc.player != null && mc.screen == null) openMenu(mc, "Right Shift");
            lastRightShift = rs;
            if (mc.player != null) modules.tick(mc);
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, tickCounter) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.options.hideGui) return;
                    modules.renderHud(new Draw(graphics, mc));
                });

        ClientLifecycleEvents.CLIENT_STOPPING.register(modules::shutdown);
    }

    private static void openMenu(Minecraft mc, String how) {
        try {
            System.out.println("[Valkyr] opening menu (" + how + ")");
            mc.setScreen(new MenuScreen());
        } catch (Throwable t) {
            System.out.println("[Valkyr] could not open the menu:");
            t.printStackTrace();
        }
    }
}
