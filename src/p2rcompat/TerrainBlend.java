package p2rcompat;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import net.minecraft.world.storage.WorldInfo;

/**
 * Smooth seam between the old terrain and the new one when an existing overworld is switched to Quark's realistic
 * world type (1.12 has no terrain blending; 1.18 added it). The old terrain is deterministic: the default generator
 * with the same seed rebuilds its density field anywhere, also where no chunk exists yet. So for a new chunk near the
 * chunks that existed before the switch, ChunkGenOverworldMixin lets the default generator compute its density field
 * as well and mixes the two per column: at the old border the terrain is the old one, RANGE blocks further it is fully
 * realistic, with a smoothstep in between. Biomes match on both sides (the realistic preset changes only river size).
 *
 * Old chunks: frozen once, on the first chunk generated after the switch, from the region file headers of the
 * overworld into <world>/2p2r-oldchunks.txt ("x z" per line). Deleting that file before the switch of a fresh world,
 * or never switching, leaves generation untouched.
 */
public final class TerrainBlend {
    public static final String TYPE = "quark_realistic";
    static final double RANGE = 96.0;
    private static final String FILE = "2p2r-oldchunks.txt";

    private static World world;
    private static Set<Long> old;
    private static ChunkGeneratorOverworld oldGen;
    private static BiomeProvider oldBiomes;
    private static boolean inner;

    private TerrainBlend() {}

    private static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    public static boolean isRealistic(World w) {
        return w != null && w.field_73011_w.getDimension() == 0 && TYPE.equals(w.func_175624_G().func_77127_a());
    }

    /** called at the end of ChunkGeneratorOverworld.generateHeightmap(x4, 0, z4) with its density array (5x5x33) */
    public static void blend(Object gen, World w, int x4, int z4, double[] heights) {
        if (inner || gen == oldGen || heights == null || !isRealistic(w) || !ready(w) || old.isEmpty()) return;
        int cx = x4 >> 2, cz = z4 >> 2;
        int r = (int) Math.ceil(RANGE / 16.0) + 1;
        List<int[]> near = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
            if (old.contains(key(cx + dx, cz + dz))) near.add(new int[]{cx + dx, cz + dz});
        if (near.isEmpty()) return;
        double[] weight = new double[25];
        boolean any = false;
        for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) {
            int px = cx * 16 + i * 4, pz = cz * 16 + j * 4;
            double best = Double.MAX_VALUE;
            for (int[] c : near) {
                int ox = Math.max(0, Math.max(c[0] * 16 - px, px - (c[0] * 16 + 15)));
                int oz = Math.max(0, Math.max(c[1] * 16 - pz, pz - (c[1] * 16 + 15)));
                best = Math.min(best, Math.sqrt((double) ox * ox + (double) oz * oz));
            }
            double t = Math.min(1.0, best / RANGE);
            weight[i * 5 + j] = t * t * (3 - 2 * t);
            if (weight[i * 5 + j] < 1.0) any = true;
        }
        if (!any) return;
        inner = true;
        try {
            BlendAccess a = (BlendAccess) oldGen;
            a.p2r$setBiomes(oldBiomes.func_76937_a(a.p2r$biomes(), x4 - 2, z4 - 2, 10, 10));
            a.p2r$gen(x4, 0, z4);
            double[] oh = a.p2r$heights();
            for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) {
                double wgt = weight[i * 5 + j];
                for (int k = 0; k < 33; k++) {
                    int idx = (i * 5 + j) * 33 + k;
                    heights[idx] = oh[idx] + (heights[idx] - oh[idx]) * wgt;
                }
            }
        } finally {
            inner = false;
        }
    }

    private static boolean ready(World w) {
        if (w == world && old != null) return true;
        world = w; old = null; oldGen = null; oldBiomes = null;
        File dir = w.func_72860_G().func_75765_b();
        File f = new File(dir, FILE);
        try {
            if (!f.exists()) freeze(new File(dir, "region"), f);
            Set<Long> s = new HashSet<>();
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                String[] p = line.trim().split("\\s+");
                if (p.length == 2) s.add(key(Integer.parseInt(p[0]), Integer.parseInt(p[1])));
            }
            long seed = w.func_72905_C();
            oldGen = new ChunkGeneratorOverworld(w, seed, false, "");
            oldBiomes = new BiomeProvider(new WorldInfo(new WorldSettings(seed, GameType.SURVIVAL, true, false, WorldType.field_77137_b), "blend"));
            old = s;
            System.out.println("[2P2Rcompat] terrain blend: " + s.size() + " old chunks, seam width " + (int) RANGE + " blocks");
            return true;
        } catch (Exception e) {
            System.out.println("[2P2Rcompat] terrain blend off: " + e);
            old = new HashSet<>();
            return true;
        }
    }

    private static final Pattern REGION = Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mca");

    /** every chunk present in the region files right now = the terrain made by the old generator */
    private static void freeze(File regionDir, File out) throws IOException {
        int n = 0;
        try (PrintWriter pw = new PrintWriter(out, "UTF-8")) {
            File[] files = regionDir.listFiles();
            if (files != null) for (File r : files) {
                Matcher m = REGION.matcher(r.getName());
                if (!m.matches() || r.length() < 4096) continue;
                int rx = Integer.parseInt(m.group(1)), rz = Integer.parseInt(m.group(2));
                try (DataInputStream in = new DataInputStream(new FileInputStream(r))) {
                    for (int i = 0; i < 1024; i++) {
                        if (in.readInt() != 0) { pw.println((rx * 32 + (i & 31)) + " " + (rz * 32 + (i >> 5))); n++; }
                    }
                }
            }
        }
        System.out.println("[2P2Rcompat] terrain blend: froze " + n + " old chunks into " + out);
    }
}
