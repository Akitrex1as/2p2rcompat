package p2rcompat;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

/**
 * Some mods (Galacticraft above all) translate chat and status text on the server and send the finished string.
 * A dedicated server only knows English, so those lines arrived in English even though the client plays in Ukrainian.
 * In singleplayer the integrated server shares the client's language, which is why this only showed on a server.
 *
 * On a dedicated server this loads every uk_ua.lang it can find on top of the English table, the same way Forge
 * loads the English files: first each mod's own file, then the zips in server-lang/ (copies of the client's
 * translation resource packs) in name order, so the packs win like they do on the client.
 */
public final class ServerLang {

    private ServerLang() {
    }

    public static void load(File gameDir) {
        Method inject;
        try {
            inject = Class.forName("net.minecraft.util.text.translation.LanguageMap").getMethod("inject", InputStream.class);
        } catch (ReflectiveOperationException e) {
            System.out.println("[2P2Rcompat] Server language: LanguageMap.inject not found, keeping English: " + e);
            return;
        }
        Set<File> sources = new LinkedHashSet<>();
        for (ModContainer mod : Loader.instance().getActiveModList()) {
            File source = mod.getSource();
            if (source != null && source.isFile()) {
                sources.add(source);
            }
        }
        File[] packs = new File(gameDir, "server-lang").listFiles((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".zip"));
        List<File> packList = new ArrayList<>();
        if (packs != null) {
            Arrays.sort(packs);
            packList.addAll(Arrays.asList(packs));
        }
        int fromMods = 0;
        for (File jar : sources) {
            fromMods += injectAll(inject, jar);
        }
        int fromPacks = 0;
        for (File pack : packList) {
            fromPacks += injectAll(inject, pack);
        }
        System.out.println("[2P2Rcompat] Server language: Ukrainian loaded from " + fromMods + " mod file(s) and "
                + fromPacks + " file(s) in " + packList.size() + " server-lang pack(s)");
    }

    /** Injects every assets/<namespace>/lang/uk_ua.lang inside one archive; returns how many it found. */
    private static int injectAll(Method inject, File archive) {
        int count = 0;
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName().toLowerCase(Locale.ROOT);
                if (!entry.isDirectory() && name.startsWith("assets/") && name.endsWith("/lang/uk_ua.lang")) {
                    try (InputStream in = zip.getInputStream(entry)) {
                        inject.invoke(null, in);
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("[2P2Rcompat] Server language: skipped " + archive.getName() + ": " + e);
        }
        return count;
    }
}
