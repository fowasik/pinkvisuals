package com.pinkvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;

public class PinkVisuals implements ClientModInitializer {
    /** Главный выключатель визуалов. */
    public static boolean enabled = true;

    // Настройки: цвета в формате 0xRRGGBB
    public static final int SKY_COLOR = 0xE8AFC6;      // мягкое розовое небо
    public static final int FOG_COLOR = 0xEFC6D6;      // горизонт
    public static final int PINK = 0xFFC1DA;           // нежно-розовые частицы
    public static final float WING_SIZE = 1.5f;        // размер крыльев
    public static final int PARTICLE_LIFE = 40;        // 40 тиков = 2 секунды
    public static final int ATTACK_DELAY = 12;         // пауза авто-удара в тиках

    @Override
    public void onInitializeClient() {
        TapeMouse.init();
        ItemScroller.init();
        ClientTickEvents.END_CLIENT_TICK.register(Particles::tick);
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(Cosmetics::render);
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && enabled) Particles.burst(entity);
            return InteractionResult.PASS;
        });
    }
}
