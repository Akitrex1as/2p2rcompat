package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.core.client.render.RenderPlanet;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import micdoodle8.mods.galacticraft.core.client.screen.DrawGameScreen;
import p2rcompat.SatelliteMap;
import p2rcompat.ScreenMarkers;

/**
 * Galacticraft's display screen, mode 1: the satellite map of the land around the screen, or while that map is not
 * ready, a turning globe. Without a satellite (SatelliteMap.mapUnlocked) both show animated static. Away from Earth
 * the globe was always Earth's; here it is the body the screen stands on. Both paths start after render() has set
 * the texture window for this screen's size, so draw2DTexture() crops the static like it crops the map.
 * Over the map the viewer's Antique Atlas markers and the players are drawn (ScreenMarkers).
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.client.screen.GameScreenBasic", remap = false)
public abstract class ScreenNoSignalMixin {

    @Shadow private TextureManager renderEngine;
    @Shadow private float frameA;
    @Shadow private float frameBx;
    @Shadow private float frameBy;
    @Shadow private double textureAx;
    @Shadow private double textureAy;
    @Shadow private double textureBx;
    @Shadow private double textureBy;

    @Shadow private void draw2DTexture() { throw new AssertionError(); }

    /** right after the map itself is drawn (the first draw2DTexture of render, in mode 1 with the map ready) */
    @Inject(method = "render", at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER,
            target = "Lmicdoodle8/mods/galacticraft/core/client/screen/GameScreenBasic;draw2DTexture()V"))
    private void p2rcompat$atlasMarkers(int type, float ticks, float sizeX, float sizeY, IScreenManager scr,
                                        CallbackInfo ci) {
        if (scr instanceof DrawGameScreen)
            ScreenMarkers.draw((DrawGameScreen) scr, frameA, frameBx, frameBy, textureAx, textureAy, textureBx, textureBy);
    }

    @Inject(method = "render", at = @At(value = "FIELD",
            target = "Lmicdoodle8/mods/galacticraft/core/client/screen/DrawGameScreen;mapDone:Z"), cancellable = true)
    private void p2rcompat$mapNeedsSatellite(int type, float ticks, float sizeX, float sizeY, IScreenManager scr,
                                             CallbackInfo ci) {
        if (SatelliteMap.mapUnlocked(scr.getWorldProvider().getDimension())) return;
        p2rcompat$static(ci);
    }

    @Inject(method = "render", at = @At(value = "FIELD",
            target = "Lmicdoodle8/mods/galacticraft/core/proxy/ClientProxyCore;overworldTexturesValid:Z"), cancellable = true)
    private void p2rcompat$globe(int type, float ticks, float sizeX, float sizeY, IScreenManager scr, CallbackInfo ci) {
        int dim = scr.getWorldProvider().getDimension();
        if (!SatelliteMap.mapUnlocked(dim)) { p2rcompat$static(ci); return; }
        CelestialBody body = SatelliteMap.bodyOf(dim);
        if (body == null || body.getBodyIcon() == null) return;   // Earth: Galacticraft's own globe of this world
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b(sizeX / 2.0F, sizeY / 2.0F, 0.0F);
        RenderPlanet.renderPlanet(body.getBodyIcon(), Math.min(sizeX, sizeY) - 0.2F, ticks, 45.0F);
        GlStateManager.func_179121_F();
        ci.cancel();
    }

    private void p2rcompat$static(CallbackInfo ci) {
        renderEngine.func_110577_a(SatelliteMap.noSignal());
        draw2DTexture();
        ci.cancel();
    }
}
