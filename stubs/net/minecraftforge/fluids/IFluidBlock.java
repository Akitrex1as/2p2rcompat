package net.minecraftforge.fluids;

public interface IFluidBlock {
    default boolean canDrain(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1) { return false; }
    default net.minecraftforge.fluids.FluidStack drain(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, boolean a2) { return null; }
    default net.minecraftforge.fluids.Fluid getFluid() { return null; }
}
