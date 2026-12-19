package p2rcompat.mixin.early;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.SnowSteps;

/**
 * Stairs join into corners by looking at the stairs next to them. Stairs under Snow Real Magic's snow are a snow
 * block with the stairs in a tile entity, so look through the snow (SnowSteps).
 */
@Mixin(targets = "net.minecraft.block.BlockStairs", remap = false)
public abstract class StairsUnderSnowMixin {

    @Redirect(method = {"getStairsShape", "isDifferentStairs"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/IBlockAccess;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;"),
            require = 0)
    private static IBlockState p2rcompat$throughSnow(IBlockAccess world, BlockPos pos) {
        return SnowSteps.unwrap(world, pos);
    }
}
