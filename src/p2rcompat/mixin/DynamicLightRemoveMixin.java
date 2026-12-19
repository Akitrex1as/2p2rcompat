package p2rcompat.mixin;

import java.util.Set;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.sodiumdynamiclights.DynamicLightSource;

/**
 * Every removed tile entity (each piston move, each broken chest...) asks Celeritas Dynamic Lights to drop it as a
 * light source. That takes the write lock, so the client thread waited for the chunk builders' reads, up to hundreds
 * of milliseconds while sections were rebuilding. Almost none of those tile entities was ever a light source: skip
 * the lock for them. The set is only changed on the client thread, which is the thread asking here.
 */
@Mixin(targets = "toni.sodiumdynamiclights.SodiumDynamicLights", remap = false)
public abstract class DynamicLightRemoveMixin {
    @Shadow
    @Final
    private Set<DynamicLightSource> dynamicLightSources;

    @Inject(method = "removeLightSource", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$skipUnknown(DynamicLightSource source, CallbackInfo ci) {
        try {
            if (!this.dynamicLightSources.contains(source)) {
                ci.cancel();
            }
        } catch (RuntimeException ignored) {
            // fall back to the locked removal
        }
    }
}
