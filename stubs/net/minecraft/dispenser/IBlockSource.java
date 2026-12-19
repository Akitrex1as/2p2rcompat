package net.minecraft.dispenser;

public interface IBlockSource extends net.minecraft.dispenser.ILocatableSource {
    default net.minecraft.util.math.BlockPos getBlockPos() { return null; }
    default net.minecraft.block.state.IBlockState getBlockState() { return null; }
    default net.minecraft.world.World getWorld() { return null; }
}
