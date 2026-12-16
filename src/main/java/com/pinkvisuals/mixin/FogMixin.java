package com.pinkvisuals.mixin;

import com.pinkvisuals.PinkVisuals;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogMixin {
    @Inject(method = "computeFogColor", at = @At("RETURN"), require = 0)
    private void pinkvisuals$fog(Camera camera, float partialTick, ClientLevel level, int distance,
                                 float darkness, CallbackInfoReturnable<Vector4f> cir) {
        if (!PinkVisuals.enabled || level.dimension() != Level.OVERWORLD
                || camera.getFluidInCamera() != FogType.NONE) return;
        Vector4f color = cir.getReturnValue();
        // яркость берём из игры, чтобы ночью горизонт оставался тёмным
        float light = Math.max(color.x, Math.max(color.y, color.z));
        color.x = ((PinkVisuals.FOG_COLOR >> 16) & 255) / 255f * light;
        color.y = ((PinkVisuals.FOG_COLOR >> 8) & 255) / 255f * light;
        color.z = (PinkVisuals.FOG_COLOR & 255) / 255f * light;
    }
}
