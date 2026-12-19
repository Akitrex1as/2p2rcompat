package p2rcompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

/**
 * The switch for 2P2Rcompat's own measurements, off by default, so a finished pack spends nothing on them:
 * <ul>
 * <li>LagSampler: the stacks of server ticks longer than 250 ms (a thread looking every 10 ms);</li>
 * <li>BlastPlanner: the «Вибухи TNT» report (tick lengths, garbage collector pauses, memory) and «Довгий вибух»;</li>
 * <li>Shockwave and AutoSaveSpread: their «Хвиля…» and «Автозбереження…» lines.</li>
 * </ul>
 * Set in config/2p2rcompat.properties (profiling=true), or switched while the game runs with /p2rprofile on|off,
 * which also saves it. Event lines (missiles, alarm, defence) stay: they cost nothing until something happens.
 */
public final class Profiling {

    private static final File FILE = new File("config", "2p2rcompat.properties");
    private static final String KEY = "profiling";

    public static volatile boolean on;

    private Profiling() {
    }

    static void load() {
        Properties p = new Properties();
        if (FILE.isFile()) {
            try (InputStream in = new FileInputStream(FILE)) {
                p.load(in);
            } catch (IOException e) {
                System.out.println("[2P2Rcompat] Не вдалося прочитати " + FILE + ": " + e);
            }
        }
        on = Boolean.parseBoolean(p.getProperty(KEY, "false").trim());
        if (!FILE.isFile()) save();
        System.out.println("[2P2Rcompat] Профілювання: " + (on ? "увімкнене" : "вимкнене"));
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty(KEY, String.valueOf(on));
        FILE.getParentFile().mkdirs();
        try (OutputStream out = new FileOutputStream(FILE)) {
            p.store(out, "2P2Rcompat. profiling=true: measurements in the log (long ticks, blasts, autosave); "
                    + "costs a little all the time. Also /p2rprofile on|off");
        } catch (IOException e) {
            System.out.println("[2P2Rcompat] Не вдалося записати " + FILE + ": " + e);
        }
    }

    /** /p2rprofile [on|off]: shows or switches profiling; operators and the server console. */
    public static final class Command extends CommandBase {
        @Override public String func_71517_b() { return "p2rprofile"; }
        @Override public String func_71518_a(ICommandSender sender) { return "/p2rprofile [on|off]"; }
        @Override public int func_82362_a() { return 2; }

        @Override
        public void func_184881_a(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
            if (args.length > 0) {
                if (!args[0].equals("on") && !args[0].equals("off")) throw new WrongUsageException(func_71518_a(sender));
                on = args[0].equals("on");
                save();
                System.out.println("[2P2Rcompat] Профілювання " + (on ? "увімкнено" : "вимкнено") + " командою");
            }
            sender.func_145747_a(new TextComponentString("Профілювання 2P2Rcompat: " + (on ? "увімкнене" : "вимкнене")));
        }
    }
}
