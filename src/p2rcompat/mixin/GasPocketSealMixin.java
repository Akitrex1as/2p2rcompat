package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * GalaxySpace places Overworld natural gas pockets like ore veins. A pocket that touched the sea floor leaked into the
 * water, and gas, being lighter than water, rose through the ocean into a pillar up to the sky. Gas is no longer placed
 * next to a liquid: the pocket stays sealed in rock, the touching spots stay stone. Unloaded neighbours are not looked
 * at, so this never makes world generation spill into new chunks.
 */
@Mixin(targets = "galaxyspace.core.prefab.world.gen.WorldGenNaturalGas", remap = false)
public abstract class GasPocketSealMixin {

    @Redirect(method = "generateOre", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;func_180501_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"))
    private boolean p2rcompat$sealed(World world, BlockPos pos, IBlockState gas, int flags) {
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos side = pos.func_177972_a(facing);
            if (world.func_175667_e(side) && world.func_180495_p(side).func_185904_a().func_76224_d()) {
                return false;
            }
        }
        return world.func_180501_a(pos, gas, flags);
    }
}
