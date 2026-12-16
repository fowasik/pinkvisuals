package com.pinkvisuals;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class TapeMouse {
    private static KeyMapping toggleKey, attackKey, useKey;
    private static boolean attack, use;
    private static int timer;

    static void init() {
        toggleKey = register("key.pinkvisuals.toggle", GLFW.GLFW_KEY_K);
        attackKey = register("key.pinkvisuals.attack", GLFW.GLFW_KEY_J);
        useKey = register("key.pinkvisuals.use", GLFW.GLFW_KEY_H);
        ClientTickEvents.END_CLIENT_TICK.register(TapeMouse::tick);
    }

    private static KeyMapping register(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, key, KeyMapping.Category.MISC));
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null) {
            attack = use = false;
            return;
        }
        while (toggleKey.consumeClick()) {
            PinkVisuals.enabled = !PinkVisuals.enabled;
            message(mc, "Визуалы", PinkVisuals.enabled);
        }
        while (attackKey.consumeClick()) {
            attack = !attack;
            message(mc, "Авто-удар", attack);
        }
        while (useKey.consumeClick()) {
            use = !use;
            message(mc, "Зажатый ПКМ", use);
            if (!use) mc.options.keyUse.setDown(false);
        }
        if (mc.screen != null) return;
        if (use) mc.options.keyUse.setDown(true);
        if (attack && ++timer >= PinkVisuals.ATTACK_DELAY) {
            timer = 0;
            KeyMapping.click(KeyBindingHelper.getBoundKeyOf(mc.options.keyAttack));
        }
    }

    private static void message(Minecraft mc, String name, boolean on) {
        mc.player.displayClientMessage(Component.literal(name + ": " + (on ? "вкл" : "выкл")), true);
    }
}
