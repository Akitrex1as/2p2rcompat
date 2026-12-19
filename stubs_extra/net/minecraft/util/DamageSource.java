package net.minecraft.util;

public class DamageSource {
    public static DamageSource FALL;
    public DamageSource(java.lang.String a0) {}
    protected DamageSource() {}
    protected DamageSource setDamageBypassesArmor() { return this; }
    public DamageSource setExplosion() { return this; }
    public static net.minecraft.util.DamageSource causeExplosionDamage(net.minecraft.world.Explosion a0) { return null; }
}
