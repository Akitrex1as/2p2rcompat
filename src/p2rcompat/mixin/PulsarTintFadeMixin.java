package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Channels of a coloured source fade out at different distances, so the far edge of a torch's light kept only its red channel,
 * and normalising that gave pure red at the dimmest levels. The tint now follows brightness: full beside the source, gone at the edge.
 */
@Mixin(targets = "com.sumirelabs.pulsar.rgb.RgbTintBlendMode", remap = false)
public abstract class PulsarTintFadeMixin {
    private static final float FULL_LIGHT = 15.0F;
    private static final double FALLOFF = 1.5D;

    @Inject(method = "computeTint", at = @At("RETURN"))
    private void p2rcompat$fadeWithLight(float blockR, float blockG, float blockB, float skyR, float skyG, float skyB, float[] out, CallbackInfo ci) {
        float peak = Math.max(Math.max(blockR, blockG), Math.max(blockB, Math.max(skyR, Math.max(skyG, skyB))));
        float strength = (float) Math.pow(Math.min(peak / FULL_LIGHT, 1.0F), FALLOFF);
        for (int i = 0; i < 3; i++) {
            out[i] = 1.0F - (1.0F - out[i]) * strength;
        }
    }
}
