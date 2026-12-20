package p2rcompat.mixin;

import net.minecraft.client.renderer.Tessellator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.shader.Shaders;

/**
 * The glow GalaxySpace draws around the Sun. Shaders add their own around a large Sun; only where the Sun is a dot (Triton,
 * Pluto, Haumea, the Kuiper belt) the drawn glow with its rays stays.
 */
@Mixin(targets = "asmodeuscore.core.astronomy.sky.SkyProviderBase", remap = false)
public abstract class SunGlowMixin {

    /** Triton's glow is 6.7 in size, the next one 8.5. */
    private static final float p2rcompat$SMALL = 7.5F;

    @Inject(method = "renderSunAura(Lnet/minecraft/client/renderer/Tessellator;FFLasmodeuscore/api/dimension/IAdvancedSpace$StarColor;)V",
            at = @At("HEAD"), cancellable = true)
    private void p2rcompat$onlySmallSun(Tessellator tessellator, float size, float light, @Coerce Object color,
            CallbackInfo info) {
        if (size > p2rcompat$SMALL && Shaders.inUse()) {
            info.cancel();
        }
    }
}
