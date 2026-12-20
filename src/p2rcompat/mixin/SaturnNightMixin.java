package p2rcompat.mixin;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Night on Saturn and on its rings seen from Enceladus: the same fault as in PlanetNightMixin. Draws in rendererSky:
 * 0 Titan, 1 Saturn, 2 Saturn's night, 3 the rings, 4 the rings' night (it needs the rings' texture for its outline).
 */
@Mixin(targets = "galaxyspace.systems.SolarSystem.moons.enceladus.dimension.sky.SkyProviderEnceladus", remap = false)
public abstract class SaturnNightMixin {

    @Inject(method = "rendererSky", require = 0, at = @At(value = "INVOKE", ordinal = 2,
            target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private void p2rcompat$plain(Tessellator tessellator, BufferBuilder buffer, float size, float ticks,
            CallbackInfo ci) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    @Inject(method = "rendererSky", require = 0, at = @At(value = "INVOKE", ordinal = 2, shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private void p2rcompat$textured(Tessellator tessellator, BufferBuilder buffer, float size, float ticks,
            CallbackInfo ci) {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Inject(method = "rendererSky", require = 0, at = @At(value = "INVOKE", ordinal = 4,
            target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private void p2rcompat$ringsNight(Tessellator tessellator, BufferBuilder buffer, float size, float ticks,
            CallbackInfo ci) {
        GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.9F);
    }
}
