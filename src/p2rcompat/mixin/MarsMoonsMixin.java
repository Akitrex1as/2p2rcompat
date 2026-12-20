package p2rcompat.mixin;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.shader.Shaders;

/**
 * Phobos and Deimos in the sky of Mars. GalaxySpace adds their light to the sky behind them. The sky of a shader pack is so
 * bright that only a white spot was left of a moon; with shaders on they cover the sky instead.
 */
@Mixin(targets = "galaxyspace.systems.SolarSystem.planets.mars.dimension.sky.SkyProviderMars", remap = false)
public abstract class MarsMoonsMixin {

    @Inject(method = "rendererSky", at = @At("HEAD"))
    private void p2rcompat$cover(Tessellator tessellator, BufferBuilder buffer, float size, float ticks, CallbackInfo ci) {
        if (Shaders.inUse()) {
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
    }

    @Inject(method = "rendererSky", at = @At("RETURN"))
    private void p2rcompat$add(Tessellator tessellator, BufferBuilder buffer, float size, float ticks, CallbackInfo ci) {
        if (Shaders.inUse()) {
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        }
    }
}
