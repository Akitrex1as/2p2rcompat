package p2rcompat;

import com.sarocesch.sarosskinchanger.network.NetworkHandler;
import com.sarocesch.sarosskinchanger.network.SkinSyncPacket;
import com.sarocesch.sarosskinchanger.util.SkinManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Saro's Skin Changer keeps each player's skin on the server (player NBT and world/skintextures) but only sends it when
 * someone presses "apply". Clients keep skins in memory, so after a restart of the game everyone looked default again.
 * The server now sends the stored skins when a player logs in. The client moves skins of players not in view yet out of
 * Saro's pending map, which nothing on the client ever read, into the map the skins are drawn from.
 */
public final class SaroSkinSync {

    private SaroSkinSync() {
    }

    public static void init(boolean client) {
        if (Loader.isModLoaded("sarosskinchanger")) {
            MinecraftForge.EVENT_BUS.register(client ? new Client() : new Server());
        }
    }

    public static final class Server {
        /** Ticks after login before sending: the client needs its world first. */
        private static final int DELAY = 40;

        /** Player -> the tick to send the skins at. */
        private final Map<UUID, Integer> due = new HashMap<>();
        private int tick;

        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            due.put(event.player.func_110124_au(), tick + DELAY);
        }

        @SubscribeEvent
        public void onTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            tick++;
            if (due.isEmpty()) {
                return;
            }
            MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
            if (server == null) {
                return;
            }
            List<EntityPlayerMP> online = new ArrayList<>(server.func_184103_al().func_181057_v());
            for (Iterator<Map.Entry<UUID, Integer>> it = due.entrySet().iterator(); it.hasNext(); ) {
                Map.Entry<UUID, Integer> entry = it.next();
                if (entry.getValue() > tick) {
                    continue;
                }
                it.remove();
                EntityPlayerMP joined = find(entry.getKey(), online);
                if (joined != null) {
                    exchange(joined, online);
                }
            }
        }

        /** Null when the player has left again. */
        private static EntityPlayerMP find(UUID id, List<EntityPlayerMP> online) {
            for (EntityPlayerMP player : online) {
                if (id.equals(player.func_110124_au())) {
                    return player;
                }
            }
            return null;
        }

        /** Sends the skin of the player who joined to everyone, and everyone's skin to that player. */
        private static void exchange(EntityPlayerMP joined, List<EntityPlayerMP> online) {
            SkinSyncPacket own = packet(joined);
            for (EntityPlayerMP player : online) {
                if (own != null) {
                    NetworkHandler.INSTANCE.sendTo(own, player);
                }
                if (player != joined) {
                    SkinSyncPacket other = packet(player);
                    if (other != null) {
                        NetworkHandler.INSTANCE.sendTo(other, joined);
                    }
                }
            }
        }

        /** The player's stored skin, or null when there is none. */
        private static SkinSyncPacket packet(EntityPlayerMP player) {
            try {
                String name = SkinManager.getPlayerSkin(player);
                if (name == null) {
                    return null;
                }
                File file = SkinManager.getSkinFile(name);
                if (file == null || !file.isFile()) {
                    return null;
                }
                return new SkinSyncPacket(player.func_110124_au(), name, true, Files.readAllBytes(file.toPath()));
            } catch (Exception e) {
                System.out.println("[2P2Rcompat] Could not send the skin of " + player.func_70005_c_() + ": " + e);
                return null;
            }
        }
    }

    public static final class Client {
        /** Ticks between two looks at the pending map. */
        private static final int INTERVAL = 10;

        private Map<UUID, String> pending;
        private boolean failed;
        private int tick;

        @SubscribeEvent
        public void onTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || failed || ++tick % INTERVAL != 0) {
                return;
            }
            try {
                if (pending == null) {
                    pending = pendingSkins();
                }
                if (!pending.isEmpty()) {
                    SkinManager.playerSkins.putAll(pending);
                    pending.clear();
                }
            } catch (Exception e) {
                failed = true;
                System.out.println("[2P2Rcompat] Saro pending skins unavailable: " + e);
            }
        }

        @SuppressWarnings("unchecked")
        private static Map<UUID, String> pendingSkins() throws ReflectiveOperationException {
            Field field = SkinManager.class.getDeclaredField("pendingSkins");
            field.setAccessible(true);
            return (Map<UUID, String>) field.get(null);
        }
    }
}
