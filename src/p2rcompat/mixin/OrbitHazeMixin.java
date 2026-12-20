package p2rcompat.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.OrbitHaze;

/** Blue glow around the Earth under the space station (OrbitHaze), drawn right after Galacticraft's picture of it. */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.client.SkyProviderOrbit", remap = false)
public abstract class OrbitHazeMixin {

    /** the only draw() after the picture is chosen; the picture's own place and size are still set */
    @Inject(method = "render", require = 0,
            slice = @Slice(from = @At(value = "FIELD",
                    target = "Lmicdoodle8/mods/galacticraft/core/client/SkyProviderOrbit;planetToRender:Lnet/minecraft/util/ResourceLocation;")),
            at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER,
                    target = "Lnet/minecraft/client/renderer/Tessellator;draw()V"))
    private void p2rcompat$haze(float partialTicks, WorldClient world, Minecraft mc, CallbackInfo ci) {
        OrbitHaze.draw(world.getCelestialAngle(partialTicks));
    }
}
