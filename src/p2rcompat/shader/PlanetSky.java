package p2rcompat.shader;

import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

/**
 * Shader packs take every world for the Earth: on the Moon they draw a blue or sunset sky with clouds and fog, and treat
 * the picture of the Earth as the Sun. This class gives Complementary shaders more sets of programs:
 *  - for worlds without air: black sky, stars by day too, no clouds, fog or light shafts, white sunlight, deep shadows;
 *  - for Venus, Titan and Proxima b: the sky and fog of the planet's own mod in the same colours as without shaders;
 *  - for the other worlds with air (Tau Ceti f, Barnarda C): the pack's sky, but with the stars, moons and
 *    galaxies the planet's mod draws there. Mars keeps the pack's own look, only its moons get their colours and its dust storms are added.
 * The clouds are the pack's own everywhere, coloured for the planet, see {@link #SETS}.
 * In every world, the Earth included, weak lights reach as far as without shaders, emissive textures glow, and the game's fog
 * closes in with the rain.
 *
 * The player's shader pack file stays as it is. When Demonica loads the pack, {@link #prepare} writes a changed copy into
 * cache/2p2r-shaders and Demonica reads that one; {@link #programsFor} then picks the set for the current world. If the
 * pack is not Complementary, or its code no longer matches, the pack is used unchanged.
 */
public final class PlanetSky {

