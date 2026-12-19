package p2rcompat.missile;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Missiles in the air, from launch until they go off or are shot down: the server's list, and every client's copy
 * (the target's world, X and Z) for the radar screens' map. The alarm (Alarm) and laser turrets (Turrets) work from it.
 */
public final class Threats {

    /** A threat nobody ended (its missile was lost some other way) is dropped after three minutes. */
    private static final long MAX_AGE_MS = 3L * 60L * 1000L;

    static final class Threat {
        final int dim, x, z;
        final long since = System.currentTimeMillis();

        Threat(int dim, int x, int z) {
            this.dim = dim;
            this.x = x;
            this.z = z;
        }
    }

    /** Server: by the missile's threat key. */
    static final Map<String, Threat> ACTIVE = new LinkedHashMap<>();
    /** Client: {dim, x, z, ms since launch when the list came} per missile in the air. */
    public static volatile List<int[]> client = new ArrayList<>();
    static volatile long clientReceived;
    /** About how long a missile takes from launch to its target. */
    private static final float FLIGHT_MS = 20_000.0F;

    private Threats() {
    }

    static void add(MinecraftServer server, String key, int dim, int x, int z) {
        ACTIVE.put(key, new Threat(dim, x, z));
        sync(server, null);
    }

    static void remove(MinecraftServer server, String key) {
        if (key != null && !key.isEmpty() && ACTIVE.remove(key) != null) sync(server, null);
    }

    /** Sends the list to one player, or to everyone. */
    private static void sync(MinecraftServer server, EntityPlayerMP only) {
        if (server == null) return;
        MissileNet.ThreatList m = new MissileNet.ThreatList();
        long now = System.currentTimeMillis();
        for (Threat t : ACTIVE.values()) m.list.add(new int[] {t.dim, t.x, t.z, (int) Math.min(now - t.since, Integer.MAX_VALUE)});
        if (only != null) Missiles.net.sendTo(m, only);
        else Missiles.net.sendToAll(m);
    }

    /** Client: how far along its flight a missile is, 0 at launch to 1 at its target. */
    public static float progress(int[] threat) {
        float ms = System.currentTimeMillis() - clientReceived + threat[3];
        return Math.max(0.0F, Math.min(1.0F, ms / FLIGHT_MS));
    }

    private static void expire(MinecraftServer server) {
        long now = System.currentTimeMillis();
        boolean changed = false;
        for (Iterator<Map.Entry<String, Threat>> it = ACTIVE.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, Threat> e = it.next();
            if (now - e.getValue().since <= MAX_AGE_MS) continue;
            it.remove();
            releaseChunks(e.getKey(), e.getValue());
            changed = true;
        }
        if (changed) sync(server, null);
    }

    /** Lets go of the chunks loaded for a missile nobody ended, unless it is still falling there (it ends by itself). */
    private static void releaseChunks(String key, Threat threat) {
        World world = DimensionManager.getWorld(threat.dim);
        if (world != null) {
            for (Entity e : world.field_72996_f) {
                if (e instanceof EntityMissile && key.equals(((EntityMissile) e).threatKey) && !e.field_70128_L) return;
            }
            MissileChunks.release(world, threat.x >> 4, threat.z >> 4, key);
        }
        Defence.release(key);
    }

    public static final class Handler {
        /** Every half second, while something is in the air or an alarm still sounds. */
        @SubscribeEvent
        public void tick(TickEvent.WorldTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.world.field_72995_K) return;
            if (event.world.func_82737_E() % 10L != 0L) return;
            if (ACTIVE.isEmpty() && !Alarm.sounding(event.world)) return;
            if (event.world.field_73011_w.getDimension() == 0) expire(event.world.func_73046_m());
            Alarm.update(event.world);
        }

        /** Nothing of a closed world may stay: in single player the next world starts in the same process. */
        @SubscribeEvent
        public void unload(WorldEvent.Unload event) {
            World world = event.getWorld();
            if (world.field_72995_K) return;
            MissileChunks.forget(world);
            Defence.forget(world);
            if (world.field_73011_w.getDimension() == 0) ACTIVE.clear();
        }

        @SubscribeEvent
        public void login(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.player instanceof EntityPlayerMP) sync(event.player.func_184102_h(), (EntityPlayerMP) event.player);
        }
    }
}
