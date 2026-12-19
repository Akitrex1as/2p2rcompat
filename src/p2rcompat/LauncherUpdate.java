package p2rcompat;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;

/**
 * Updates Cleanroom itself in the players' Prism instances (owner's request 2026-12-18).
 *
 * packwiz can only write inside minecraft/, so the pack carries Cleanroom's Prism files in minecraft/launcher/:
 * patches/*.json (which libraries and versions to load) and, when needed, libraries/*.jar. When the pack's Cleanroom is
 * NEWER than the instance's, they are copied one level up, where Prism reads them. Prism reads patches/ before it runs
 * packwiz, so the new version works from the next launch: a small window says so and the game closes.
 * Nothing happens without minecraft/launcher/ (server, development instances), outside Prism, or on an equal or newer
 * Cleanroom. Any failure only leaves a log line and the game goes on.
 * The pack's files are made by build/cleanroom_to_pack.py.
 */
public final class LauncherUpdate {
    private static final String MAIN = "net.minecraftforge.json";

    private LauncherUpdate() {
    }

    /** Called from the coremod constructor, before other mods get to run on a Cleanroom they may not support. */
    static void run() {
        String[] change;
        try {
            change = apply(new File("").getAbsoluteFile());
        } catch (Throwable t) {
            System.out.println("[2P2Rcompat] Cleanroom update failed, going on with the old one: " + t);
            return;
        }
        if (change == null) return;
        System.out.println("[2P2Rcompat] Cleanroom updated: " + change[0] + " -> " + change[1] + ", closing the game");
        notice(change);
        System.out.flush();
        Runtime.getRuntime().halt(0);
    }

    /** Copies the newer files; returns {old version, new version}, or null when there is nothing to do. */
    static String[] apply(File mc) throws IOException {
        File from = new File(mc, "launcher/patches"), instance = mc.getParentFile();
        if (instance == null) return null;
        File to = new File(instance, "patches");
        File newMain = new File(from, MAIN), oldMain = new File(to, MAIN);
        if (!newMain.isFile() || !oldMain.isFile() || !new File(instance, "mmc-pack.json").isFile()) return null;
        String want = version(newMain), have = version(oldMain);
        if (ClientGate.compare(want, have) <= 0) return null;

        copyAll(new File(mc, "launcher/libraries"), new File(instance, "libraries"), null);
        copyAll(from, to, MAIN);
        copy(newMain, oldMain);                        // last: its version says the update is complete
        return new String[]{have, want};
    }

    private static void copyAll(File from, File to, String except) throws IOException {
        File[] files = from.listFiles();
        if (files == null) return;
        Files.createDirectories(to.toPath());
        for (File f : files) {
            if (f.isFile() && !f.getName().equals(except)) copy(f, new File(to, f.getName()));
        }
    }

    private static void copy(File from, File to) throws IOException {
        Path tmp = new File(to.getParentFile(), to.getName() + ".tmp").toPath();
        Files.copy(from.toPath(), tmp, StandardCopyOption.REPLACE_EXISTING);
        try {
            Files.move(tmp, to.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String version(File f) throws IOException {
        try (InputStreamReader r = new InputStreamReader(Files.newInputStream(f.toPath()), StandardCharsets.UTF_8)) {
            JsonElement v = new JsonParser().parse(r).getAsJsonObject().get("version");
            if (v == null) throw new IOException("no version in " + f);
            return v.getAsString();
        }
    }

    /** The window runs in its own Java: the game's process must not start AWT (it breaks macOS). */
    private static void notice(String[] change) {
        try {
            String url = LauncherUpdate.class.getResource("LauncherNotice.class").toString();
            File jar = new File(new URI(url.substring("jar:".length(), url.indexOf("!/"))));
            File bin = new File(System.getProperty("java.home"), "bin");
            File java = new File(bin, "javaw.exe");
            if (!java.isFile()) java = new File(bin, "java");
            Process p = new ProcessBuilder(java.getPath(), "-cp", jar.getPath(), "p2rcompat.LauncherNotice",
                    change[0], change[1]).inheritIO().start();
            if (p.waitFor(10, TimeUnit.MINUTES) && p.exitValue() != 0) {
                System.out.println("[2P2Rcompat] the update window ended with code " + p.exitValue());
            }
        } catch (Throwable t) {
            System.out.println("[2P2Rcompat] could not show the update window: " + t);
        }
    }
}
