package net.minecraft.world;

public abstract class WorldProvider {
    public net.minecraft.world.DimensionType getDimensionType() { return null; }
    public net.minecraft.util.math.Vec3d getFogColor(float a0, float a1) { return null; }
    public int getDimension() { return 0; }
    public boolean doesWaterVaporize() { return false; }
    public net.minecraft.world.World world;
}
