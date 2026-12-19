package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pulsar tints every particle vertex with the coloured light of its chunk, found in a map keyed by chunk position.
 * Those keys hash as x ^ z, so neighbouring chunks collide and every lookup searched a tree bucket: 5% of the client
 * thread over an ocean full of underwater particles. A small per-thread cache answers repeated chunks. It is emptied
 * every 50 ms, so new light shows up at once to the eye.
 */
@Mixin(targets = "com.sumirelabs.pulsar.rgb.RgbClient", remap = false)
public abstract class PulsarViewCacheMixin {

    /** Number of chunks kept; a power of two, 2^6. */
    private static final int SIZE = 64;
    /** Nanoseconds between two clean-ups. */
    private static final long LIFETIME = 50_000_000L;
    /** Where the time of the last clean-up is kept in the cache array. */
    private static final int STARTED = SIZE * 2;
    /** Spreads neighbouring chunk keys over the slots (the golden ratio as a 64-bit fraction). */
    private static final long HASH = 0x9E3779B97F4A7C15L;
    /** key, value, key, value, ..., time of the last clean-up */
    private static final ThreadLocal<Object[]> P2R_CACHE = ThreadLocal.withInitial(() -> new Object[SIZE * 2 + 1]);

    @Redirect(method = "tintAbgr", at = @At(value = "INVOKE",
            target = "Ljava/util/concurrent/ConcurrentHashMap;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object p2rcompat$cachedView(ConcurrentHashMap<?, ?> views, Object key) {
        Object[] cache = P2R_CACHE.get();
        long now = System.nanoTime();
        Long started = (Long) cache[STARTED];
        if (started == null || now - started > LIFETIME) {
            Arrays.fill(cache, null);
            cache[STARTED] = now;
        }
        long chunk = (Long) key;
        int slot = (int) (chunk * HASH >>> 58) & (SIZE - 1);   // the top 6 bits
        if (key.equals(cache[slot * 2])) {
            return cache[slot * 2 + 1];
        }
        Object view = views.get(key);
        cache[slot * 2] = key;
        cache[slot * 2 + 1] = view;
        return view;
    }
}
