package com.pinkvisuals;

import com.pinkvisuals.mixin.ContainerScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

/** Shift + колесо по слоту или Shift + зажатая ЛКМ быстро переносят предметы. */
public final class ItemScroller {
    static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?>) || screen instanceof CreativeModeInventoryScreen) return;
            ScreenMouseEvents.allowMouseScroll(screen).register((s, x, y, h, v) -> !move(s));
            ScreenMouseEvents.allowMouseDrag(screen).register((s, event, h, v) -> {
                if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) move(s);
                return true;
            });
        });
    }

    private static boolean move(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        boolean shift = GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(mc.getWindow().handle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (!shift) return false;
        ContainerScreenAccessor accessor = (ContainerScreenAccessor) screen;
        Slot slot = accessor.pinkvisuals$getHoveredSlot();
        if (slot == null || !slot.hasItem()) return false;
        accessor.pinkvisuals$slotClicked(slot, slot.index, 0, ClickType.QUICK_MOVE);
        return true;
    }
}
