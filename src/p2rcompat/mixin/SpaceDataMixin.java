package p2rcompat.mixin;

import asmodeuscore.core.astronomy.SpaceData;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The planet map rebuilds the lists of GalaxyRegistry on every getChildren call on the client thread, while the server
 * thread of a single player world goes through them for the telescope, and the game crashed. The rebuild is skipped
 * unless a body was really added. P2RCompat.postInit builds the lists once, before any server runs.
 */
@Mixin(value = SpaceData.class, remap = false)
public abstract class SpaceDataMixin {

    @Unique
    private static int p2rcompat$lastBodyCount = -1;

    @Inject(method = "refreshGalaxies", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$skipUnchangedRefresh(CallbackInfo ci) {
        int bodyCount = SpaceData.getRegisteredCelestialBodies().size()
                + GalaxyRegistry.getPlanets().size()
                + GalaxyRegistry.getMoons().size()
                + GalaxyRegistry.getSatellites().size();
        if (bodyCount == p2rcompat$lastBodyCount) {
            ci.cancel();
        } else {
            p2rcompat$lastBodyCount = bodyCount;
        }
    }
}
