package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.sodiumdynamiclights.SodiumDynamicLights;
import toni.sodiumdynamiclights.config.DynamicLightsConfig;

/** Pulsar samples slabs and stairs on its own path, past the method held light hooks into, so they stayed dark beside a lit wall. */
@Mixin(targets = "com.sumirelabs.pulsar.light.PartialFaceLight", remap = false)
public abstract class PartialFaceDynamicLightMixin {
    @Inject(method = "sample(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;FFFI)I", at = @At("RETURN"), cancellable = true)
    private static void p2rcompat$addHeldLight(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face, float x, float y, float z, int fallback, CallbackInfoReturnable<Integer> cir) {
        if (DynamicLightsConfig.dynamicLightsMode.isEnabled()) {
            cir.setReturnValue(SodiumDynamicLights.get().getLightmapWithDynamicLight(pos, cir.getReturnValue()));
        }
    }
}
