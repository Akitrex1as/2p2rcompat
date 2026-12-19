package p2rcompat.missile;

import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;

/**
 * What a launch takes; every missile balance number is here.
 * <ul>
 * <li>Target: somewhere already explored (its chunk exists). Control also checks that the missile's tier reaches the body.</li>
 * <li>Fuel: the climb and the way (EntityMissile.fuelNeeded), times the warhead's weight (FUEL_WEIGHT).</li>
 * <li>Energy: the mission control station guides each missile (GUIDANCE). Its battery holds STATION_CAPACITY and takes
 *     at most STATION_INPUT a tick (StationBatteryMixin), so how many fly in a row depends on the base's power.</li>
 * </ul>
 * The creative missile skips fuel and energy.
 */
public final class Rules {

    /** The station's battery, gJ, and its charging rate, gJ a tick (Galacticraft's own: 16 000 and 112.5). */
    public static final float STATION_CAPACITY = 500_000.0F, STATION_INPUT = 50.0F;

    /** By warhead level (Warheads.level): TNT, Tier 2, Tier 8, Tier 64, Tier 128, NUKE!. */
    private static final double[] FUEL_WEIGHT = {1.0, 1.25, 1.5, 2.0, 2.5, 3.0};
    private static final float[] GUIDANCE = {20_000.0F, 40_000.0F, 80_000.0F, 160_000.0F, 300_000.0F, 500_000.0F};

    private Rules() {
    }

    /** Null if a missile may be aimed there, else the refusal: a status key and its arguments. */
    static Object[] checkTarget(int dim, int x, int z) {
        WorldProvider provider = WorldUtil.getProviderForDimensionServer(dim);
        if (provider == null || !(provider.field_76579_a instanceof WorldServer)) {
            return new Object[] {"p2rcompat.control.unknown_world"};
        }
        ChunkProviderServer chunks = ((WorldServer) provider.field_76579_a).func_72863_F();
        if (!chunks.func_191062_e(x >> 4, z >> 4)) return new Object[] {"p2rcompat.control.unexplored"};
        return null;
    }

    static double fuelWeight(String warhead) {
        return FUEL_WEIGHT[Warheads.level(warhead)];
    }

    /** Energy the station spends to guide a missile with this warhead, gJ. */
    static float guidance(String warhead) {
        return GUIDANCE[Warheads.level(warhead)];
    }

    /** The station's battery; null if the block at pos has none. */
    static EnergyStorage station(World world, BlockPos pos) {
        TileEntity tile = world.func_175625_s(pos);
        return tile instanceof TileBaseElectricBlock ? ((TileBaseElectricBlock) tile).storage : null;
    }
}
