package p2rcompat.mixin;

import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.BlendAccess;
import p2rcompat.TerrainBlend;

/** Overworld density field: blended with the old (default) terrain near the chunks made before a switch to the
 *  realistic world type (see TerrainBlend). */
@Mixin(targets = {"net.minecraft.world.gen.ChunkGeneratorOverworld"}, remap = false)
public abstract class ChunkGenOverworldMixin implements BlendAccess {
    @Shadow private double[] heightMap;
    @Shadow private World world;
    @Shadow private Biome[] biomesForGeneration;

    @Shadow private void generateHeightmap(int x, int y, int z) { throw new AssertionError(); }

    @Inject(method = {"generateHeightmap"}, at = {@At("RETURN")})
    private void p2rcompat$blend(int x, int y, int z, CallbackInfo ci) {
        TerrainBlend.blend(this, world, x, z, heightMap);
    }

    @Override public Biome[] p2r$biomes() { return biomesForGeneration; }
    @Override public void p2r$setBiomes(Biome[] biomes) { biomesForGeneration = biomes; }
    @Override public void p2r$gen(int x4, int y, int z4) { generateHeightmap(x4, y, z4); }
    @Override public double[] p2r$heights() { return heightMap; }
}
