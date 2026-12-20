package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import p2rcompat.shader.Shaders;

/**
 * Venus turns the other way round than the Earth, so Galacticraft moves its Sun from west to east. Shaders always take the
 * Sun for the Earth's, and light and shadows came from one side while the Sun stood on the other. While shaders are on,
 * the Sun stands where they expect it.
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.planets.venus.client.SkyProviderVenus", remap = false)
public abstract class VenusSunMixin {

    // 4: the glow, 6: the Sun itself (2 would be the stars)
    @ModifyArg(method = "render", index = 0, at = @At(value = "INVOKE", ordinal = 4,
            target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V"))
    private float p2rcompat$turnGlow(float angle) {
        return Shaders.inUse() ? -angle : angle;
    }

    @ModifyArg(method = "render", index = 0, at = @At(value = "INVOKE", ordinal = 6,
            target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V"))
    private float p2rcompat$turnSun(float angle) {
        return Shaders.inUse() ? -angle : angle;
    }
}
