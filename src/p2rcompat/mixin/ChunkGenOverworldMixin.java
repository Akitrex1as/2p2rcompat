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
 *  realistic world type (see TerrainBlend). generateHeightmap = func_185978_a, heightMap = field_185998_q. */
@Mixin(targets = {"net.minecraft.world.gen.ChunkGeneratorOverworld"}, remap = false)
public abstract class ChunkGenOverworldMixin implements BlendAccess {
    @Shadow private double[] field_185998_q;
    @Shadow private World field_185995_n;
    @Shadow private Biome[] field_185981_C;

    @Shadow private void func_185978_a(int x, int y, int z) { throw new AssertionError(); }

    @Inject(method = {"func_185978_a"}, at = {@At("RETURN")})
    private void p2rcompat$blend(int x, int y, int z, CallbackInfo ci) {
        TerrainBlend.blend(this, field_185995_n, x, z, field_185998_q);
    }

    @Override public Biome[] p2r$biomes() { return field_185981_C; }
    @Override public void p2r$setBiomes(Biome[] biomes) { field_185981_C = biomes; }
    @Override public void p2r$gen(int x4, int y, int z4) { func_185978_a(x4, y, z4); }
    @Override public double[] p2r$heights() { return field_185998_q; }
}
