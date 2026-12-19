package p2rcompat.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.TimeCommand;

/**
 * Marks the run of /time, so World Engine planets need not walk the call stack to find out (WorldEngineTimeMixin).
 * A mistyped /time leaves the mark set until the next one. That is harmless: the planets only save their time offset
 * then, and nothing but /time reads it.
 */
@Mixin(targets = "net.minecraft.command.CommandTime", remap = false)
public abstract class CommandTimeFlagMixin {

    @Inject(method = "func_184881_a", at = @At("HEAD"))
    private void p2rcompat$start(CallbackInfo ci) {
        TimeCommand.set(true);
    }

    @Inject(method = "func_184881_a", at = @At("RETURN"))
    private void p2rcompat$end(CallbackInfo ci) {
        TimeCommand.set(false);
    }
}
