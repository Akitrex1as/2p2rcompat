package p2rcompat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * A small sampling profiler for long server ticks. While a tick runs longer than START_MS, a daemon thread looks at
 * the server thread's stack every SAMPLE_MS; when the tick ends after more than REPORT_MS, the log gets its length,
 * the methods it spent most of its samples inside, and its most frequent stacks. Only while Profiling is on; off,
 * the thread looks once a second whether it has been switched on. The server thread's priority is set either way.
 */
public final class LagSampler {

    private static final long START_MS = 100, SAMPLE_MS = 10, REPORT_MS = 250, GAP_MS = 2000;
    /** Frames kept from the top of each sampled stack for the "most frequent stack" part. */
    private static final int DEPTH = 14;

    private static volatile Thread server;
    private static volatile long tickStart;
    private static final Map<String, Integer> stacks = new HashMap<>();
    /** Every method on the stack, counted once per sample: how much of the tick was spent inside it. */
    private static final Map<String, Integer> inside = new HashMap<>();
    /** Its depth from the bottom of the stack, to list callers above callees. */
    private static final Map<String, Integer> depth = new HashMap<>();
    private static int samples;
    private static long lastReport;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void start(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (server != Thread.currentThread()) {
            boolean first = server == null;
            server = Thread.currentThread();
            // chibi (LoliASM, threadPriorityFix) starts the server thread at 3, below normal on Windows, under the client
            // (7) and every thread the client starts, Nothirium's meshing workers included: with the cores busy the
            // world stopped for seconds. In single player the server runs level with the client, alone at normal.
            server.setPriority(net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide().isClient() ? 7 : Thread.NORM_PRIORITY);
            if (first) {
                Thread t = new Thread(LagSampler::loop, "2P2Rcompat lag sampler");
                t.setDaemon(true);
                // it mostly sleeps; high so that it still gets to look when the server thread is starved
                t.setPriority(Thread.MAX_PRIORITY - 1);
                t.start();
            }
        }
        if (!Profiling.on) {
            tickStart = 0L;
            return;
        }
        synchronized (stacks) {
            stacks.clear();
            inside.clear();
            depth.clear();
            samples = 0;
        }
        tickStart = System.nanoTime();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void end(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        long t0 = tickStart;
        tickStart = 0L;
        if (t0 == 0L) return;
        long ms = (System.nanoTime() - t0) / 1_000_000L;
        long now = System.currentTimeMillis();
        if (ms < REPORT_MS || now - lastReport < GAP_MS) return;
        lastReport = now;
        StringBuilder sb = new StringBuilder();
        synchronized (stacks) {
            sb.append("[2P2Rcompat] Довгий тік сервера: ").append(ms).append(" мс, зразків ").append(samples);
            // methods holding at least a fifth of the samples, most first, callers before callees on a tie
            int floor = Math.max(1, samples / 5);
            sb.append("\n  всередині (зразків, метод):");
            inside.entrySet().stream()
                    .filter(e -> e.getValue() >= floor && depth.getOrDefault(e.getKey(), 0) > 6)
                    .sorted((a, b) -> b.getValue().equals(a.getValue())
                            ? Integer.compare(depth.get(a.getKey()), depth.get(b.getKey()))
                            : Integer.compare(b.getValue(), a.getValue()))
                    .limit(40)
                    .forEach(e -> sb.append("\n    ").append(e.getValue()).append(' ').append(e.getKey()));
            stacks.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .limit(2)
                    .forEach(e -> sb.append("\n  найчастіший стек, ").append(e.getValue()).append(" з ").append(samples)
                            .append(':').append(e.getKey()));
        }
        System.out.println(sb);
    }

    private static void loop() {
        while (true) {
            try {
                if (!Profiling.on) {
                    Thread.sleep(1000L);
                    continue;
                }
                Thread.sleep(SAMPLE_MS);
                long t0 = tickStart;
                if (t0 == 0L || (System.nanoTime() - t0) / 1_000_000L < START_MS) continue;
                StackTraceElement[] st = server.getStackTrace();
                if (tickStart != t0) continue;
                StringBuilder key = new StringBuilder();
                Set<String> seen = new HashSet<>();
                synchronized (stacks) {
                    for (int i = 0; i < st.length; i++) {
                        StackTraceElement f = st[i];
                        String m = f.getClassName() + "." + f.getMethodName();
                        if (i < DEPTH) {
                            key.append("\n      ").append(m);
                            if (f.getLineNumber() > 0) key.append(':').append(f.getLineNumber());
                        }
                        if (seen.add(m)) {
                            inside.merge(m, 1, Integer::sum);
                            depth.putIfAbsent(m, st.length - i);
                        }
                    }
                    stacks.merge(key.toString(), 1, Integer::sum);
                    samples++;
                }
            } catch (InterruptedException e) {
                return;
            } catch (Throwable t) {
                // keep sampling
            }
        }
    }
}
