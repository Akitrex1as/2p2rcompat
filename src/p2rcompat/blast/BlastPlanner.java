package p2rcompat.blast;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.init.Blocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Explosions worked out ahead of time. A lit TNT (vanilla or Fun TNT) burns for up to 4 seconds before it goes off;
 * from the moment it is lit, its blast (BlastPlan) is worked out where it was lit, a few rays per tick, as many as the
 * time left on its fuse needs, plus whatever a couple of milliseconds of spare time per tick allow. When it goes off, the explosion takes
 * the finished list and skips its own ray casting (ExplosionMixin), so a heap of TNT going off costs the server about
 * what its entity part costs, not the rays. Blocks changed on a ray's path in the meantime are seen through
 * ChunkBlockChangeMixin and only the rays they touch are worked out again. A TNT more than DRIFT from its plan when
 * it goes off (thrown by another blast, carried by water) explodes the vanilla way.
 *
 * <p>Also, for every explosion: positions that are air are dropped from the list before blocks are broken (unless the
 * blast sets fire, which lands on such spots), so clients get far smaller packets and far fewer particles; rays stop
 * at chunks nobody has loaded instead of generating them; and a blast that breaks more than DEFER_BLOCKS blocks breaks
 * them as a wave over several ticks (Shockwave), the largest ones (size BIG and up) hitting entities as the wave
 * reaches them.
 */
public final class BlastPlanner {

    public static final BlastPlanner INSTANCE = new BlastPlanner();

    /** Blasts breaking more blocks than this are spread over ticks (vanilla TNT breaks at most a few hundred). */
    static final int DEFER_BLOCKS = 4096;
    /** Blasts this size and up also hit entities as the wave comes (Fun TNT 64, 128 and the nuke). */
    public static final float BIG = 16.0F;
    /** Most blocks the waves break per tick, all together, and the most time they may take (ns). */
    private static final int WAVE_BLOCKS_PER_TICK = 20000;
    private static final long WAVE_NS = 15_000_000L;
    /** Spare time per tick for working ahead (ns). */
    private static final long SPARE_NS = 2_000_000L;
    /** Most time per tick for what the fuses need, all lit TNT together (ns). */
    private static final long PLAN_NS = 8_000_000L;
    /**
     * How far (blocks, on any axis) a lit TNT may be from where its plan was made and still use it. A lit TNT hops
     * and lands about where it was lit; a crater off by half a block cannot be told from the real one (every ray has a
     * random power anyway). Further than that the plan is redone where the TNT has come to rest, or, if it is still
     * moving when it goes off, the blast is worked out the vanilla way.
     */
    private static final double DRIFT = 0.5;

    static boolean active;
    private static Thread serverThread;
    /** For the log: TNT blasts that used their plan, TNT blasts that had none ready, waves started; since last line. */
    private static int statPlanned, statVanilla, statOnTheSpot, statWaves, statBlocks;
    /** Time (ns) since the last line: working ahead, the explosions themselves (doExplosionA + B), the waves. */
    private static long nsPlan, nsBlast, nsBlastMax, nsWaves, nsWavesMax;
    private static long lastLog;
    /** Whole server ticks (START to END of this handler), for telling our part of a lag from the rest. */
    private static long tickStart, nsTickMax;
    private static int slowTicks;
    /** Stop-the-world garbage collection, all threads together (the client's too in single player), in ms. */
    private static long gcLast = -1, gcMs, gcMaxMs;
    private static java.util.List<java.lang.management.GarbageCollectorMXBean> gcBeans;

    /** Reach (blocks) of the last blast that broke terrain, set as it breaks; the missile sizes its fallout by it. */
    public static float lastRadius;

