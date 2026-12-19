package net.minecraft.dispenser;

public interface IBlockSource extends net.minecraft.dispenser.ILocatableSource {
    default net.minecraft.util.math.BlockPos func_180699_d() { return null; }
    default net.minecraft.block.state.IBlockState func_189992_e() { return null; }
    default net.minecraft.world.World func_82618_k() { return null; }
}
