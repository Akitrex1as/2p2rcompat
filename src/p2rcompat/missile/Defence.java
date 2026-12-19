package p2rcompat.missile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDish;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.ForgeChunkManager;

/**
 * A base defends itself with nobody around: from a missile's launch until it ends, the chunks of the laser turrets, radar screens and
 * space dishes near its target are loaded, so the alarm sounds and the turrets fire (in chunks nobody watches, blocks
 * do not tick). Where those machines stand is remembered per world (Sites), noted whenever they are loaded
 * (LaserTurretMissileMixin, DefenceSiteMixins); a remembered spot that no longer holds one is forgotten when loaded.
 * Redstone between a screen and its turret must lie in those chunks too.
 */
public final class Defence {

    public static final byte TURRET = 1, SCREEN = 2, DISH = 3;
    /** Forge lets one ticket force this many chunks. */
    private static final int MAX_CHUNKS = 25;

    /** One ticket per falling missile, by its threat key. */
    private static final Map<String, ForgeChunkManager.Ticket> HELD = new HashMap<>();

    private Defence() {
    }

    /** A defence machine is loaded at pos (server). */
    public static void note(World world, BlockPos pos, byte kind) {
        if (world == null || world.field_72995_K) return;
        Sites.of(world).put(pos, kind);
    }

    /** The same from a machine's tick: once every five seconds is enough. */
    public static void noteTicking(World world, BlockPos pos, byte kind) {
        if (world != null && world.func_82737_E() % 100L == 0L) note(world, pos, kind);
    }

    /** How far from a target a machine of that kind matters. */
    private static double reach(byte kind) {
        if (kind == TURRET) return Turrets.REACH;
        if (kind == SCREEN) return Alarm.RANGE;
        return Alarm.RANGE + Alarm.DISH;
    }

    private static boolean holds(TileEntity tile, byte kind) {
        if (kind == SCREEN) return tile instanceof TileEntityScreen;
        if (kind == DISH) return tile instanceof TileEntityDish;
        return tile != null && tile.getClass().getName().endsWith("TileEntityLaserTurret");
    }

    /**
     * From launch: a turret switched on by the alarm needs 3 s to charge, about as long as the missile falls, so the
     * defence must be loaded before the drop.
     */
    static void holdFor(EntityMissile missile) {
        WorldProvider provider = WorldUtil.getProviderForDimensionServer(missile.targetDim);
        if (provider != null && provider.field_76579_a != null) {
            hold(provider.field_76579_a, missile.threatKey, missile.targetX, missile.targetZ);
        }
    }

    /** Loads the defence around (x, z) for that missile, once. */
    static void hold(World world, String key, int x, int z) {
        if (world.field_72995_K || key.isEmpty() || HELD.containsKey(key)) return;
        Sites sites = Sites.of(world);
        Set<ChunkPos> chunks = new LinkedHashSet<>();
        for (Map.Entry<Long, Byte> site : sites.nearest(x, z)) {
            BlockPos p = BlockPos.func_177969_a(site.getKey());
            double dx = p.func_177958_n() - x, dz = p.func_177952_p() - z, r = reach(site.getValue());
            if (dx * dx + dz * dz > r * r) continue;
            ChunkPos c = new ChunkPos(p);
            if (!chunks.contains(c) && chunks.size() >= MAX_CHUNKS) continue;
            chunks.add(c);
        }
        if (chunks.isEmpty()) return;
        ForgeChunkManager.Ticket ticket = ForgeChunkManager.requestTicket(p2rcompat.P2RCompat.instance, world,
                ForgeChunkManager.Type.NORMAL);
        if (ticket == null) {
            System.out.println("[2P2Rcompat] Оборона: немає квитка на завантаження чанків");
            return;
        }
        ticket.getModData().func_74757_a("defence", true);
        for (ChunkPos c : chunks) {
            ForgeChunkManager.forceChunk(ticket, c);
            world.func_72964_e(c.field_77276_a, c.field_77275_b);
        }
        HELD.put(key, ticket);
        int forgotten = sites.forgetGone(world, chunks);
        System.out.println("[2P2Rcompat] Оборона біля " + x + " " + z + ": завантажено чанків " + chunks.size()
                + (forgotten > 0 ? ", забуто зниклих машин " + forgotten : ""));
    }

    static void release(String key) {
        ForgeChunkManager.Ticket ticket = HELD.remove(key);
        if (ticket != null) ForgeChunkManager.releaseTicket(ticket);
    }

    /** The world has closed (leaving a single player game): a missile saved in it takes its defence again as it falls. */
    static void forget(World world) {
        HELD.values().removeIf(t -> t.world == world);
    }

    /** Where the defence machines of a world stand, saved with the world. */
    public static final class Sites extends WorldSavedData {

        private static final String NAME = "p2r_defence";
        private final Map<Long, Byte> map = new HashMap<>();

        public Sites(String name) {
            super(name);
        }

        static Sites of(World world) {
            Sites sites = (Sites) world.func_175693_T().func_75742_a(Sites.class, NAME);
            if (sites == null) {
                sites = new Sites(NAME);
                world.func_175693_T().func_75745_a(NAME, sites);
            }
            return sites;
        }

        void put(BlockPos pos, byte kind) {
            Byte old = map.put(pos.func_177986_g(), kind);
            if (old == null || old != kind) func_76185_a();
        }

        /** All sites, nearest to (x, z) first, so the closest get chunks if there are too many. */
        List<Map.Entry<Long, Byte>> nearest(int x, int z) {
            List<Map.Entry<Long, Byte>> list = new ArrayList<>(map.entrySet());
            list.sort((a, b) -> Double.compare(dist(a.getKey(), x, z), dist(b.getKey(), x, z)));
            return list;
        }

        private static double dist(long packed, int x, int z) {
            BlockPos p = BlockPos.func_177969_a(packed);
            double dx = p.func_177958_n() - x, dz = p.func_177952_p() - z;
            return dx * dx + dz * dz;
        }

        /** Forgets sites in these (now loaded) chunks that no longer hold their machine; how many. */
        int forgetGone(World world, Set<ChunkPos> loaded) {
            int n = 0;
            for (Iterator<Map.Entry<Long, Byte>> it = map.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<Long, Byte> site = it.next();
                BlockPos p = BlockPos.func_177969_a(site.getKey());
                if (!loaded.contains(new ChunkPos(p)) || holds(world.func_175625_s(p), site.getValue())) continue;
                it.remove();
                n++;
            }
            if (n > 0) func_76185_a();
            return n;
        }

        @Override
        public void func_76184_a(NBTTagCompound nbt) {
            map.clear();
            NBTTagList list = nbt.func_150295_c("sites", 10);
            for (int i = 0; i < list.func_74745_c(); i++) {
                NBTTagCompound site = list.func_150305_b(i);
                map.put(site.func_74763_f("pos"), site.func_74771_c("kind"));
            }
        }

        @Override
        public NBTTagCompound func_189551_b(NBTTagCompound nbt) {
            NBTTagList list = new NBTTagList();
            for (Map.Entry<Long, Byte> e : map.entrySet()) {
                NBTTagCompound site = new NBTTagCompound();
                site.func_74772_a("pos", e.getKey());
                site.func_74774_a("kind", e.getValue());
                list.func_74742_a(site);
            }
            nbt.func_74782_a("sites", list);
            return nbt;
        }
    }
}
