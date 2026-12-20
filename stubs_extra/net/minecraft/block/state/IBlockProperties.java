package net.minecraft.block.state;

public interface IBlockProperties {
    default net.minecraft.block.state.IBlockState getActualState(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default int getLightOpacity() { return 0; }
    default int getLightOpacity(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return 0; }
    default void addCollisionBoxToList(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.math.AxisAlignedBB a2, java.util.List<net.minecraft.util.math.AxisAlignedBB> a3, net.minecraft.entity.Entity a4, boolean a5) {}
    default boolean shouldSideBeRendered(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.EnumFacing a2) { return false; }
    default net.minecraft.util.math.AxisAlignedBB getCollisionBoundingBox(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    net.minecraft.block.material.Material getMaterial();
    boolean isFullBlock();
    boolean isOpaqueCube();
    int getLightValue();
}
