package p2rcompat.mixin;

import net.minecraft.util.math.BlockPos;
import org.orecruncher.dsurround.client.weather.frost.IFrostWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.FrostPixels;

/** Windows frost with snow in front of them (FrostPixels). */
@Mixin(targets = "org.orecruncher.dsurround.client.weather.frost.FrostFaces", remap = false)
public abstract class DSFrostSnowMixin {

    @Inject(method = "isOpen", at = @At("RETURN"), cancellable = true, require = 0)
    private static void p2rcompat$snowIsOpen(IFrostWorld world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && FrostPixels.open(world, pos)) {
            cir.setReturnValue(true);
        }
    }
}
