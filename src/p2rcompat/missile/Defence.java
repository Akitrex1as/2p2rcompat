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
        if (world == null || world.isRemote) return;
        Sites.of(world).put(pos, kind);
    }

    /** The same from a machine's tick: once every five seconds is enough. */
    public static void noteTicking(World world, BlockPos pos, byte kind) {
        if (world != null && world.getTotalWorldTime() % 100L == 0L) note(world, pos, kind);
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
        if (provider != null && provider.world != null) {
            hold(provider.world, missile.threatKey, missile.targetX, missile.targetZ);
        }
    }

    /** Loads the defence around (x, z) for that missile, once. */
    static void hold(World world, String key, int x, int z) {
        if (world.isRemote || key.isEmpty() || HELD.containsKey(key)) return;
        Sites sites = Sites.of(world);
        Set<ChunkPos> chunks = new LinkedHashSet<>();
        for (Map.Entry<Long, Byte> site : sites.nearest(x, z)) {
            BlockPos p = BlockPos.fromLong(site.getKey());
            double dx = p.getX() - x, dz = p.getZ() - z, r = reach(site.getValue());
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
        ticket.getModData().setBoolean("defence", true);
        for (ChunkPos c : chunks) {
            ForgeChunkManager.forceChunk(ticket, c);
            world.getChunk(c.x, c.z);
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
            Sites sites = (Sites) world.getMapStorage().getOrLoadData(Sites.class, NAME);
            if (sites == null) {
                sites = new Sites(NAME);
                world.getMapStorage().setData(NAME, sites);
            }
            return sites;
        }

        void put(BlockPos pos, byte kind) {
            Byte old = map.put(pos.toLong(), kind);
            if (old == null || old != kind) markDirty();
        }

        /** All sites, nearest to (x, z) first, so the closest get chunks if there are too many. */
        List<Map.Entry<Long, Byte>> nearest(int x, int z) {
            List<Map.Entry<Long, Byte>> list = new ArrayList<>(map.entrySet());
            list.sort((a, b) -> Double.compare(dist(a.getKey(), x, z), dist(b.getKey(), x, z)));
            return list;
        }

        private static double dist(long packed, int x, int z) {
            BlockPos p = BlockPos.fromLong(packed);
            double dx = p.getX() - x, dz = p.getZ() - z;
            return dx * dx + dz * dz;
        }

        /** Forgets sites in these (now loaded) chunks that no longer hold their machine; how many. */
        int forgetGone(World world, Set<ChunkPos> loaded) {
            int n = 0;
            for (Iterator<Map.Entry<Long, Byte>> it = map.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<Long, Byte> site = it.next();
                BlockPos p = BlockPos.fromLong(site.getKey());
                if (!loaded.contains(new ChunkPos(p)) || holds(world.getTileEntity(p), site.getValue())) continue;
                it.remove();
                n++;
            }
            if (n > 0) markDirty();
            return n;
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            map.clear();
            NBTTagList list = nbt.getTagList("sites", 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound site = list.getCompoundTagAt(i);
                map.put(site.getLong("pos"), site.getByte("kind"));
            }
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
            NBTTagList list = new NBTTagList();
            for (Map.Entry<Long, Byte> e : map.entrySet()) {
                NBTTagCompound site = new NBTTagCompound();
                site.setLong("pos", e.getKey());
                site.setByte("kind", e.getValue());
                list.appendTag(site);
            }
            nbt.setTag("sites", list);
            return nbt;
        }
    }
}
