package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.FrostPixels;

/** Window frost in pixels: each window's offset into the frost texture lands on the pixel grid (FrostPixels). */
@Mixin(targets = "org.orecruncher.dsurround.client.weather.frost.FrostRenderer", remap = false)
public abstract class DSFrostOffsetMixin {

    @Inject(method = "shift", at = @At("RETURN"), cancellable = true, require = 0)
    private static void p2rcompat$pixelGrid(int plane, int salt, CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(FrostPixels.snapOffset(cir.getReturnValueF()));
    }
}
