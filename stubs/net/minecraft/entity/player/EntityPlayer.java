package net.minecraft.entity.player;

public abstract class EntityPlayer extends net.minecraft.entity.EntityLivingBase {
    public boolean onGround;
    public boolean collidedHorizontally;
    public boolean collidedVertically;
    public float rotationPitch;
    public boolean isDead;
    public boolean velocityChanged;
    public float fallDistance;
    public double motionX;
    public double posZ;
    public double posY;
    public double posX;
    public double prevPosZ;
    public double prevPosY;
    public double prevPosX;
    public net.minecraft.world.World world;
    public int ticksExisted;
    public float rotationYaw;
    public double motionZ;
    public double motionY;
    public net.minecraft.entity.player.InventoryPlayer inventory;
    public net.minecraft.entity.player.PlayerCapabilities capabilities;
    public java.util.UUID getUniqueID() { return null; }
    public void sendMessage(net.minecraft.util.text.ITextComponent a0) { }
    public net.minecraft.entity.item.EntityItem dropItem(net.minecraft.item.ItemStack a0, boolean a1, boolean a2) { return null; }
    public net.minecraft.util.math.Vec3d getPositionEyes(float a0) { return null; }
    public boolean isSpectator() { return false; }
    public boolean isInLava() { return false; }
    public net.minecraft.server.MinecraftServer getServer() { return null; }
    public boolean isRiding() { return false; }
    public net.minecraft.item.ItemStack getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot a0) { return null; }
    public net.minecraft.item.ItemStack getHeldItem(net.minecraft.util.EnumHand a0) { return null; }
    public boolean isElytraFlying() { return false; }
    public net.minecraft.item.ItemStack getHeldItemMainhand() { return null; }
    public boolean isCreative() { return false; }
    public java.lang.String getName() { return null; }
    public net.minecraft.util.math.Vec3d getLookVec() { return null; }
    public boolean isInWater() { return false; }
    public double getDistanceSq(double a0, double a1, double a2) { return 0; }
    public boolean isSneaking() { return false; }
    public net.minecraft.util.math.Vec3d getLook(float a0) { return null; }
    public net.minecraft.entity.item.EntityItem dropItem(net.minecraft.item.ItemStack a0, boolean a1) { return null; }
    public void addExhaustion(float a0) { }
    public net.minecraft.entity.item.EntityItem dropItem(boolean a0) { return null; }
    public void openGui(java.lang.Object a0, int a1, net.minecraft.world.World a2, int a3, int a4, int a5) { }
}
