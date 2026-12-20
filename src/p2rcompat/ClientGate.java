package p2rcompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;

/**
 * Turns away players whose Cleanroom is older than the server wants (owner's request 2026-12-13: everybody moves to
 * the new instance). The client reports "cleanroom@&lt;version&gt;" in the FML handshake mod list; a client without it is
 * not on Cleanroom at all. The player gets a Ukrainian message on the disconnect screen telling how to get the new
 * archive. Minimum version: config/2p2rcompat-clients.properties, key min_cleanroom (default below; "0" turns it off).
 */
public final class ClientGate {
    private static final String DEFAULT_MIN = "0.7.20";
    private final String min;

    private ClientGate(String min) {
        this.min = min;
    }

    public static void init() {
        // Only the dedicated server checks clients. In single player the integrated server would turn away its own
        // player whenever the local Cleanroom is older than the minimum (seen on the 0.7.18 source instance).
        if (net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide().isClient()) return;
        String min = DEFAULT_MIN;
        File f = new File(Loader.instance().getConfigDir(), "2p2rcompat-clients.properties");
        if (f.isFile()) {
            try (InputStreamReader r = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
                Properties p = new Properties();
                p.load(r);
                min = p.getProperty("min_cleanroom", DEFAULT_MIN).trim();
            } catch (Exception e) {
                System.out.println("[2P2Rcompat] " + f.getName() + " unreadable, using " + DEFAULT_MIN + ": " + e);
            }
        }
        if (!min.isEmpty() && !"0".equals(min)) {
            MinecraftForge.EVENT_BUS.register(new ClientGate(min));
            System.out.println("[2P2Rcompat] Clients need Cleanroom " + min + " or newer");
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        try {
            Field conn = EntityPlayerMP.class.getField("field_71135_a");                 // connection
            Object handler = conn.get(player);
            Field nmField = handler.getClass().getField("field_147371_a");              // netManager
            Object nm = nmField.get(handler);
            Class<?> dispatcher = Class.forName("net.minecraftforge.fml.common.network.handshake.NetworkDispatcher");
            Method get = null;
            for (Method m : dispatcher.getMethods()) {
                if (m.getName().equals("get") && m.getParameterCount() == 1) get = m;
            }
            Object nd = get == null ? null : get.invoke(null, nm);
            if (nd == null) return;                                                      // vanilla connection: FML decides
            @SuppressWarnings("unchecked")
            Map<String, String> mods = (Map<String, String>) dispatcher.getMethod("getModList").invoke(nd);
            if (mods == null || mods.isEmpty()) return;
            String have = mods.get("cleanroom");
            if (have != null && compare(have, min) >= 0) return;
            String name = player.getName();
            System.out.println("[2P2Rcompat] " + name + " turned away: Cleanroom " + (have == null ? "none" : have)
                    + ", need " + min);
            String text = "Твоя збірка 2P2R застаріла.\n\n"
                    + "Сервер тепер на Cleanroom " + min + ", а в тебе " + (have == null ? "інший завантажувач" : have) + ".\n\n"
                    + "Закрий гру й запусти її ще раз: збірка оновить Cleanroom сама.\n\n"
                    + "Не допомогло? Напиши боту в Telegram /join і свій нік: він надішле новий 2P2R.zip.\n"
                    + "Імпортуй його в Prism (Додати екземпляр → Імпорт) і заходь із нового інстансу.";
            Method disconnect = handler.getClass().getMethod("func_194028_b", ITextComponent.class);
            disconnect.invoke(handler, new TextComponentString(text));
        } catch (Throwable t) {
            // never lock everybody out because of this check
            System.out.println("[2P2Rcompat] Cleanroom version check failed, letting the player in: " + t);
        }
    }

    /** "0.7.20-alpha" vs "0.7.20": numeric parts only. */
    static int compare(String a, String b) {
        String[] x = a.split("[^0-9]+"), y = b.split("[^0-9]+");
        int ix = x.length > 0 && x[0].isEmpty() ? 1 : 0, iy = y.length > 0 && y[0].isEmpty() ? 1 : 0;
        for (int i = 0; i < 4; i++) {
            int p = i + ix < x.length ? parse(x[i + ix]) : 0, q = i + iy < y.length ? parse(y[i + iy]) : 0;
            if (p != q) return Integer.compare(p, q);
        }
        return 0;
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
