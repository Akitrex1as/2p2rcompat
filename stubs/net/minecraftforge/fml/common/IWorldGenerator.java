package net.minecraftforge.fml.common;

public interface IWorldGenerator {
    default void generate(java.util.Random a0, int a1, int a2, net.minecraft.world.World a3, net.minecraft.world.gen.IChunkGenerator a4, net.minecraft.world.chunk.IChunkProvider a5) { }
}
