package p2rcompat.mixin.early;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Glass panes standing on each other showed a line at every joint: the game's pane models draw the top and bottom edge
 * even where the next pane covers it. assets/minecraft/models/block/pane_*.json now lets the game skip those edges, and
 * this class keeps them where the next pane has fewer arms, so no arm is left without its edge.
 * The same models also stop mirroring the texture on one face: connected textures put the frame in the middle of a pane
 * there, half a block from the edge of the glass.
 */
@Mixin(targets = "net.minecraft.block.BlockPane", remap = false)
public abstract class StackedPaneMixin {

    @Inject(method = "shouldSideBeRendered", at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$keepOpenEdges(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side,
                                         CallbackInfoReturnable<Boolean> result) {
        if (side.getAxis() != EnumFacing.Axis.Y) {
            return;
        }
        BlockPos nextPos = pos.offset(side);
        IBlockState next = world.getBlockState(nextPos);
        if (next.getBlock() == (Block) (Object) this) {
            result.setReturnValue(!p2rcompat$covers(next.getActualState(world, nextPos), state.getActualState(world, pos)));
        }
    }

    private static boolean p2rcompat$covers(IBlockState next, IBlockState pane) {
        for (PropertyBool arm : new PropertyBool[]{BlockPane.NORTH, BlockPane.EAST, BlockPane.SOUTH, BlockPane.WEST}) {
            if (pane.getValue(arm) && !next.getValue(arm)) {
                return false;
            }
        }
        return true;
    }
}
