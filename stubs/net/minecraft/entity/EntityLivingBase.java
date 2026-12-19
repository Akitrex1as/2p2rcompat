package net.minecraft.entity;

public abstract class EntityLivingBase extends net.minecraft.entity.Entity {
    public float width;
    public boolean velocityChanged;
    public double posZ;
    public double posX;
    public net.minecraft.world.World world;
    public net.minecraft.entity.ai.attributes.IAttributeInstance getEntityAttribute(net.minecraft.entity.ai.attributes.IAttribute a0) { return null; }
    public boolean isRiding() { return false; }
    public net.minecraft.item.ItemStack getHeldItem(net.minecraft.util.EnumHand a0) { return null; }
    public net.minecraft.item.ItemStack getHeldItemMainhand() { return null; }
    public void addVelocity(double a0, double a1, double a2) { }
    public boolean attackEntityFrom(net.minecraft.util.DamageSource a0, float a1) { return false; }
    public void addPotionEffect(net.minecraft.potion.PotionEffect a0) { }
}
