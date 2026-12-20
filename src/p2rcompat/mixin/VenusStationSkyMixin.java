package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The station over Venus had a bright blue sky and an orange void below. Space is black, as at the station over Mars. */
@Mixin(targets = "galaxyspace.systems.SolarSystem.satellites.venus.dimension.WorldProviderVenusSS", remap = false)
public abstract class VenusStationSkyMixin {

    @Inject(method = {"getSkyColor()Lmicdoodle8/mods/galacticraft/api/vector/Vector3;",
            "getFogColor()Lmicdoodle8/mods/galacticraft/api/vector/Vector3;"}, at = @At("HEAD"), cancellable = true)
    private void p2rcompat$black(CallbackInfoReturnable<Vector3> info) {
        info.setReturnValue(new Vector3(0.0, 0.0, 0.0));
    }
}
