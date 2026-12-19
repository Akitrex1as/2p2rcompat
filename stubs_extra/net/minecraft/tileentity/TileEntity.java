package net.minecraft.tileentity;

public abstract class TileEntity {
    public static final net.minecraft.util.math.AxisAlignedBB INFINITE_EXTENT_AABB = null;
    public net.minecraft.world.World world;
    public net.minecraft.util.math.BlockPos pos;
    public net.minecraft.world.World getWorld() { return null; }
    public net.minecraft.util.math.BlockPos getPos() { return null; }
    public void markDirty() { }
}
