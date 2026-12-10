package dev.voidex.mixin.client;

import dev.voidex.module.VoidexModules;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    @Inject(method = "extract", at = @At("TAIL"))
    private void voidex$applyFullbright(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        if (!VoidexModules.FULLBRIGHT.isEnabled()) {
            return;
        }

        renderState.ambientColor = LightmapRenderStateExtractor.WHITE;
        renderState.blockFactor = 0.0F;
        renderState.skyFactor = 0.0F;
        renderState.darknessEffectScale = 0.0F;
        renderState.bossOverlayWorldDarkening = 0.0F;
    }
}
