package p2rcompat;

import java.util.HashSet;
import java.util.Set;

/**
 * Sections touched by the player's own block changes, rebuilt at once on the next frame (at most a few per frame).
 * Marks come from the client thread, which is also Nothirium's render thread.
 */
public final class NothiriumUrgent {
    private static final int BUDGET = 8;
    private static Set<Long> next = new HashSet<>();
    private static Set<Long> now = new HashSet<>();
    private static Thread thread;
    private static int budget;

    private NothiriumUrgent() {
    }

    private static long key(int sx, int sy, int sz) {
        return ((long) sx & 0x3FFFFFL) << 42 | ((long) sy & 0xFFFFFL) << 22 | ((long) sz & 0x3FFFFFL);
    }

    public static void mark(int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    next.add(key((x + dx) >> 4, (y + dy) >> 4, (z + dz) >> 4));
                }
            }
        }
    }

    public static void frame() {
        Set<Long> s = now;
        s.clear();
        now = next;
        next = s;
        thread = Thread.currentThread();
        budget = BUDGET;
    }

    public static boolean take(int sx, int sy, int sz) {
        if (Thread.currentThread() != thread || budget <= 0 || now.isEmpty() || !now.remove(key(sx, sy, sz))) {
            return false;
        }
        budget--;
        return true;
    }
}
