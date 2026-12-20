package p2rcompat.mixin;

import net.minecraft.block.BlockPane;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Connected textures drew the glass frame all around a window, so a line ran between the panes and the wall. For a pane
 * a solid block now counts as more glass: the frame stays only where the glass ends in the open.
 */
@Mixin(targets = "team.chisel.ctm.client.util.CTMLogic", remap = false)
public abstract class PaneFrameMixin {

    @Inject(method = "isConnected(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;Lnet/minecraft/block/state/IBlockState;)Z",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$joinWalls(IBlockAccess world, BlockPos pane, BlockPos neighbour, EnumFacing face, IBlockState state,
                                     CallbackInfoReturnable<Boolean> result) {
        if (state.getBlock() instanceof BlockPane && world.getBlockState(neighbour).isOpaqueCube()) {
            result.setReturnValue(true);
        }
    }
}
