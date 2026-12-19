package p2rcompat;

import java.util.IdentityHashMap;
import java.util.Random;
import java.util.Set;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import p2rcompat.mixin.early.BlockRandomTickAccessor;

/**
 * Ice melts where it is hot. Vanilla ice only melts next to a bright light, never in the sun, so an ice road for boats
 * (about 40 blocks a second) lasted anywhere, the Nether included, where 1:8 made it about 320 blocks a second of
 * Overworld distance. Now every ice-like block (as slippery as ice, 0.9 or more: vanilla ice and packed ice, frosted
 * ice, Galacticraft's dense ice, Miranda ice, ...) melts on its random ticks in hot places:
 * <ul>
 * <li>very hot (the Nether, Galacticraft worlds at thermal level 3 or more, such as Venus): every ice boils away;</li>
 * <li>hot (biomes at temperature 1.0 or more: desert, mesa, savanna; Galacticraft worlds at thermal level 1 to 3):
 * plain ice turns to water, or boils away on a Galacticraft world. Packed ice and the other hard ices (dense ice,
 * Miranda ice) hold there: dense ice melts too slowly to matter, which gives the rare packed ice its use, a boat road
 * through a desert (user, 2026-12-07).</li>
 * </ul>
 * A random tick comes to a block about every 68 seconds. Plain ice melts on half of them where hot and on every one
 * where very hot (about two minutes, one minute); hard ice on a quarter of them where very hot (about five minutes).
 * Cold places keep vanilla's rule (light alone).
 */
public final class IceMelt {

    /** Slipperiness from which a block counts as ice (vanilla ice 0.98, slime 0.8, other blocks 0.6). */
    private static final float ICE_SLIP = 0.9F;
    private static final float HOT_BIOME = 1.0F;
    private static final float HOT_THERMAL = 1.0F;
    private static final float VERY_HOT_THERMAL = 3.0F;

    private static final Set<Block> ICE = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    private static Block ice;
    private static Block water;

    private IceMelt() {
    }

    /** After every mod has registered its blocks: find the ices and make the ones that do not tick randomly do so. */
    public static void loadComplete() {
        ice = Block.getBlockFromName("ice");
        water = Block.getBlockFromName("water");
        StringBuilder names = new StringBuilder();
        for (Block block : ForgeRegistries.BLOCKS.getValuesCollection()) {
            for (IBlockState state : block.getBlockState().getValidStates()) {
                if (slip(block, state, null, null) >= ICE_SLIP) {
                    ICE.add(block);
                    if (!block.getTickRandomly()) {
                        ((BlockRandomTickAccessor) (Object) block).p2rcompat$setRandomTick(true);
                    }
                    names.append(' ').append(block.getRegistryName());
                    break;
                }
            }
        }
        System.out.println("[2P2Rcompat] Ice that melts in the heat:" + names);
    }

    /** From Block.randomTick: true when the block melted (the tick then stops). */
    public static boolean melt(Block block, World world, BlockPos pos, IBlockState state, Random rand) {
        if (!ICE.contains(block) || world.isRemote) {
            return false;
        }
        int heat = heat(world, pos);
        if (heat == 0 || slip(block, state, world, pos) < ICE_SLIP) {
            return false;
        }
        float chance;
        if (block == ice) {
            chance = heat == 2 ? 1.0F : 0.5F;
        } else if (heat == 2) {
            chance = 0.25F;
        } else {
            return false;   // hard ice holds where it is only hot
        }
        if (rand.nextFloat() >= chance) {
            return false;
        }
        WorldProvider provider = world.provider;
        if (heat == 2 || provider.doesWaterVaporize() || provider instanceof IGalacticraftWorldProvider || water == null) {
            world.setBlockToAir(pos);
        } else {
            world.setBlockState(pos, water.getDefaultState());
            world.neighborChanged(pos, water, pos);
        }
        return true;
    }

    /** 0 not hot, 1 hot, 2 very hot. */
    static int heat(World world, BlockPos pos) {
        WorldProvider provider = world.provider;
        if (provider instanceof IGalacticraftWorldProvider) {
            float thermal = ((IGalacticraftWorldProvider) provider).getThermalLevelModifier();
            return thermal >= VERY_HOT_THERMAL ? 2 : thermal >= HOT_THERMAL ? 1 : 0;
        }
        if (provider.doesWaterVaporize()) {
            return 2;   // water boils away: the Nether
        }
        return world.getBiome(pos).getTemperature(pos) >= HOT_BIOME ? 1 : 0;
    }

    private static float slip(Block block, IBlockState state, World world, BlockPos pos) {
        try {
            return block.getSlipperiness(state, world, pos, null);
        } catch (Throwable t) {
            return 0.0F;
        }
    }
}
