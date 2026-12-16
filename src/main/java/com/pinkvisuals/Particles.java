package com.pinkvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public final class Particles {
    private static final RandomSource RANDOM = RandomSource.create();
    private static double lastX, lastY, lastZ;
    private static int ticks;

    static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.isPaused() || !PinkVisuals.enabled) return;
        ticks++;

        // Трейл: розовая дорожка, пока игрок движется
        double dx = p.getX() - lastX, dy = p.getY() - lastY, dz = p.getZ() - lastZ;
        double moved = dx * dx + dy * dy + dz * dz;
        if (moved > 0.002 && moved < 16) {
            for (int i = 0; i < 3; i++) {
                double t = i / 3.0;
                spawn(new DustParticleOptions(PinkVisuals.PINK, 0.9f),
                        p.getX() - dx * t, p.getY() - dy * t + 0.1, p.getZ() - dz * t, 0, 0, 0);
            }
        }
        lastX = p.getX();
        lastY = p.getY();
        lastZ = p.getZ();

        // Падающие лепестки вокруг игрока
        if (ticks % 3 == 0) {
            spawn(ParticleTypes.CHERRY_LEAVES,
                    p.getX() + (RANDOM.nextDouble() - 0.5) * 14,
                    p.getY() + 2 + RANDOM.nextDouble() * 4,
                    p.getZ() + (RANDOM.nextDouble() - 0.5) * 14, 0, 0, 0);
        }
    }

    /** Нежно-розовые частицы при ударе. */
    static void burst(Entity target) {
        for (int i = 0; i < 20; i++) {
            spawn(new DustParticleOptions(PinkVisuals.PINK, 1.0f),
                    target.getX() + (RANDOM.nextDouble() - 0.5) * 1.2,
                    target.getY() + RANDOM.nextDouble() * target.getBbHeight(),
                    target.getZ() + (RANDOM.nextDouble() - 0.5) * 1.2, 0, 0, 0);
        }
    }

    private static void spawn(ParticleOptions type, double x, double y, double z,
                              double vx, double vy, double vz) {
        Particle particle = Minecraft.getInstance().particleEngine.createParticle(type, x, y, z, vx, vy, vz);
        if (particle != null) particle.setLifetime(PinkVisuals.PARTICLE_LIFE);
    }
}
