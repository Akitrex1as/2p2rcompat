package p2rcompat;

import net.minecraft.world.biome.Biome;

/** What TerrainBlend needs from a ChunkGeneratorOverworld (implemented by ChunkGenOverworldMixin). */
public interface BlendAccess {
    Biome[] p2r$biomes();
    void p2r$setBiomes(Biome[] biomes);
    void p2r$gen(int x4, int y, int z4);
    double[] p2r$heights();
}