    /** Total pause time of the collectors so far; concurrent collector threads (which do not stop the game) left out. */
    private static long gcPauseMs() {
        if (gcBeans == null) {
            gcBeans = new ArrayList<>();
            for (java.lang.management.GarbageCollectorMXBean b : java.lang.management.ManagementFactory.getGarbageCollectorMXBeans()) {
                if (!b.getName().contains("Concurrent")) gcBeans.add(b);
            }
        }
        long t = 0;
        for (int i = 0; i < gcBeans.size(); i++) t += Math.max(0, gcBeans.get(i).getCollectionTime());
        return t;
    }

    private final Map<Entity, Fused> fused = new IdentityHashMap<>();
    private final Map<World, Long2ObjectOpenHashMap<List<BlastPlan>>> index = new IdentityHashMap<>();
    private final List<Shockwave> waves = new ArrayList<>();

    private static final String FUN_TNT = "naturix.funtnt.blocks.TNTEntities.NewTNT";
    private static Field funStrength;
    private static Method funFuse;

    private BlastPlanner() {
    }

    /** Some lit TNT is being planned for: block changes matter. */
    public static boolean isActive() {
        return active;
    }

    /** A lit explosive and its plan, once it lies still. */
    private static final class Fused {
        final Entity entity;
        final float size;
        double lx, ly, lz;
        BlastPlan plan;

        Fused(Entity entity, float size) {
            this.entity = entity;
            this.size = size;
            lx = entity.field_70165_t;
            ly = entity.field_70163_u;
            lz = entity.field_70161_v;
        }
    }

    // ------------------------------------------------------------------ events

