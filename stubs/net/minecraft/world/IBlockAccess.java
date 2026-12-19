package net.minecraft.world;

public interface IBlockAccess {
    default net.minecraft.tileentity.TileEntity getTileEntity(net.minecraft.util.math.BlockPos a0) { return null; }
    default net.minecraft.block.state.IBlockState getBlockState(net.minecraft.util.math.BlockPos a0) { return null; }
}
