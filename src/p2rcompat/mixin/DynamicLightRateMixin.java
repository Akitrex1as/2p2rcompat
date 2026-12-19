package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Celeritas Dynamic Lights moves lights at most every 50 ms (20 steps a second), which reads as stepping next to a
 * 60+ FPS picture. Allow ~60 updates a second; a light still only updates after moving 0.1 block, and with
 * NothiriumNoRestartMixin each section has at most one build in flight, so the extra marks cost little.
 */
@Mixin(targets = "toni.sodiumdynamiclights.SodiumDynamicLights", remap = false)
public abstract class DynamicLightRateMixin {
    @ModifyConstant(method = "updateAll", constant = @Constant(longValue = 50L))
    private long p2rcompat$faster(long original) {
        return 16L;
    }
}
