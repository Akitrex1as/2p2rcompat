package net.minecraft.util.math;

public class RayTraceResult {
    public net.minecraft.util.math.RayTraceResult.Type typeOfHit;
    public net.minecraft.util.math.BlockPos getBlockPos() { return null; }
    public static enum Type {
        MISS, BLOCK, ENTITY;
    }
}
