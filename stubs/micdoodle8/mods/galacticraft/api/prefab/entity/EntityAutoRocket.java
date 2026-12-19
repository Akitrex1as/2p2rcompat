package micdoodle8.mods.galacticraft.api.prefab.entity;

public abstract class EntityAutoRocket extends micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase implements micdoodle8.mods.galacticraft.api.entity.ILandable, net.minecraft.inventory.IInventory, micdoodle8.mods.galacticraft.api.entity.IEntityNoisy {
    public net.minecraft.util.math.BlockPos targetVec;
    public void failRocket() { }
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void onUpdate() { }
    public java.util.List<net.minecraft.item.ItemStack> getItemsDropped(java.util.List<net.minecraft.item.ItemStack> a0) { return null; }
    public void onLaunch() { }
    public void stopRocketSound() { }
}
