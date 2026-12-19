package micdoodle8.mods.galacticraft.planets.mars.entities;

public class EntityCargoRocket extends micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket implements micdoodle8.mods.galacticraft.api.entity.IRocketType, net.minecraft.inventory.IInventory, micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback {
    public EntityCargoRocket(net.minecraft.world.World a0) {}
    public EntityCargoRocket(net.minecraft.world.World a0, double a1, double a2, double a3, micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType a4) {}
    protected EntityCargoRocket() {}
    public boolean processInitialInteract(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.EnumHand a1) { return false; }
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void onUpdate() { }
    public void entityInit() { }
    public java.util.List<net.minecraft.item.ItemStack> getItemsDropped(java.util.List<net.minecraft.item.ItemStack> a0) { return null; }
    public double getOnPadYOffset() { return 0; }
    public net.minecraft.item.ItemStack getPickedResult(net.minecraft.util.math.RayTraceResult a0) { return null; }
    public void onLaunch() { }
    public void onReachAtmosphere() { }
    public void onWorldTransferred(net.minecraft.world.World a0) { }
}
