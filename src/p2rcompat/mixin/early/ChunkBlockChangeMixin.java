package p2rcompat.mixin.early;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.blast.BlastPlanner;

/**
 * Every block change goes through Chunk.setBlockState, whatever flags the caller used: while some lit TNT has its
 * blast worked out ahead (BlastPlanner), a change near it is passed on so the rays through that block are redone.
 * With no TNT lit this is one static field read per change.
 */
@Mixin(targets = "net.minecraft.world.chunk.Chunk", remap = false)
public abstract class ChunkBlockChangeMixin {

    @Shadow @Final private World field_76637_e;

    @Inject(method = "func_177436_a", at = @At("RETURN"))
    private void p2rcompat$blockChanged(BlockPos pos, IBlockState state, CallbackInfoReturnable<IBlockState> cir) {
        if (BlastPlanner.isActive() && cir.getReturnValue() != null && !field_76637_e.field_72995_K) {
            BlastPlanner.onChange(field_76637_e, pos, cir.getReturnValue(), state);
        }
    }
}
