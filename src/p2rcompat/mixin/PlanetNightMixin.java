package p2rcompat.mixin;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The night side of Mars seen from its station and from Phobos. GalaxySpace draws it as a plain black shape but leaves
 * the planet's texture on. A shader pack takes the colour of a textured sky shape from the last glColor, not from the
 * shape, so the night was as faint as the film drawn just before it (40 % instead of 90 %).
 */
@Mixin(targets = {"galaxyspace.systems.SolarSystem.satellites.mars.dimension.sky.SkyProviderMarsSS",
        "galaxyspace.systems.SolarSystem.moons.phobos.dimension.sky.SkyProviderPhobos"}, remap = false)
public abstract class PlanetNightMixin {

    @Inject(method = "rendererSky", require = 0, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private void p2rcompat$plain(Tessellator tessellator, BufferBuilder buffer, float size, float ticks,
            CallbackInfo ci) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    @Inject(method = "rendererSky", require = 0, at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private void p2rcompat$textured(Tessellator tessellator, BufferBuilder buffer, float size, float ticks,
            CallbackInfo ci) {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }
}
