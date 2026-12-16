package com.pinkvisuals.mixin;

import com.pinkvisuals.PinkVisuals;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.SkyRenderState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"), require = 0)
    private void pinkvisuals$sky(ClientLevel level, float partialTick, Camera camera,
                                 SkyRenderState state, CallbackInfo ci) {
        if (PinkVisuals.enabled && level.dimension() == Level.OVERWORLD) {
            state.skyColor = 0xFF000000 | PinkVisuals.SKY_COLOR;
        }
    }
}
