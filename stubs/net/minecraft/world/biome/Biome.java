package net.minecraft.world.biome;

public abstract class Biome {
    public float getTemperature(net.minecraft.util.math.BlockPos a0) { return 0; }
    public boolean canRain() { return false; }
    public boolean getEnableSnow() { return false; }
}
