package p2rcompat;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.orecruncher.dsurround.client.handlers.fog.FogResult;

/**
 * Fog in falling snow (user request, 2026-12-07): Dynamic Surroundings thins the view in rain by its intensity, which
 * in a snowstorm still left the land clear far away. Where snow falls around the player, the view closes in: to about
 * 64 blocks in a snowfall, to about 14 in a snowstorm (falling snow while it thunders). Indoors and underground, where
 * the sky is not seen, less; it fades in and out with the weather and over biome edges.
 */
public final class SnowFog {

    private static final float SNOWFALL_END = 64F;
    private static final float STORM_END = 14F;
    private static long lastKey = Long.MIN_VALUE;
    private static float lastShare;

    private SnowFog() {
    }

    /** DS's combined fog distances for this frame: closer in falling snow. */
    public static void apply(FogResult fog, float far) {
        Minecraft mc = Minecraft.func_71410_x();
        World world = mc.field_71441_e;
        Entity eye = mc.func_175606_aa();
        if (world == null || eye == null) {
            return;
        }
        float rain = world.func_72867_j(1F);
        if (rain <= 0.01F) {
            return;
        }
        BlockPos pos = new BlockPos((int) Math.floor(eye.field_70165_t),
                (int) Math.floor(eye.field_70163_u + eye.func_70047_e()), (int) Math.floor(eye.field_70161_v));
        float k = rain * snowShare(world, pos) * world.func_175642_b(EnumSkyBlock.SKY, pos) / 15F;
        if (k <= 0.01F) {
            return;
        }
        float storm = world.func_72819_i(1F);
        float target = SNOWFALL_END + (STORM_END - SNOWFALL_END) * storm;
        float end = fog.getEnd(), start = fog.getStart();
        float newEnd = end + (Math.min(end, target) - end) * k;
        float newStart = start + (Math.min(start, target * 0.15F * (1F - storm)) - start) * k;
        if (newStart < newEnd) {
            fog.set(Math.min(start, newStart), Math.min(end, newEnd));
        }
    }

    /** How much of the ground around (5x5 points 4 blocks apart) gets snow rather than rain. */
    private static float snowShare(World world, BlockPos pos) {
        long key = (long) (pos.func_177958_n() >> 2) << 40 ^ (long) (pos.func_177952_p() >> 2) << 16 ^ pos.func_177956_o();
        if (key == lastKey) {
            return lastShare;
        }
        int snow = 0;
        for (int dx = -8; dx <= 8; dx += 4) {
            for (int dz = -8; dz <= 8; dz += 4) {
                BlockPos p = pos.func_177982_a(dx, 0, dz);
                Biome biome = world.func_180494_b(p);
                if ((biome.func_76738_d() || biome.func_76746_c()) && biome.func_180626_a(p) < 0.15F) {
                    snow++;
                }
            }
        }
        lastKey = key;
        lastShare = snow / 25F;
        return lastShare;
    }
}
