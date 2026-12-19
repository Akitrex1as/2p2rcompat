package p2rcompat.mixin;

import git.jbredwards.fluidlogged_api.api.util.FluidState;
import git.jbredwards.fluidlogged_api.mod.common.capability.FluidStateCapabilityVanilla;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pulsar reads fluid states on its lighting threads while the server thread grows this array,
 * so a reader can meet a layer that is not filled in yet. That read now counts as no fluid instead of losing the whole lighting job.
 */
@Mixin(value = FluidStateCapabilityVanilla.class, remap = false)
public abstract class FluidStateRaceMixin {
    @Shadow
    public abstract boolean hasFluidState(char key);

    @Shadow
    protected abstract FluidState getFluidState(char key);

    @Inject(method = "getFluidState(CLgit/jbredwards/fluidlogged_api/api/util/FluidState;)Lgit/jbredwards/fluidlogged_api/api/util/FluidState;", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$readSafely(char key, FluidState fallback, CallbackInfoReturnable<FluidState> cir) {
        try {
            cir.setReturnValue(hasFluidState(key) ? getFluidState(key) : fallback);
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            cir.setReturnValue(fallback);
        }
    }
}
