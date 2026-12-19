package net.minecraft.world.chunk;

public interface IChunkProvider {
    default boolean func_191062_e(int a0, int a1) { return false; }
    default net.minecraft.world.chunk.Chunk func_186026_b(int a0, int a1) { return null; }
}
