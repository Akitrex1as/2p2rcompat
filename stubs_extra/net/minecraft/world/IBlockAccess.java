package net.minecraft.world;

public interface IBlockAccess {
    default net.minecraft.tileentity.TileEntity func_175625_s(net.minecraft.util.math.BlockPos a0) { return null; }
    default net.minecraft.block.state.IBlockState func_180495_p(net.minecraft.util.math.BlockPos a0) { return null; }
}
