package net.minecraft.entity;

public abstract class Entity implements net.minecraft.command.ICommandSender {
    public boolean onGround;
    public boolean collidedVertically;
    public float rotationPitch;
    public float prevRotationPitch;
    public boolean isDead;
    public float width;
    public float height;
    public boolean velocityChanged;
    public double lastTickPosZ;
    public double lastTickPosY;
    public double lastTickPosX;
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
    public net.minecraft.network.datasync.EntityDataManager dataManager;
    public double motionY;
    public java.util.UUID getUniqueID() { return null; }
    public void sendMessage(net.minecraft.util.text.ITextComponent a0) { }
    public int getEntityId() { return 0; }
    public net.minecraft.util.math.AxisAlignedBB getEntityBoundingBox() { return null; }
    public boolean canExplosionDestroyBlock(net.minecraft.world.Explosion a0, net.minecraft.world.World a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3, float a4) { return false; }
    public double getDistanceSq(net.minecraft.util.math.BlockPos a0) { return 0; }
    public double getDistanceSqToCenter(net.minecraft.util.math.BlockPos a0) { return 0; }
    public boolean isImmuneToExplosions() { return false; }
    public float getExplosionResistance(net.minecraft.world.Explosion a0, net.minecraft.world.World a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3) { return 0; }
    public java.util.List<net.minecraft.entity.Entity> getPassengers() { return null; }
    public boolean processInitialInteract(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.EnumHand a1) { return false; }
    public net.minecraft.nbt.NBTTagCompound writeToNBT(net.minecraft.nbt.NBTTagCompound a0) { return null; }
    public java.lang.String getName() { return null; }
    public double getDistance(double a0, double a1, double a2) { return 0; }
    public void writeEntityToNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public void readFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public float getDistance(net.minecraft.entity.Entity a0) { return 0; }
    public void readEntityFromNBT(net.minecraft.nbt.NBTTagCompound a0) { }
    public float getEyeHeight() { return 0; }
    public double getDistanceSq(net.minecraft.entity.Entity a0) { return 0; }
    public void onUpdate() { }
    public void entityInit() { }
    public double getDistanceSq(double a0, double a1, double a2) { return 0; }
    public boolean isSneaking() { return false; }
    public boolean attackEntityFrom(net.minecraft.util.DamageSource a0, float a1) { return false; }
    public void setDead() { }
    public void setPosition(double a0, double a1, double a2) { }
    public net.minecraft.nbt.NBTTagCompound getEntityData() { return null; }
}
