package p2rcompat.mixin;

import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.orecruncher.dsurround.client.handlers.fog.FogResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.SnowFog;

/** Thick fog in falling snow (SnowFog), on top of Dynamic Surroundings' fog. */
@Mixin(targets = "org.orecruncher.dsurround.client.handlers.fog.HolisticFogRangeCalculator", remap = false)
public abstract class SnowFogMixin {

    @Inject(method = "calculate", at = @At("RETURN"), require = 0)
    private void p2rcompat$snowFog(EntityViewRenderEvent.RenderFogEvent event, CallbackInfoReturnable<FogResult> cir) {
        FogResult fog = cir.getReturnValue();
        if (fog != null) {
            SnowFog.apply(fog, event.getFarPlaneDistance());
        }
    }
}
