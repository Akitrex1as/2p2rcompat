package net.minecraft.block.state;

public interface IBlockProperties {
    default net.minecraft.block.state.IBlockState func_185899_b(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default int func_185891_c() { return 0; }
    default int getLightOpacity(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return 0; }
    default void func_185908_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.math.AxisAlignedBB a2, java.util.List<net.minecraft.util.math.AxisAlignedBB> a3, net.minecraft.entity.Entity a4, boolean a5) {}
    default boolean func_185894_c(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1, net.minecraft.util.EnumFacing a2) { return false; }
    default net.minecraft.util.math.AxisAlignedBB func_185890_d(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return null; }
    net.minecraft.block.material.Material func_185904_a();
    boolean func_185913_b();
    int func_185906_d();
}
