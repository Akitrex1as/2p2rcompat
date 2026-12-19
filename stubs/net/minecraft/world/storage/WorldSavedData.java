package net.minecraft.world.storage;

public abstract class WorldSavedData {
    public WorldSavedData(java.lang.String a0) {}
    protected WorldSavedData() {}
    public net.minecraft.nbt.NBTTagCompound writeToNBT(net.minecraft.nbt.NBTTagCompound a0) { return null; }
    public void readFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void markDirty() { }
}
