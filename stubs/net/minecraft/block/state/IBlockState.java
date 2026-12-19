package net.minecraft.block.state;

public interface IBlockState extends net.minecraft.block.state.IBlockBehaviors, net.minecraft.block.state.IBlockProperties {
    default <T extends java.lang.Comparable<T>, V extends T> net.minecraft.block.state.IBlockState withProperty(net.minecraft.block.properties.IProperty<T> a0, V a1) { return null; }
    default java.util.Collection<net.minecraft.block.properties.IProperty<?>> getPropertyKeys() { return null; }
    default <T extends java.lang.Comparable<T>> T getValue(net.minecraft.block.properties.IProperty<T> a0) { return null; }
    default net.minecraft.block.Block getBlock() { return null; }
    default net.minecraft.util.math.AxisAlignedBB getCollisionBoundingBox(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default int getLightOpacity() { return 0; }
    default boolean shouldSideBeRendered(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.EnumFacing a2) { return false; }
    default net.minecraft.block.state.IBlockState getActualState(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default net.minecraft.util.EnumBlockRenderType getRenderType() { return null; }
    default net.minecraft.block.material.Material getMaterial() { return null; }
    default int getLightValue() { return 0; }
    default void addCollisionBoxToList(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.math.AxisAlignedBB a2, java.util.List a3, net.minecraft.entity.Entity a4, boolean a5) { }
    default boolean isFullBlock() { return false; }
    default int getLightOpacity(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return 0; }
}