    private static final Logger LOG = LogManager.getLogger("2P2Rcompat");
    /** The set for worlds without air, and the one for worlds with air that have no set of their own. */
    private static final String AIRLESS = "world_airless", WITH_AIR = "world_with_air";
    /**
     * The extra sets: the folder with the programs inside the copy, the world's dimension type, then the switches
     * {@link PackEdits} looks at. dimension.properties lists each folder under the name "p2rcompat:" + folder.
     *
     * The clouds are the pack's own, of the style the player picked there. Per planet:
     *  P2R_CLOUD_DARK, P2R_CLOUD_LIGHT - colours of the screen for the shaded and the sunlit side (P2R_OWN_SKY);
     *  P2R_HAZE(color, dist) - the colour through that much air; P2R_CLOUD_REACH - how far they go, in view distances;
     *  P2R_CLOUD_TINT - the light of another star on the pack's own colours (P2R_OWN_BODIES);
     *  P2R_GAME_HAZE - the haze is the one the planet's mod sets, see {@link GameFog}, not the pack's; P2R_GLOW - colour around the Sun;
     *  P2R_CLOUD_WIND, P2R_CLOUD_AMOUNT - speed and, for the soft style, amount, 1.0 is the Earth's;
     *  P2R_TWO_LAYERS - a second layer, for the blocky style, at that many blocks above the first.
     * P2R_CLOUD_COLOR and P2R_CLOUD_FOG are for the style "vanilla", where the planet's mod draws the clouds. How much of the
     * fog's colour those take at a distance is measured on screenshots without shaders.
     */
    private static final String[][] SETS = {
            {AIRLESS, null, "#define P2R_AIRLESS\n"},
            {WITH_AIR, null, "#define P2R_OWN_BODIES\n"},
            // dark olive clouds in several layers, driven by a strong wind
            {"world_venus", "planet.venus", "#define P2R_OWN_SKY\n#define P2R_CLOUD_COLOR vec3(0.318, 0.239, 0.0)\n"
                    + "#define P2R_CLOUD_FOG(color, dist) mix(color, fogColor * 0.84, clamp((dist) / far * 4.0 - 3.0, 0.0, 1.0))\n"
                    + "#define P2R_DAY ((0.3 + 0.7 * clamp(2.0 * SdotU + 0.5, 0.0, 1.0)) * (1.0 - 0.25 * rainFactor))\n"
                    + "#define P2R_CLOUD_DARK (vec3(0.33, 0.25, 0.06) * P2R_DAY)\n"
                    + "#define P2R_CLOUD_LIGHT (vec3(0.74, 0.57, 0.20) * P2R_DAY)\n"
                    + "#define P2R_HAZE(color, dist) mix(color, fogColor * 0.9, smoothstep(0.8, 4.0, (dist) / far))\n"
                    + "#define P2R_CLOUD_REACH 5.0\n#define P2R_CLOUD_WIND 3.0\n#define P2R_CLOUD_AMOUNT 1.12\n"
                    + "#define P2R_TWO_LAYERS 30\n"},
            // white clouds in thick haze, greyer in the rain; AsmodeusCore makes the sky darker the higher the player is
            {"world_titan", "moon.titan", "#define P2R_OWN_SKY\n#define P2R_SKY_DARKER_UPWARDS\n"
                    + "#define P2R_DAY ((0.1 + 0.9 * clamp(2.0 * SdotU + 0.5, 0.0, 1.0)) * (1.0 - 0.38 * rainFactor))\n"
                    + "#define P2R_CLOUD_COLOR vec3(P2R_DAY)\n"
                    // even the clouds overhead are more than half fog
                    + "#define P2R_CLOUD_FOG(color, dist) mix(color, fogColor, 1.0 - exp(-0.0102 * (dist)))\n"
                    + "#define P2R_CLOUD_DARK vec3(0.68 * P2R_DAY)\n#define P2R_CLOUD_LIGHT vec3(P2R_DAY)\n"
                    + "#define P2R_HAZE(color, dist) P2R_CLOUD_FOG(color, dist)\n"
                    + "#define P2R_CLOUD_REACH 4.0\n#define P2R_CLOUD_WIND 0.5\n"},
            // Thick brown haze, so near that it covers half of the sky overhead; its thickness changes from day to day. The orange
            // glow of a red dwarf is measured on screenshots without shaders. Clouds are a little lighter than the haze. The other stars stay as P2R_OWN_BODIES draws them.
            {"world_proxima_b", "planet.proxima_b", "#define P2R_OWN_SKY\n#define P2R_OWN_BODIES\n#define P2R_SKY_DARKER_UPWARDS\n"
                    + "#define P2R_GAME_HAZE\n#define P2R_GLOW vec3(1.30, 0.50, 0.06)\n"
                    + "#define P2R_CLOUD_COLOR vec3(0.9)\n"
                    + "#define P2R_CLOUD_FOG(color, dist) mix(color, fogColor, 1.0 - exp(-0.025 * (dist)))\n"
                    + "#define P2R_CLOUD_DARK (fogColor * 0.85)\n#define P2R_CLOUD_LIGHT (fogColor * 1.75)\n"
                    + "#define P2R_HAZE(color, dist) mix(color, fogColor, 0.9 * smoothstep(0.5, 3.5, (dist) / far))\n"
                    + "#define P2R_CLOUD_REACH 5.0\n"},
            // the pack's own look, which suits Mars, until a dust storm hides it; only the moons keep their colours
            {"world_mars", "planet.mars", "#define P2R_STORM_FOG\n"},
            // a yellow star a little dimmer than the Sun, a red dwarf
            {"world_tauceti_f", "planet.tauceti_f", "#define P2R_OWN_BODIES\n#define P2R_CLOUD_TINT vec3(0.98, 0.93, 0.83)\n"
                    + "#define P2R_CLOUD_AMOUNT 1.08\n"},
            {"world_barnarda_c", "planet.barnarda_c", "#define P2R_OWN_BODIES\n#define P2R_CLOUD_TINT vec3(1.02, 0.86, 0.71)\n"},
    };
    /** Shader files are plain ASCII with the odd stray byte; this charset keeps every byte as it was. */
    private static final Charset BYTES = StandardCharsets.ISO_8859_1;

    /** True while the loaded pack has the extra programs. */
    private static volatile boolean ready;

    private PlanetSky() {
    }

    /** @param pack the "shaders" folder of the pack, often inside a zip; returns the folder to load instead */
    public static Path prepare(Path pack) {
        ready = false;
        try {
            if (!Files.exists(pack.resolve("lib/atmospherics/sky.glsl")) || !Files.exists(pack.resolve("world0"))) {
                LOG.info("Shader pack is not Complementary: other planets keep the pack's own sky");
                return pack;
            }
            Path copy = Minecraft.getMinecraft().gameDir.toPath().resolve("cache").resolve("2p2r-shaders");
            delete(copy);
            copyTree(pack, copy);
            change(copy);
            ready = true;
            LOG.info("Shader pack prepared for other planets");
            return copy;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Shader pack left unchanged, other planets keep its own sky: {}", e.toString());
            return pack;
        }
    }

