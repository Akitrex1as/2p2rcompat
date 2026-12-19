package micdoodle8.mods.galacticraft.api.prefab.entity;

public abstract class EntitySpaceshipBase extends net.minecraft.entity.Entity implements micdoodle8.mods.galacticraft.core.network.IPacketReceiver, micdoodle8.mods.galacticraft.api.entity.IIgnoreShift, micdoodle8.mods.galacticraft.api.entity.ITelemetry {
    public net.minecraftforge.fluids.FluidTank fuelTank;
    public int launchPhase;
    public void failRocket() { }
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void onUpdate() { }
    public void entityInit() { }
    public java.util.List<net.minecraft.item.ItemStack> getItemsDropped(java.util.List<net.minecraft.item.ItemStack> a0) { return null; }
    public float getRenderOffsetY() { return 0; }
    public void onLaunch() { }
    public void onReachAtmosphere() { }
    public void setLaunchPhase(micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase a0) { }
    public static enum EnumLaunchPhase {
        UNIGNITED, IGNITED, LAUNCHED, LANDING;
    }
}
