package net.minecraft.entity;

public abstract class Entity implements net.minecraft.command.ICommandSender {
    public boolean isDead;
    public boolean onGround;
    public boolean collidedHorizontally;
    public boolean collidedVertically;
    public float fallDistance;
    public float rotationYaw;
    public float rotationPitch;
    public boolean isInWater() { return false; }
    public boolean isInLava() { return false; }
    public net.minecraft.server.MinecraftServer getServer() { return null; }
    public float width;
    public float height;
    public double motionX;
    public double posZ;
    public double posY;
    public double posX;
    public double prevPosZ;
    public double prevPosY;
    public double prevPosX;
    public net.minecraft.world.World world;
    public double motionZ;
    public net.minecraft.util.math.AxisAlignedBB getEntityBoundingBox() { return null; }
    public java.util.List<net.minecraft.entity.Entity> getPassengers() { return null; }
    public net.minecraft.nbt.NBTTagCompound writeToNBT(net.minecraft.nbt.NBTTagCompound a0) { return null; }
    public void readFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public boolean isSneaking() { return false; }
    public void setPosition(double a0, double a1, double a2) { }
    public <T> T getCapability(net.minecraftforge.common.capabilities.Capability<T> a0, net.minecraft.util.EnumFacing a1) { return null; }
    public float getEyeHeight() { return 0; }
    public double motionY;
    public boolean velocityChanged;
    public double getDistance(double a0, double a1, double a2) { return 0; }
    public boolean isImmuneToExplosions() { return false; }
    public boolean attackEntityFrom(net.minecraft.util.DamageSource a0, float a1) { return false; }
    public float getExplosionResistance(net.minecraft.world.Explosion a0, net.minecraft.world.World a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3) { return 0; }
    public boolean canExplosionDestroyBlock(net.minecraft.world.Explosion a0, net.minecraft.world.World a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3, float a4) { return false; }
    public double lastTickPosX;
    public double lastTickPosY;
    public double lastTickPosZ;
    public double getDistanceSq(double a0, double a1, double a2) { return 0; }
    public int ticksExisted;
    public void sendMessage(net.minecraft.util.text.ITextComponent a0) { }
    public int getEntityId() { return 0; }
    public double getDistanceSqToCenter(net.minecraft.util.math.BlockPos a0) { return 0; }
    public java.lang.String getName() { return null; }
    public void setDead() { }
    public float prevRotationPitch;
    public net.minecraft.network.datasync.EntityDataManager dataManager;
    public void entityInit() { }
    public java.util.UUID getUniqueID() { return null; }
    public net.minecraft.nbt.NBTTagCompound getEntityData() { return null; }
}
