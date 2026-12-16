package com.pinkvisuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Крылья и нимб. Видны от третьего лица (F5). */
public final class Cosmetics {
    // Контур правого крыла: {вбок, вверх}. Первая точка крепится к спине.
    private static final float[][] WING = {
            {0.00f, 0.00f}, {0.30f, 0.42f}, {0.75f, 0.68f}, {1.20f, 0.72f}, {1.05f, 0.42f},
            {1.15f, 0.12f}, {0.85f, 0.08f}, {0.90f, -0.28f}, {0.58f, -0.18f}, {0.52f, -0.58f},
            {0.28f, -0.32f}, {0.08f, -0.42f}
    };

    static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || !PinkVisuals.enabled || p.isInvisible() || mc.options.getCameraType().isFirstPerson()
                || p.isFallFlying() || p.isVisuallySwimming() || p.isSleeping()) return;

        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 pos = p.getPosition(pt);
        Vec3 camera = context.worldState().cameraRenderState.pos;
        float yaw = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
        float sneak = p.isCrouching() ? 0.25f : 0f;
        float time = p.tickCount + pt;

        PoseStack matrices = context.matrices();
        matrices.pushPose();
        matrices.translate(pos.x - camera.x, pos.y - camera.y, pos.z - camera.z);
        VertexConsumer buffer = context.consumers().getBuffer(RenderTypes.debugQuads());
        PoseStack.Pose pose = matrices.last();

        // Направления относительно тела
        float rad = yaw * Mth.DEG_TO_RAD;
        float fx = -Mth.sin(rad), fz = Mth.cos(rad);   // вперёд
        float rx = -fz, rz = fx;                       // вправо

        float flap = 0.45f + Mth.sin(time * 0.12f) * 0.25f;
        float baseY = 1.25f - sneak;
        float back = 0.22f + sneak * 0.8f;

        for (int side = -1; side <= 1; side += 2) {
            float ox = rx * 0.08f * side - fx * back;
            float oz = rz * 0.08f * side - fz * back;
            float dirX = rx * side * Mth.cos(flap) - fx * Mth.sin(flap);
            float dirZ = rz * side * Mth.cos(flap) - fz * Mth.sin(flap);
            for (int i = 1; i < WING.length - 1; i++) {
                int color = i % 2 == 0 ? 0xF00B0B0F : 0xF018161C;
                wingQuad(buffer, pose, color, ox, baseY, oz, dirX, dirZ, WING[0], WING[i], WING[i + 1]);
            }
        }

        // Нимб
        float haloY = 2.15f - sneak + Mth.sin(time * 0.08f) * 0.03f;
        float cx = fx * sneak, cz = fz * sneak;
        int parts = 40;
        for (int i = 0; i < parts; i++) {
            float a = Mth.TWO_PI * i / parts, b = Mth.TWO_PI * (i + 1) / parts;
            quad(buffer, pose, 0xFFFFF0B0,
                    cx + Mth.cos(a) * 0.24f, haloY, cz + Mth.sin(a) * 0.24f,
                    cx + Mth.cos(a) * 0.34f, haloY, cz + Mth.sin(a) * 0.34f,
                    cx + Mth.cos(b) * 0.34f, haloY, cz + Mth.sin(b) * 0.34f,
                    cx + Mth.cos(b) * 0.24f, haloY, cz + Mth.sin(b) * 0.24f);
        }
        matrices.popPose();
    }

    private static void wingQuad(VertexConsumer buffer, PoseStack.Pose pose, int color,
                                 float ox, float oy, float oz, float dx, float dz,
                                 float[] a, float[] b, float[] c) {
        float s = PinkVisuals.WING_SIZE;
        quad(buffer, pose, color,
                ox + dx * a[0] * s, oy + a[1] * s, oz + dz * a[0] * s,
                ox + dx * b[0] * s, oy + b[1] * s, oz + dz * b[0] * s,
                ox + dx * c[0] * s, oy + c[1] * s, oz + dz * c[0] * s,
                ox + dx * c[0] * s, oy + c[1] * s, oz + dz * c[0] * s);
    }

    /** Рисует четырёхугольник с обеих сторон. */
    private static void quad(VertexConsumer buffer, PoseStack.Pose pose, int color, float... v) {
        for (int i = 0; i < 4; i++) {
            buffer.addVertex(pose, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(color);
        }
        for (int i = 3; i >= 0; i--) {
            buffer.addVertex(pose, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(color);
        }
    }
}