    /** @param world the name Demonica looks the programs up by */
    public static String programsFor(String world) {
        String folder = ready ? folderFor(Minecraft.getMinecraft().world) : null;
        return folder == null ? world : worldName(folder);
    }

    /** True while a shader pack with the changes of {@link PackEdits} draws the world. */
    public static boolean readsGlowMarks() {
        return ready && Shaders.inUse();
    }

    private static String worldName(String folder) {
        return "p2rcompat:" + folder;
    }

    private static String folderFor(World world) {
        if (isAirless(world)) {
            return AIRLESS;
        }
        if (world == null) {
            return null;
        }
        String type = world.provider.getDimensionType().getName();
        for (String[] set : SETS) {
            if (type.equals(set[1])) {
                return set[0];
            }
        }
        return world.provider instanceof IGalacticraftWorldProvider ? WITH_AIR : null;
    }

    static boolean isAirless(World world) {
        if (world == null || !(world.provider instanceof IGalacticraftWorldProvider)) {
            return false;
        }
        IGalacticraftWorldProvider provider = (IGalacticraftWorldProvider) world.provider;
        // Pluto lists nitrogen, but with neither wind nor rain it is too thin for a sky
        return provider.hasNoAtmosphere()
                || provider.shouldDisablePrecipitation() && provider.getWindLevel() <= 0.0F;
    }

    /** Changes the unpacked copy of the pack. Throws if the pack's code is not what the changes were written for. */
    static void change(Path pack) throws IOException {
        for (String[] edit : PackEdits.EDITS) {
            Path file = pack.resolve(edit[0]);
            String text = read(file);
            int at = text.indexOf(edit[1]);
            if (at < 0 || text.indexOf(edit[1], at + 1) >= 0) {
                throw new IOException(edit[0] + " has no single \"" + edit[1].trim() + "\"");
            }
            write(file, text.substring(0, at) + edit[2] + text.substring(at + edit[1].length()));
        }

        // the programs themselves: the Earth's, with the switches the edits above look at
        StringBuilder names = new StringBuilder("\n");
        for (String[] set : SETS) {
            Path folder = pack.resolve(set[0]);
            copyTree(pack.resolve("world0"), folder);
            for (Path file : list(folder)) {
                String text = read(file);
                if (text.contains("#define OVERWORLD\n")) {
                    write(file, text.replace("#define OVERWORLD\n", "#define OVERWORLD\n" + set[2]));
                }
            }
            names.append("dimension.").append(set[0]).append('=').append(worldName(set[0]).replace(":", "\\:")).append('\n');
        }
        Path dimensions = pack.resolve("dimension.properties");
        write(dimensions, read(dimensions) + names);

        // programs the pack turns off for the Earth are off here as well
        Path properties = pack.resolve("shaders.properties");
        StringBuilder out = new StringBuilder();
        for (String line : read(properties).split("\n", -1)) {
            out.append(line).append('\n');
            if (line.trim().startsWith("program.world0/")) {
                for (String[] set : SETS) {
                    out.append(line.replace("program.world0/", "program." + set[0] + "/")).append('\n');
                }
            }
        }
        write(properties, out.toString());
    }

    private static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), BYTES).replace("\r\n", "\n");
    }

    private static void write(Path file, String text) throws IOException {
        Files.write(file, text.getBytes(BYTES));
    }

    private static List<Path> list(Path folder) throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(folder, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                files.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private static void copyTree(Path from, Path to) throws IOException {
        for (Path file : list(from)) {
            // through a string: the two paths may belong to different file systems (a zip and the disk)
            Path target = to.resolve(from.relativize(file).toString());
            Files.createDirectories(target.getParent());
            Files.write(target, Files.readAllBytes(file));
        }
    }

    private static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return;
        }
        Files.walkFileTree(folder, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException e) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
