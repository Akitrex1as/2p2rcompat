package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pulsar marks some smooth-light samples at a face corner as hidden and swaps them for darker values, then relights
 * the whole face from those corners. In a one-block recess this left one corner of each side face pitch black in
 * daylight. Reporting no hidden samples keeps Forge's own corner blending, as without Pulsar.
 */
@Mixin(targets = "com.sumirelabs.pulsar.light.SmoothLightOcclusion", remap = false)
public abstract class PulsarHiddenCornerMixin {
    @Inject(method = "hiddenSamples", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$noHiddenSamples(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }
}
