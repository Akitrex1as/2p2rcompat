package p2rcompat.missile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDish;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * The radar: a Galacticraft display screen showing the map, with a working space dish within DISH blocks. While a
 * missile flies at a target within RANGE blocks of it, the screen gives a redstone signal (ScreenAlarmMixin) and its map
 * blinks a red mark at the target (ScreenMarkers).
 */
public final class Alarm {

    static final double RANGE = 160.0, DISH = 16.0;
    /** The display screen's map mode. */
    private static final int MAP = 1;

    /** Server: screens giving the signal, per world. */
    private static final Map<Integer, Set<BlockPos>> SIGNAL = new HashMap<>();
    /** Client: whether a dish stands near a screen, {valid until, 1 or 0}, rechecked every two seconds. */
    private static final Map<BlockPos, long[]> DISH_SEEN = new HashMap<>();

    private Alarm() {
    }

    /** For ScreenAlarmMixin: does the screen at pos give the signal. */
    public static boolean signal(IBlockAccess access, BlockPos pos) {
        if (!(access instanceof World) || ((World) access).isRemote) return false;
        Set<BlockPos> set = SIGNAL.get(((World) access).provider.getDimension());
        return set != null && set.contains(pos);
    }

    static boolean sounding(World world) {
        return SIGNAL.containsKey(world.provider.getDimension());
    }

    /** Server, every half second while needed (Threats.Handler): which screens give the signal now. */
    static void update(World world) {
        int dim = world.provider.getDimension();
        Set<BlockPos> now = new HashSet<>();
        List<Threats.Threat> here = new ArrayList<>();
        for (Threats.Threat t : Threats.ACTIVE.values()) if (t.dim == dim) here.add(t);
        if (!here.isEmpty()) {
            List<BlockPos> dishes = new ArrayList<>();
            List<BlockPos> screens = new ArrayList<>();
            for (TileEntity te : world.loadedTileEntityList) {
                if (te instanceof TileEntityDish && !((TileEntityDish) te).disabled) dishes.add(te.getPos());
                if (te instanceof TileEntityScreen && ((TileEntityScreen) te).imageType == MAP) screens.add(te.getPos());
            }
            for (BlockPos screen : screens) {
                if (dishNear(dishes, screen) && targetNear(here, screen)) now.add(screen);
            }
        }
        Set<BlockPos> before = SIGNAL.getOrDefault(dim, new HashSet<>());
        if (now.equals(before)) return;
        if (now.isEmpty()) SIGNAL.remove(dim);
        else SIGNAL.put(dim, now);
        System.out.println("[2P2Rcompat] Тривога у світі " + dim + ": "
                + (now.isEmpty() ? "знята" : "сигнал подають " + now.size() + " екран(ів), перший " + now.iterator().next()));
        // let redstone around the screens see the change
        Set<BlockPos> touched = new HashSet<>(before);
        touched.addAll(now);
        for (BlockPos p : touched) {
            if (world.isBlockLoaded(p)) world.notifyNeighborsOfStateChange(p, world.getBlockState(p).getBlock(), false);
        }
    }

    private static boolean dishNear(List<BlockPos> dishes, BlockPos screen) {
        for (BlockPos d : dishes) if (d.distanceSq(screen) <= DISH * DISH) return true;
        return false;
    }

    private static boolean targetNear(List<Threats.Threat> threats, BlockPos screen) {
        for (Threats.Threat t : threats) {
            double dx = screen.getX() - t.x, dz = screen.getZ() - t.z;
            if (dx * dx + dz * dz <= RANGE * RANGE) return true;
        }
        return false;
    }

    /** Client, for the screen map (ScreenMarkers): is this screen a radar. */
    public static boolean radarScreen(World world, BlockPos screen) {
        long now = System.currentTimeMillis();
        long[] seen = DISH_SEEN.get(screen);
        if (seen != null && seen[0] > now) return seen[1] != 0;
        boolean dish = false;
        for (TileEntity te : world.loadedTileEntityList) {
            if (te instanceof TileEntityDish && te.getPos().distanceSq(screen) <= DISH * DISH) {
                dish = true;
                break;
            }
        }
        if (DISH_SEEN.size() > 64) DISH_SEEN.clear();
        DISH_SEEN.put(screen, new long[] {now + 2000L, dish ? 1 : 0});
        return dish;
    }
}
