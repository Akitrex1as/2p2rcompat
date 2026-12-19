package p2rcompat.mixin.early;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.IceMelt;

/**
 * Block.randomTick: ice in hot places melts (IceMelt). None of the ice blocks override randomTick, so they all come
 * here; every other block leaves at the first check (a set lookup).
 */
@Mixin(targets = "net.minecraft.block.Block", remap = false)
public abstract class IceMeltMixin {

    @Inject(method = {"func_180645_a", "randomTick"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$meltInHeat(World world, BlockPos pos, IBlockState state, Random rand, CallbackInfo ci) {
        if (IceMelt.melt((Block) (Object) this, world, pos, state, rand)) {
            ci.cancel();
        }
    }
}
