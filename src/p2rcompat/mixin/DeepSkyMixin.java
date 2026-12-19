package p2rcompat.mixin;

import igentuman.galacticresearch.sky.body.Researchable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.DeepSky;

import java.util.List;

/** Adds the planets of neighbouring stars to what a telescope at the edge of a system can observe (see DeepSky). */
@Mixin(targets = "igentuman.galacticresearch.sky.SkyModel", remap = false)
public abstract class DeepSkyMixin {

    @Inject(method = "getCurrentSystemBodies", at = @At("RETURN"))
    private void p2rcompat$deepSky(int dimension, CallbackInfoReturnable<List<Researchable>> cir) {
        String[] names = DeepSky.visibleFrom(dimension);
        List<Researchable> bodies = cir.getReturnValue();
        if (names == null || bodies == null) {
            return;
        }
        for (String name : names) {
            Researchable body = Researchable.get(name);
            if (body != null && !bodies.contains(body)) {
                bodies.add(body);
            }
        }
    }
}
