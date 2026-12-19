package p2rcompat.missile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;

/**
 * Keeps the target's chunk loaded while a missile falls on it, so the missile keeps moving (and goes off) even where no
 * player is: entities in chunks nobody watches do not tick. One ticket per missile and chunk (so two missiles falling on
 * the same spot do not take it from each other), released when the missile goes off or is lost. Tickets survive a restart (the missile is saved in that chunk); one older than ten minutes is let go then.
 */
public final class MissileChunks implements ForgeChunkManager.LoadingCallback {

    private static final long MAX_AGE = 20 * 60 * 10;
    private static final Map<String, ForgeChunkManager.Ticket> TICKETS = new HashMap<>();

    private static String key(World world, int cx, int cz, String missile) {
        return world.field_73011_w.getDimension() + ":" + cx + ":" + cz + ":" + missile;
    }

    /** missile: its threat key. */
    static void hold(World world, int cx, int cz, String missile) {
        String key = key(world, cx, cz, missile);
        if (!TICKETS.containsKey(key)) {
            ForgeChunkManager.Ticket ticket = ForgeChunkManager.requestTicket(p2rcompat.P2RCompat.instance, world,
                    ForgeChunkManager.Type.NORMAL);
            if (ticket == null) {
                System.out.println("[2P2Rcompat] Ракета: немає квитка на завантаження чанка " + key);
            } else {
                ticket.getModData().func_74768_a("cx", cx);
                ticket.getModData().func_74768_a("cz", cz);
                ticket.getModData().func_74778_a("missile", missile);
                ticket.getModData().func_74772_a("since", world.func_82737_E());
                ForgeChunkManager.forceChunk(ticket, new ChunkPos(cx, cz));
                TICKETS.put(key, ticket);
            }
        }
        world.func_72964_e(cx, cz);
    }

    static void release(World world, int cx, int cz, String missile) {
        ForgeChunkManager.Ticket ticket = TICKETS.remove(key(world, cx, cz, missile));
        if (ticket != null) ForgeChunkManager.releaseTicket(ticket);
    }

    /** The world has closed (leaving a single player game): its tickets are saved with it and come back by ticketsLoaded. */
    static void forget(World world) {
        TICKETS.values().removeIf(t -> t.world == world);
    }

    @Override
    public void ticketsLoaded(List<ForgeChunkManager.Ticket> tickets, World world) {
        for (ForgeChunkManager.Ticket ticket : tickets) {
            // a missile's defence chunks (Defence): it takes them again once it falls
            if (ticket.getModData().func_74767_n("defence")) {
                ForgeChunkManager.releaseTicket(ticket);
                continue;
            }
            int cx = ticket.getModData().func_74762_e("cx"), cz = ticket.getModData().func_74762_e("cz");
            long since = ticket.getModData().func_74763_f("since");
            if (world.func_82737_E() - since > MAX_AGE) {
                ForgeChunkManager.releaseTicket(ticket);
            } else {
                ForgeChunkManager.forceChunk(ticket, new ChunkPos(cx, cz));
                TICKETS.put(key(world, cx, cz, ticket.getModData().func_74779_i("missile")), ticket);
            }
        }
    }
}
