package net.minecraft.entity.player;

public class EntityPlayerMP extends net.minecraft.entity.player.EntityPlayer implements net.minecraft.inventory.IContainerListener {
    public boolean isDead;
    public float fallDistance;
    public double posZ;
    public double posY;
    public double posX;
    public net.minecraft.world.World world;
    public int ticksExisted;
    public net.minecraft.entity.player.InventoryPlayer inventory;
    public net.minecraft.entity.player.PlayerCapabilities capabilities;
    public net.minecraft.server.MinecraftServer server;
    public java.util.UUID getUniqueID() { return null; }
    public float getMaxHealth() { return 0; }
    public net.minecraft.entity.ai.attributes.IAttributeInstance getEntityAttribute(net.minecraft.entity.ai.attributes.IAttribute a0) { return null; }
    public double getDistanceSqToCenter(net.minecraft.util.math.BlockPos a0) { return 0; }
    public boolean isSpectator() { return false; }
    public net.minecraft.server.MinecraftServer getServer() { return null; }
    public void setItemStackToSlot(net.minecraft.inventory.EntityEquipmentSlot a0, net.minecraft.item.ItemStack a1) { }
    public net.minecraft.item.ItemStack getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot a0) { return null; }
    public java.lang.String getName() { return null; }
    public boolean attackEntityFrom(net.minecraft.util.DamageSource a0, float a1) { return false; }
    public void addPotionEffect(net.minecraft.potion.PotionEffect a0) { }
    public net.minecraft.world.WorldServer getServerWorld() { return null; }
    public void closeContainer() { }
    public void openGui(java.lang.Object a0, int a1, net.minecraft.world.World a2, int a3, int a4, int a5) { }
}
