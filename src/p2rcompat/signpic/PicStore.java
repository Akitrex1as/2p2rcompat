package p2rcompat.signpic;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import com.kamesuta.mc.signpic.Log;
import com.kamesuta.mc.signpic.gui.GuiMain;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Client side of the 2P2R picture store (a small web server next to the game server, port 25580). SignPicture's own services (goo.gl,
 * bit.ly, Gyazo and Imgur with built-in keys) are all dead, so links and uploaded files go here instead.
 */
public final class PicStore {

    private static final String DEFAULT_HOST = "46.172.141.160";
    private static final int PORT = 25580;
    public static final int MAX_UPLOAD = 16 * 1024 * 1024;

    private PicStore() {
    }

    /**
     * Sends a request on a background thread; on the game thread puts the short link into the SignPicture editor,
     * tells the player, and calls onDone with the link (null when it failed).
     */
    public static void send(String waitText, String okText, String path, String contentType, Body body, Consumer<String> onDone) {
        Log.notice(waitText);
        Thread thread = new Thread(() -> {
            String link = null;
            String error;
            try {
                byte[] data = body.get();
                HttpURLConnection c = (HttpURLConnection) new URL("http://" + host() + ":" + PORT + path).openConnection();
                c.setConnectTimeout(5000);
                c.setReadTimeout(90000);
                c.setDoOutput(true);
                c.setRequestMethod("POST");
                c.setRequestProperty("Content-Type", contentType);
                c.setFixedLengthStreamingMode(data.length);
                try (OutputStream out = c.getOutputStream()) {
                    out.write(data);
                }
                int code = c.getResponseCode();
                String text = read(code < 400 ? c.getInputStream() : c.getErrorStream()).trim();
                if (code == 200 && !text.isEmpty()) {
                    link = text;
                    error = null;
                } else {
                    error = text.isEmpty() ? "код " + code : text;
                }
            } catch (TooBig e) {
                error = "файл завеликий (більше 16 МБ)";
            } catch (Exception e) {
                error = "сервер картинок недоступний (" + e.getClass().getSimpleName() + ")";
            }
            final String result = link;
            final String problem = error;
            Minecraft.func_71410_x().func_152344_a(() -> {
                if (result != null) {
                    GuiMain.setContentId(result);
                    Log.notice(okText + result);
                } else {
                    Log.notice("Не вдалося: " + problem);
                }
                if (onDone != null) {
                    onDone.accept(result);
                }
            });
        }, "2P2R picture store");
        thread.setDaemon(true);
        thread.start();
    }

    /** Reads the whole stream, at most MAX_UPLOAD bytes. */
    public static byte[] readAll(InputStream in) throws java.io.IOException {
        try (InputStream stream = in) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] b = new byte[65536];
            int n;
            while ((n = stream.read(b)) > 0) {
                buf.write(b, 0, n);
                if (buf.size() > MAX_UPLOAD) {
                    throw new TooBig();
                }
            }
            return buf.toByteArray();
        }
    }

    public interface Body {
        byte[] get() throws Exception;
    }

    static final class TooBig extends java.io.IOException {
    }

    private static String host() {
        try {
            ServerData server = Minecraft.func_71410_x().func_147104_D();
            if (server != null && server.field_78845_b != null && !server.field_78845_b.isEmpty()) {
                String ip = server.field_78845_b.trim();
                if (ip.startsWith("[")) {
                    return ip.substring(0, ip.indexOf(']') + 1);
                }
                int colon = ip.indexOf(':');
                return colon > 0 ? ip.substring(0, colon) : ip;
            }
        } catch (Throwable ignored) {
        }
        return DEFAULT_HOST;
    }

    private static String read(InputStream in) throws java.io.IOException {
        if (in == null) {
            return "";
        }
        try (InputStream stream = in) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] b = new byte[4096];
            int n;
            while ((n = stream.read(b)) > 0 && buf.size() < 4096) {
                buf.write(b, 0, n);
            }
            return new String(buf.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
