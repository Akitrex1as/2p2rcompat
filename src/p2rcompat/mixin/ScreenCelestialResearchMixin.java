package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.core.client.render.RenderPlanet;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.SatelliteMap;

/**
 * Galacticraft's display screen, celestial modes:
 *  2 and 3 (the star system from above and from the side): a planet, moon or station appears, with its orbit, only
 *    when the viewer has researched it with a Galactic Research satellite, or (stations) when one really orbits;
 *  4 (a slideshow, 30 s per picture: Europa, Ganymede, Io, Jupiter, Saturn): only researched bodies take part;
 *    with none researched the screen shows static. See SatelliteMap.
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.client.screen.GameScreenCelestial", remap = false)
public abstract class ScreenCelestialResearchMixin {
    @Unique
    private static final String[][] p2rcompat$SLIDES = {{"europa", "jupiter"}, {"ganymede", "jupiter"}, {"io", "jupiter"},
            {"jupiter", null}, {"saturn", null}};

    @Shadow private float centreX;
    @Shadow private float centreY;
    @Shadow private float scale;

    @Inject(method = "drawCelestialBody", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$onlyResearched(CelestialBody body, float x, float y, float ticks, float size, CallbackInfo ci) {
        if (!SatelliteMap.researched(body)) ci.cancel();
    }

    @Inject(method = "drawCircle", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$orbitOnlyResearched(CelestialBody body, CallbackInfo ci) {
        if (!SatelliteMap.researched(body)) ci.cancel();
    }

    @Inject(method = "drawPlanetsTest", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$slideNeedsResearch(float ticks, CallbackInfo ci) {
        // only researched bodies take part in the slideshow, 30 s each; none researched: static
        int[] known = new int[p2rcompat$SLIDES.length];
        int n = 0;
        for (int i = 0; i < p2rcompat$SLIDES.length; i++)
            if (SatelliteMap.researchedName(p2rcompat$SLIDES[i][0], p2rcompat$SLIDES[i][1])) known[n++] = i;
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b(centreX, centreY, 0.0F);
        if (n == 0) RenderPlanet.renderPlanet(SatelliteMap.noSignal(), scale, ticks, 8.0F);
        else RenderPlanet.renderID(known[Math.floorMod((int) (ticks / 600.0F), n)], scale, ticks);
        GlStateManager.func_179121_F();
        ci.cancel();
    }
}
