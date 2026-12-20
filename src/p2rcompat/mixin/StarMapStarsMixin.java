package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.StarMap;

import java.util.List;

/** Galactic Research's copy of the star map: gives the researched stars to the menu, see {@link StarMapMixin}. */
@Mixin(targets = "igentuman.galacticresearch.client.gui.GRGuiCelestialSelectionGalaxySpace", remap = false)
public abstract class StarMapStarsMixin {

    @Shadow private List<SolarSystem> starlist;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void p2rcompat$fillStarMenu(CallbackInfo info) {
        ((StarMap) this).p2rcompat$setStars(starlist);
    }
}
