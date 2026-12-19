package p2rcompat.mixin;

import asmodeuscore.core.handler.ProviderFogHandler;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * AsmodeusCore blends the fog colour over a square of blocks around the player and asks the planet for the same colour
 * (getFogColor) at every one of them, every frame. The arguments never change inside the loop, so one call is enough.
 */
@Mixin(value = ProviderFogHandler.class, remap = false)
public abstract class ProviderFogHandlerMixin {

    /** The colour of this frame, null until it is first asked for. Only the render thread comes here. */
    @Unique
    private static Vec3d p2rcompat$color;

    @Inject(method = "getFogBlendColour", at = @At("HEAD"))
    private static void p2rcompat$resetColor(CallbackInfoReturnable<Vec3d> cir) {
        p2rcompat$color = null;
    }

    @Redirect(method = "getFogBlendColour", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/WorldProvider;func_76562_b(FF)Lnet/minecraft/util/math/Vec3d;"))
    private static Vec3d p2rcompat$reuseColor(WorldProvider provider, float celestialAngle, float partialTicks) {
        if (p2rcompat$color == null) {
            p2rcompat$color = provider.func_76562_b(celestialAngle, partialTicks);
        }
        return p2rcompat$color;
    }
}
