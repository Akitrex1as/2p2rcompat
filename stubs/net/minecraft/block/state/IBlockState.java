package net.minecraft.block.state;

public interface IBlockState extends net.minecraft.block.state.IBlockBehaviors, net.minecraft.block.state.IBlockProperties {
    default <T extends java.lang.Comparable<T>, V extends T> net.minecraft.block.state.IBlockState func_177226_a(net.minecraft.block.properties.IProperty<T> a0, V a1) { return null; }
    default java.util.Collection<net.minecraft.block.properties.IProperty<?>> func_177227_a() { return null; }
    default <T extends java.lang.Comparable<T>> T func_177229_b(net.minecraft.block.properties.IProperty<T> a0) { return null; }
    default net.minecraft.block.Block func_177230_c() { return null; }
    default net.minecraft.util.math.AxisAlignedBB func_185890_d(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default int func_185891_c() { return 0; }
    default boolean func_185894_c(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.EnumFacing a2) { return false; }
    default net.minecraft.block.state.IBlockState func_185899_b(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default net.minecraft.util.EnumBlockRenderType func_185901_i() { return null; }
    default net.minecraft.block.material.Material func_185904_a() { return null; }
    default int func_185906_d() { return 0; }
    default void func_185908_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.math.AxisAlignedBB a2, java.util.List a3, net.minecraft.entity.Entity a4, boolean a5) { }
    default boolean func_185913_b() { return false; }
    default int getLightOpacity(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return 0; }
}
