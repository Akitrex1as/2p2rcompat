package p2rcompat;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import p2rcompat.mixin.early.ChunkProviderServerSaveInvoker;

/**
 * The autosave every 900 ticks writes every changed chunk in one tick: after a big blast (several hundred chunks, about
 * 1.6 ms each to turn into NBT) that tick took 0.6 s. Here that autosave saves the level, the players and the other
 * data as before, but its chunks go to a queue written a few milliseconds per tick (a chunk still changed and still
 * loaded when its turn comes; one unloaded meanwhile was written by the unload). Full saves (pause menu, /save-all,
 * shutdown) stay whole and empty the queue.
 */
public final class AutoSaveSpread {

    public static final AutoSaveSpread INSTANCE = new AutoSaveSpread();
    /** Time per tick for the queued chunks; at least one chunk a tick goes out anyway. */
    private static final long BUDGET_NS = 3_000_000L;

    private static boolean periodic;
    private static final Map<WorldServer, LinkedHashSet<Chunk>> QUEUES = new IdentityHashMap<>();
    private static int written, ticks, queued;
    private static long startedNs;

    private AutoSaveSpread() {
    }

    public static void periodic(MinecraftServer server, boolean silent) {
        periodic = true;
        try {
            server.func_71267_a(silent);
        } finally {
            periodic = false;
        }
    }

    public static boolean saveChunks(WorldServer world, ChunkProviderServer provider, boolean all) {
        if (!periodic || !all) {
            if (all) QUEUES.remove(world);
            return provider.func_186027_a(all);
        }
        LinkedHashSet<Chunk> queue = QUEUES.computeIfAbsent(world, w -> new LinkedHashSet<>());
        if (queued == 0) {
            written = 0;
            ticks = 0;
            startedNs = System.nanoTime();
        }
        for (Chunk chunk : provider.func_189548_a()) {
            if (chunk.func_76601_a(true) && queue.add(chunk)) queued++;
        }
        return true;
    }

    @SubscribeEvent
    public void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || QUEUES.isEmpty()) return;
        long until = System.nanoTime() + BUDGET_NS;
        boolean first = true;
        ticks++;
        for (Iterator<Map.Entry<WorldServer, LinkedHashSet<Chunk>>> worlds = QUEUES.entrySet().iterator(); worlds.hasNext(); ) {
            Map.Entry<WorldServer, LinkedHashSet<Chunk>> e = worlds.next();
            ChunkProviderServer provider = e.getKey().func_72863_F();
            Iterator<Chunk> it = e.getValue().iterator();
            while (it.hasNext() && (first || System.nanoTime() < until)) {
                Chunk chunk = it.next();
                it.remove();
                queued--;
                if (provider.func_186026_b(chunk.field_76635_g, chunk.field_76647_h) != chunk || !chunk.func_76601_a(true)) {
                    continue;
                }
                ((ChunkProviderServerSaveInvoker) provider).p2rcompat$saveChunkData(chunk);
                chunk.func_177427_f(false);
                written++;
                first = false;
            }
            if (e.getValue().isEmpty()) worlds.remove();
        }
        if (QUEUES.isEmpty()) {
            queued = 0;
            if (written >= 100 && Profiling.on) {
                System.out.println("[2P2Rcompat] Автозбереження: " + written + " чанків записано за " + ticks
                        + " тіків (" + (System.nanoTime() - startedNs) / 1_000_000L + " мс), по " + BUDGET_NS / 1_000_000L
                        + " мс за тік");
            }
        }
    }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        World world = event.getWorld();
        LinkedHashSet<Chunk> q = QUEUES.remove(world);
        if (q != null) queued -= q.size();
    }
}
