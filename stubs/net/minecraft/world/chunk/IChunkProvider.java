package net.minecraft.world.chunk;

public interface IChunkProvider {
    default net.minecraft.world.chunk.Chunk getLoadedChunk(int a0, int a1) { return null; }
    default boolean isChunkGeneratedAt(int a0, int a1) { return false; }
}
