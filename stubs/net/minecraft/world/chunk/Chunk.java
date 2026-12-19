package net.minecraft.world.chunk;

public class Chunk {
    public int x;
    public int z;
    public net.minecraft.world.World getWorld() { return null; }
    public net.minecraft.tileentity.TileEntity getTileEntity(net.minecraft.util.math.BlockPos a0, net.minecraft.world.chunk.Chunk.EnumCreateEntityType a1) { return null; }
    public void setModified(boolean a0) { }
    public net.minecraft.block.state.IBlockState getBlockState(net.minecraft.util.math.BlockPos a0) { return null; }
    public net.minecraft.world.chunk.storage.ExtendedBlockStorage[] getBlockStorageArray() { return null; }
    public boolean needsSaving(boolean a0) { return false; }
    public void generateSkylightMap() { }
    public int getTopFilledSegment() { return 0; }
    public void markDirty() { }
    public static enum EnumCreateEntityType {
        IMMEDIATE, QUEUED, CHECK;
    }
}
