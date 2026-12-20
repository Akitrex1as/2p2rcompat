package p2rcompat.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.GasEscape;

/** Counts Titan's smoke as air pollution at the height it rests at there, see GasEscape and PollutantHeightMixin. */
@Mixin(targets = "com.endertech.minecraft.mods.adpother.blocks.GasEmission", remap = false)
public abstract class PollutantLayerMixin {

    @Inject(method = "affectsPollutionLevel", at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$layerUnderClouds(World world, BlockPos pos, IBlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (GasEscape.risesHigher((Block) (Object) this, world)) {
            cir.setReturnValue(GasEscape.inSmokeLayer(pos));
        }
    }
}
