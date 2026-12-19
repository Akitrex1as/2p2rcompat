package vazkii.quark.api;

public interface IFuseIgnitable {
    default void onIgnitedByFuse(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2) { }
}