    @SubscribeEvent
    public void join(EntityJoinWorldEvent event) {
        World world = event.getWorld();
        if (world.field_72995_K) return;
        Entity e = event.getEntity();
        float size = sizeOf(e);
        if (size > 0.0F && !fused.containsKey(e)) {
            fused.put(e, new Fused(e, size));
        }
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        World world = event.getWorld();
        fused.values().removeIf(f -> f.entity.field_70170_p == world);
        index.remove(world);
        waves.removeIf(w -> w.world == world);
        skyQueue.removeIf(c -> c.func_177412_p() == world);
        active = !fused.isEmpty();
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        boolean profiling = p2rcompat.Profiling.on;
        if (event.phase == TickEvent.Phase.START) {
            tickStart = profiling ? System.nanoTime() : 0L;
            return;
        }
        serverThread = Thread.currentThread();
        if (profiling) measureTick();
        else {
            gcLast = -1;
            resetStats(); // so the first report after switching on covers only time with profiling on
        }
        long t0 = System.nanoTime();
        runWaves();
        long tw = System.nanoTime() - t0;
        nsWaves += tw;
        nsWavesMax = Math.max(nsWavesMax, tw);
        if (profiling && (statPlanned + statVanilla + statOnTheSpot + statWaves > 0 || nsBlast > 0 || nsWaves > 1_000_000L) && t0 - lastLog > 5_000_000_000L) {
            lastLog = t0;
            System.out.println("[2P2Rcompat] Вибухи TNT: " + statPlanned + " з готовим розрахунком, " + statOnTheSpot
                    + " великих розраховано на місці, " + statVanilla + " малих без розрахунку (відлетіли); хвиль руйнування: " + statWaves + " (" + statBlocks + " блоків)"
                    + "; час, мс: розрахунок наперед " + nsPlan / 1_000_000 + ", самі вибухи " + nsBlast / 1_000_000
                    + " (найдовший " + nsBlastMax / 1_000_000 + "), хвилі " + nsWaves / 1_000_000
                    + " (найбільше за тік " + nsWavesMax / 1_000_000 + "); тік сервера: найдовший " + nsTickMax / 1_000_000
                    + ", довших за 50 мс " + slowTicks + "; паузи збирача сміття (уся гра) " + gcMs + " мс, найбільше між тіками "
                    + gcMaxMs + "; пам'ять " + (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 1048576
                    + " / " + Runtime.getRuntime().maxMemory() / 1048576 + " МБ");
            resetStats();
        }
        long tp = System.nanoTime();
        try {
            plan(tp);
        } finally {
            nsPlan += System.nanoTime() - tp;
        }
    }

    private static void resetStats() {
        statPlanned = statVanilla = statOnTheSpot = statWaves = statBlocks = 0;
        nsPlan = nsBlast = nsBlastMax = nsWaves = nsWavesMax = nsTickMax = 0;
        slowTicks = 0;
        gcMs = gcMaxMs = 0;
    }

    /** Profiling: the tick's length and the garbage collector's pauses since the last tick, for the report. */
    private static void measureTick() {
        if (tickStart != 0L) {
            long d = System.nanoTime() - tickStart;
            nsTickMax = Math.max(nsTickMax, d);
            if (d > 50_000_000L) slowTicks++;
        }
        long gc = gcPauseMs();
        if (gcLast >= 0) {
            long d = gc - gcLast;
            gcMs += d;
            gcMaxMs = Math.max(gcMaxMs, d);
        }
        gcLast = gc;
    }

    /** Time from the start of Explosion.doExplosionA to the end of doExplosionB, for the timing in the log. */
    public static void blastTime(long ns, ExplosionAccess ex) {
        nsBlast += ns;
        nsBlastMax = Math.max(nsBlastMax, ns);
        if (ns > 100_000_000L && p2rcompat.Profiling.on) {
            Entity e = ex.p2rcompat$exploder();
            System.out.println("[2P2Rcompat] Довгий вибух: " + ns / 1_000_000 + " мс, сила " + ex.p2rcompat$size() + ", від "
                    + (e == null ? "нічого (блок чи мод)" : e.getClass().getName()) + ", у точці "
                    + (int) Math.floor(ex.p2rcompat$x()) + " " + (int) Math.floor(ex.p2rcompat$y()) + " " + (int) Math.floor(ex.p2rcompat$z()));
        }
    }

    private void plan(long t0) {
        if (fused.isEmpty()) {
            active = false;
            return;
        }
        List<Fused> order = new ArrayList<>(fused.size());
        for (Iterator<Fused> it = fused.values().iterator(); it.hasNext(); ) {
            Fused f = it.next();
            Entity e = f.entity;
            if (e.field_70128_L) {
                if (f.plan != null) unindex(f.plan);
                it.remove();
                continue;
            }
            double cx = e.field_70165_t, cy = e.field_70163_u + e.field_70131_O / 16.0F, cz = e.field_70161_v;
            double moved = Math.abs(e.field_70165_t - f.lx) + Math.abs(e.field_70163_u - f.ly) + Math.abs(e.field_70161_v - f.lz);
            f.lx = e.field_70165_t;
            f.ly = e.field_70163_u;
            f.lz = e.field_70161_v;
            if (f.plan == null) {
                f.plan = new BlastPlan(e.field_70170_p, e, f.size, cx, cy, cz);
                index(f.plan);
            } else if (moved < 0.01 && far(f.plan, cx, cy, cz)) {
                // came to rest somewhere else: plan again from here
                unindex(f.plan);
                f.plan.moveTo(cx, cy, cz);
                index(f.plan);
            }
            // thrown away from its plan: no point working on it unless it comes back or settles
            if (f.plan != null && !f.plan.complete() && !far(f.plan, cx, cy, cz)) order.add(f);
        }
        active = !fused.isEmpty();
        order.sort((a, b) -> Integer.compare(fuseOf(a.entity), fuseOf(b.entity)));
        // what each fuse needs: the rest spread evenly over the ticks it has left, within PLAN_NS for all of them (a
        // plan not finished when its TNT goes off is finished then, with the same rays)
        for (Fused f : order) {
            if (System.nanoTime() - t0 > PLAN_NS) return;
            int fuse = Math.max(1, fuseOf(f.entity));
            int need = (f.plan.remaining() + fuse - 1) / fuse;
            f.plan.work(need);
        }
        // spare time: get ahead, shortest fuse first
        for (Fused f : order) {
            while (!f.plan.complete()) {
                if (System.nanoTime() - t0 > SPARE_NS) return;
                f.plan.work(32);
            }
        }
    }

    private static boolean far(BlastPlan p, double x, double y, double z) {
        return Math.abs(p.x - x) > DRIFT || Math.abs(p.y - y) > DRIFT || Math.abs(p.z - z) > DRIFT;
    }

    private int waveTurn;

    /** Chunks whose sky light and height map wait to be redone after a wave took blocks out of them, oldest first. */
    private static final java.util.LinkedHashSet<net.minecraft.world.chunk.Chunk> skyQueue = new java.util.LinkedHashSet<>();
    /** Time (ns) per tick for the sky queue, on top of whatever the waves left of WAVE_NS. */
    private static final long SKY_NS = 3_000_000L;

    static void skyLater(java.util.Collection<net.minecraft.world.chunk.Chunk> chunks) {
        skyQueue.addAll(chunks);
    }

    /** Redoes one chunk now if it is waiting. */
    static void skyNow(net.minecraft.world.chunk.Chunk chunk) {
        if (skyQueue.remove(chunk)) {
            chunk.func_76603_b();
            chunk.func_76630_e();
        }
    }

    private static void runSky(long until) {
        for (Iterator<net.minecraft.world.chunk.Chunk> it = skyQueue.iterator(); it.hasNext(); ) {
            if (System.nanoTime() > until) return;
            net.minecraft.world.chunk.Chunk c = it.next();
            it.remove();
            c.func_76603_b();
            c.func_76630_e();
        }
    }

    private void runWaves() {
        if (waves.isEmpty()) {
            if (!skyQueue.isEmpty()) runSky(System.nanoTime() + SKY_NS);
            return;
        }
        long start = System.nanoTime();
        int n = waves.size();
        int each = Math.max(64, WAVE_BLOCKS_PER_TICK / n);
        // each wave gets its share of what is left of the tick's time; with dozens of waves the share gets small, so
        // the order rotates every tick and whoever is left when the time is up goes first next tick
        if (waveTurn >= n) waveTurn = 0;
        List<Shockwave> order = new ArrayList<>(n);
        order.addAll(waves.subList(waveTurn, n));
        order.addAll(waves.subList(0, waveTurn));
        int k = 0;
        for (; k < n; k++) {
            long now = System.nanoTime();
            long left = start + WAVE_NS - now;
            if (left <= 0) break;
            order.get(k).step(each, now + Math.max(200_000L, left / (n - k)));
        }
        waveTurn += Math.max(1, k);
        waves.removeIf(Shockwave::done);
        runSky(Math.max(System.nanoTime(), start + WAVE_NS) + SKY_NS);
    }

    // ------------------------------------------------------------------ explosives

    /** Blast size of an explosive this planner knows, 0 for anything else. */
    private static float sizeOf(Entity e) {
        Class<?> c = e.getClass();
        if (c == EntityTNTPrimed.class) return 4.0F;
        if (FUN_TNT.equals(c.getName())) {
            try {
                if (funStrength == null) {
                    funStrength = c.getDeclaredField("strength");
                    funStrength.setAccessible(true);
                }
                return funStrength.getFloat(e);
            } catch (ReflectiveOperationException ex) {
                return 0.0F;
            }
        }
        return 0.0F;
    }

    private static int fuseOf(Entity e) {
        if (e instanceof EntityTNTPrimed) return ((EntityTNTPrimed) e).func_184536_l();
        try {
            if (funFuse == null) funFuse = e.getClass().getMethod("getFuse");
            return (Integer) funFuse.invoke(e);
        } catch (ReflectiveOperationException ex) {
            return 1;
        }
    }

    // ------------------------------------------------------------------ change tracking

    private void index(BlastPlan p) {
        Long2ObjectOpenHashMap<List<BlastPlan>> map = index.computeIfAbsent(p.world, w -> new Long2ObjectOpenHashMap<>());
        int x0 = (int) Math.floor(p.x - p.maxReach) >> 4, x1 = (int) Math.floor(p.x + p.maxReach) >> 4;
        int z0 = (int) Math.floor(p.z - p.maxReach) >> 4, z1 = (int) Math.floor(p.z + p.maxReach) >> 4;
        long[] cols = new long[(x1 - x0 + 1) * (z1 - z0 + 1)];
        int n = 0;
        for (int cx = x0; cx <= x1; cx++) {
            for (int cz = z0; cz <= z1; cz++) {
                long key = ChunkPos.func_77272_a(cx, cz);
                List<BlastPlan> l = map.get(key);
                if (l == null) map.put(key, l = new ArrayList<>(2));
                l.add(p);
                cols[n++] = key;
            }
        }
        p.columns = cols;
        active = true;
    }

    private void unindex(BlastPlan p) {
        Long2ObjectOpenHashMap<List<BlastPlan>> map = index.get(p.world);
        if (map == null) return;
        for (long key : p.columns) {
            List<BlastPlan> l = map.get(key);
            if (l != null) {
                l.remove(p);
                if (l.isEmpty()) map.remove(key);
            }
        }
        p.columns = new long[0];
    }

    /** A block changed (ChunkBlockChangeMixin): plans whose rays may pass it take note. */
    public static void onChange(World world, BlockPos pos, IBlockState before, IBlockState after) {
        if (Thread.currentThread() != serverThread) return;
        if (before != null && after != null && before.func_177230_c() == after.func_177230_c()) return;
        Long2ObjectOpenHashMap<List<BlastPlan>> map = INSTANCE.index.get(world);
        if (map == null) return;
        List<BlastPlan> l = map.get(ChunkPos.func_77272_a(pos.func_177958_n() >> 4, pos.func_177952_p() >> 4));
        if (l == null) return;
        for (int i = 0, n = l.size(); i < n; i++) {
            BlastPlan p = l.get(i);
            if (p.contains(pos)) p.changed(pos);
        }
    }

    // ------------------------------------------------------------------ the explosion itself

    /** Explosion.doExplosionA is starting: hands it the finished list if there is one; true if it did. */
    public static boolean prefill(ExplosionAccess ex) {
        World world = ex.p2rcompat$world();
        if (world.field_72995_K) return false;
        Entity e = ex.p2rcompat$exploder();
        Fused f = e == null ? null : INSTANCE.fused.remove(e);
        BlastPlan p = f == null ? null : f.plan;
        if (p != null) {
            INSTANCE.unindex(p);
            if (p.world != world || p.size != ex.p2rcompat$size() || far(p, ex.p2rcompat$x(), ex.p2rcompat$y(), ex.p2rcompat$z())) {
                p = null;
            }
        }
        if (p != null) {
            statPlanned++;
            p.finish();
        } else {
            if (f != null) statVanilla++;
            // fire lands on the air spots of vanilla's list, which the planner's list leaves out
            if (ex.p2rcompat$size() < ON_THE_SPOT || ex.p2rcompat$causesFire()) return false;
            // no plan ready (a TNT thrown or falling, a blast from something else): work it out now with the
            // planner's rays, which skip empty sections and never load a chunk; vanilla's rays store every air block
            // they pass and ask fluidlogged_api about blocks in unloaded chunks, which loads those from disk
            p = new BlastPlan(world, e, ex.p2rcompat$size(), ex.p2rcompat$x(), ex.p2rcompat$y(), ex.p2rcompat$z());
            p.finish();
            statOnTheSpot++;
        }
        List<BlockPos> list = ex.p2rcompat$blocks();
        for (LongIterator it = p.blocks().iterator(); it.hasNext(); ) {
            list.add(BlockPos.func_177969_a(it.nextLong()));
        }
        return true;
    }

    /** Explosions this size and up without a plan are worked out on the spot by the planner's rays. */
    static final float ON_THE_SPOT = 8.0F;

    /** In doExplosionA's rays: a chunk nobody has loaded stops the ray like bedrock instead of being generated. */
    public static IBlockState rayBlock(World world, BlockPos pos) {
        int y = pos.func_177956_o();
        if (!world.field_72995_K && y >= 0 && y < 256
                && world.func_72863_F().func_186026_b(pos.func_177958_n() >> 4, pos.func_177952_p() >> 4) == null) {
            return Blocks.field_150357_h.func_176223_P();
        }
        return world.func_180495_p(pos);
    }

    /** Explosion.doExplosionB is starting on the server: drops air from the list, hands large blasts to a wave. */
    public static void beforeBreaking(ExplosionAccess ex) {
        World world = ex.p2rcompat$world();
        if (world.field_72995_K) return;
        List<BlockPos> list = ex.p2rcompat$blocks();
        List<Entity> later = ex.p2rcompat$deferredEntities();
        if (!ex.p2rcompat$damagesTerrain()) {
            if (later != null) INSTANCE.waves.add(new Shockwave(ex, new ArrayList<>(), later, 1.0F));
            return;
        }
        list.removeIf(new UnloadedOrAir(world, !ex.p2rcompat$causesFire()));
        lastRadius = 0.0F;
        boolean fx = ex.p2rcompat$size() >= BlastFxNet.FX_MIN;
        if (list.size() > DEFER_BLOCKS || later != null) {
            statWaves++;
            statBlocks += list.size();
            Shockwave wave = new Shockwave(ex, list, later, dropNumerator());
            INSTANCE.waves.add(wave);
            list.clear();
            lastRadius = wave.radius;
            if (fx) wave.fxId = BlastFxNet.start(world, wave.x, wave.y, wave.z, wave.size, wave.radius, true);
        } else if (fx) {
            double x = ex.p2rcompat$x(), y = ex.p2rcompat$y(), z = ex.p2rcompat$z(), far = 0.0;
            for (BlockPos p : list) {
                double dx = p.func_177958_n() + 0.5 - x, dy = p.func_177956_o() + 0.5 - y, dz = p.func_177952_p() + 0.5 - z;
                far = Math.max(far, dx * dx + dy * dy + dz * dz);
            }
            lastRadius = (float) Math.sqrt(far);
            BlastFxNet.start(world, x, y, z, ex.p2rcompat$size(), lastRadius, false);
        }
    }

    /**
     * Drops what the blast cannot or need not break: positions in chunks unloaded since the plan was made (looking them
     * up would load them from disk, as the rays do not), and air unless the blast sets fire (fire lands on air). Reads
     * the chunk directly, keeping the last one, as the list comes ray by ray.
     */
    private static final class UnloadedOrAir implements java.util.function.Predicate<BlockPos> {
        private final World world;
        private final boolean air;
        private net.minecraft.world.chunk.Chunk chunk;
        private int cx = Integer.MIN_VALUE, cz = Integer.MIN_VALUE;

        UnloadedOrAir(World world, boolean air) {
            this.world = world;
            this.air = air;
        }

        @Override
        public boolean test(BlockPos pos) {
            int x = pos.func_177958_n() >> 4, z = pos.func_177952_p() >> 4;
            if (x != cx || z != cz || chunk == null) {
                cx = x;
                cz = z;
                chunk = world.func_72863_F().func_186026_b(x, z);
            }
            if (chunk == null) return true;
            return air && chunk.func_177435_g(pos).func_185904_a() == Material.field_151579_a;
        }
    }

    private static Field utBlocks, utDrop;
    private static boolean utChecked;

    /** Universal Tweaks changes the drop chance of exploded blocks (1 / size by default); the wave uses the same. */
    private static float dropNumerator() {
        try {
            if (!utChecked) {
                utChecked = true;
                Class<?> c = Class.forName("mod.acgaming.universaltweaks.config.UTConfigTweaks");
                utBlocks = c.getField("BLOCKS");
                utDrop = utBlocks.getType().getField("utExplosionDropChance");
            }
            if (utDrop != null) return (float) utDrop.getDouble(utBlocks.get(null));
        } catch (Throwable t) {
            utDrop = null;
        }
        return 1.0F;
    }
}
