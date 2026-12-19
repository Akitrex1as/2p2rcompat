package p2rcompat.ruins;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Ruins without bosses on the worlds GalaxySpace leaves empty (moons of Jupiter and Saturn, the far worlds, the planets
 * of other stars): a wrecked outpost on the surface, a probe crash site, or a buried bunker, built from the world's own
 * stone and Galacticraft decoration, with a chest from the loot table 2p2rcompat:chests/space_ruin.
 * Only new chunks get them. Dimension ids are those of config/GalaxySpace (dimensions.conf, alpha_centauri, tau_ceti).
 */
public final class SpaceRuins implements IWorldGenerator {

    public static final ResourceLocation LOOT = new ResourceLocation("2p2rcompat", "chests/space_ruin");
    static final int CHANCE = 40;                     // one ruin in this many chunks

    /** dimension id -> {block id, meta} of the world's stone */
    static final Map<Integer, Object[]> STONE = new HashMap<>();
    static {
        STONE.put(-1015, new Object[]{"galaxyspace:europablocks", 1});
        STONE.put(-1016, new Object[]{"galaxyspace:ganymedeblocks", 1});
        STONE.put(-1022, new Object[]{"galaxyspace:callistoblocks", 1});
        STONE.put(-1018, new Object[]{"galaxyspace:titanblocks", 2});
        STONE.put(-1017, new Object[]{"galaxyspace:enceladusblocks", 1});
        STONE.put(-1024, new Object[]{"galaxyspace:mirandablocks", 2});
        STONE.put(-1021, new Object[]{"galaxyspace:tritonblocks", 2});
        STONE.put(-1008, new Object[]{"galaxyspace:plutoblocks", 5});
        STONE.put(-1023, new Object[]{"galaxyspace:haumeablocks", 2});
        STONE.put(-1025, new Object[]{"galaxyspace:proxima_b_blocks", 2});
        STONE.put(-1338, new Object[]{"galaxyspace:tauceti_f_blocks", 2});
    }

    /** dimension id -> {floor block, meta, top block, meta}: decoration of the world's cheapest metal, by how common
     *  its ore is there (JER world-gen survey); worlds without metal ore use Quark's iron plates. Floor = patterned
     *  variant (Galacticraft basic_block_core:3, GalaxySpace deco_*_1), top = plain panel (:4, deco_*_2). */
    static final Map<Integer, Object[]> MATERIAL = new HashMap<>();
    static final Object[] IRON = {"quark:iron_plate", 0, "quark:iron_plate", 1};
    static {
        Object[] aluminium = {"galacticraftcore:basic_block_core", 3, "galacticraftcore:basic_block_core", 4};
        MATERIAL.put(-1015, aluminium);                                                                // Europa
        MATERIAL.put(-1023, aluminium);                                                                // Haumea
        MATERIAL.put(-1016, new Object[]{"galaxyspace:decoblocks", 1, "galaxyspace:decoblocks", 5});   // Ganymede: magnesium
        MATERIAL.put(-1024, new Object[]{"galaxyspace:decoblocks", 0, "galaxyspace:decoblocks", 4});   // Miranda: cobalt
        MATERIAL.put(-1025, new Object[]{"galaxyspace:decoblocks", 3, "galaxyspace:decoblocks", 7});   // Proxima B: copper
    }

    /** dimension id -> galaxyspace:futureglass meta, picked from the colour of the world's surface and stone
     *  (enum order: 0 black, 2 green, 3 brown, 7 light gray, 8 gray, 15 white); other worlds get clear glass */
    static final Map<Integer, Integer> GLASS = new HashMap<>();
    static {
        GLASS.put(-1015, 3); GLASS.put(-1016, 8); GLASS.put(-1022, 8); GLASS.put(-1018, 3); GLASS.put(-1017, 15); GLASS.put(-1024, 0);
        GLASS.put(-1021, 7); GLASS.put(-1008, 3); GLASS.put(-1023, 8); GLASS.put(-1025, 3); GLASS.put(-1338, 2);
    }

    public static void register() {
        LootTableList.func_186375_a(LOOT);
    }

    static IBlockState state(String id, int meta) {
        Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        if (b == null || b == Blocks.field_150350_a) return null;
        return b.func_176203_a(meta);
    }

    /** world name -> dimension id, for /p2rruin */
    public static final Map<String, Integer> WORLDS = new java.util.LinkedHashMap<>();
    static {
        WORLDS.put("europa", -1015); WORLDS.put("ganymede", -1016); WORLDS.put("callisto", -1022); WORLDS.put("titan", -1018);
        WORLDS.put("enceladus", -1017); WORLDS.put("miranda", -1024); WORLDS.put("triton", -1021); WORLDS.put("pluto", -1008);
        WORLDS.put("haumea", -1023); WORLDS.put("proxima", -1025); WORLDS.put("tauceti", -1338);
    }
    public static final String[] KINDS = {"outpost", "crash", "bunker", "ship", "satellite"};

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world, IChunkGenerator gen, IChunkProvider provider) {
        Object[] stoneId = STONE.get(world.field_73011_w.getDimension());
        if (stoneId == null || rand.nextInt(CHANCE) != 0) return;
        int roll = rand.nextInt(20);
        int kind = roll < 7 ? 0 : roll < 12 ? 1 : roll < 15 ? 2 : roll < 18 ? 3 : 4;
        // small ruins get a random offset; the ship (24 long) and the satellite (15 wide) start at +8 so they stay
        // inside the 2x2 chunks that are loaded while this chunk populates
        int off = kind >= 3 ? 0 : rand.nextInt(4);
        int x = chunkX * 16 + 8 + off, z = chunkZ * 16 + 8 + off;
        BlockPos top = world.func_175672_r(new BlockPos(x + (kind == 3 ? 12 : 7), 0, z + (kind == 3 ? 4 : 7)));
        int y = top.func_177956_o();
        if (y < 8 || y > 220 || world.func_180495_p(top).func_185904_a().func_76224_d()) return;
        if (build(world, rand, kind, x, y, z, world.field_73011_w.getDimension())
                && net.minecraftforge.fml.common.Loader.isModLoaded("antiqueatlasautomarker")) {
            try {
                RuinMarkers.mark(world, kind, x + (kind == 3 ? 12 : 7), z + (kind == 3 ? 4 : 7));
            } catch (RuntimeException | LinkageError e) {
                // a marker is a nicety: never let it break world generation
            }
        }
    }

    /** builds one ruin (0 outpost, 1 crash, 2 bunker, 3 ship, 4 satellite) with its corner at x, z on ground level y,
     *  from the stone and the cheapest metal decoration of world dim (Europa's stone, iron plates elsewhere) */
    public static boolean build(World world, Random rand, int kind, int x, int y, int z, int dim) {
        Object[] stoneId = STONE.containsKey(dim) ? STONE.get(dim) : STONE.get(-1015);
        Object[] mat = MATERIAL.containsKey(dim) ? MATERIAL.get(dim) : IRON;
        IBlockState stone = state((String) stoneId[0], (Integer) stoneId[1]);
        IBlockState floor = state((String) mat[0], (Integer) mat[1]);
        IBlockState top = state((String) mat[2], (Integer) mat[3]);
        if (floor == null || top == null) { floor = state((String) IRON[0], 0); top = state((String) IRON[2], 1); }
        IBlockState glass = GLASS.containsKey(dim) ? state("galaxyspace:futureglass", GLASS.get(dim)) : state("galaxyspace:futureglass_none", 0);
        IBlockState light = state("galacticraftcore:glowstone_torch", 0);
        IBlockState grating = state("galacticraftcore:grating", 0);
        IBlockState plate = state("quark:iron_plate", 0);
        IBlockState aluminium = state("galacticraftcore:basic_block_core", 11);
        if (stone == null || floor == null || top == null) return false;
        if (glass == null) glass = Blocks.field_150359_w.func_176223_P();
        if (grating == null) grating = Blocks.field_150411_aY.func_176223_P();
        if (plate == null) plate = floor;
        if (aluminium == null) aluminium = top;
        if (kind == 0) outpost(world, rand, x, y, z, stone, floor, top, glass, light);
        else if (kind == 1) crash(world, rand, x, y, z, stone, top);
        else if (kind == 2) bunker(world, rand, x, y, z, stone, floor, top, light);
        else if (kind == 3) Wrecks.ship(world, rand, x, y, z, floor, grating, glass, light);
        else Wrecks.satellite(world, rand, x, y, z, plate, grating, top, aluminium, light);
        return true;
    }

    static void set(World w, int x, int y, int z, IBlockState s) { w.func_180501_a(new BlockPos(x, y, z), s, 2); }

    /** Quark's iron ladder (it has its own "facing" property), or the vanilla ladder if Quark's is missing */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static IBlockState ironLadder(EnumFacing facing) {
        IBlockState s = state("quark:iron_ladder", 0);
        if (s != null) {
            for (Object o : s.func_177227_a()) {
                net.minecraft.block.properties.IProperty p = (net.minecraft.block.properties.IProperty) o;
                if ("facing".equals(p.func_177701_a()) && p.func_177700_c().contains(facing)) return s.func_177226_a(p, facing);
            }
        }
        return Blocks.field_150468_ap.func_176223_P().func_177226_a(BlockLadder.field_176382_a, facing);
    }

    static void chest(World w, Random r, int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        w.func_180501_a(p, Blocks.field_150486_ae.func_176223_P(), 2);
        TileEntity te = w.func_175625_s(p);
        if (te instanceof TileEntityChest) ((TileEntityChest) te).func_189404_a(LOOT, r.nextLong());
    }

    /** a 7x7 station: decoration floor, broken stone walls with glass windows, half a roof of panels, a chest and a lamp */
    static void outpost(World w, Random r, int x0, int y, int z0, IBlockState stone, IBlockState deco, IBlockState deco2, IBlockState glass, IBlockState light) {
        IBlockState air = Blocks.field_150350_a.func_176223_P();
        for (int dx = 0; dx < 7; dx++) for (int dz = 0; dz < 7; dz++) {
            set(w, x0 + dx, y - 1, z0 + dz, deco);
            for (int dy = 0; dy < 4; dy++) set(w, x0 + dx, y + dy, z0 + dz, air);
            boolean edge = dx == 0 || dz == 0 || dx == 6 || dz == 6;
            if (edge) for (int dy = 0; dy < 3; dy++) {
                if (r.nextInt(10) < 3 + dy * 2) continue;                     // weathered: more holes higher up
                boolean window = dy == 1 && (dx == 3 || dz == 3);
                set(w, x0 + dx, y + dy, z0 + dz, window ? glass : stone);
            }
            if (r.nextInt(2) == 0) set(w, x0 + dx, y + 3, z0 + dz, edge ? stone : deco2);
        }
        chest(w, r, x0 + 3, y, z0 + 3);
        if (light != null) set(w, x0 + 1, y, z0 + 1, light);
    }

    /** a probe crash: a small crater with scattered panels of the probe and a half-buried chest */
    static void crash(World w, Random r, int x0, int y, int z0, IBlockState stone, IBlockState deco) {
        IBlockState metal = deco;
        IBlockState air = Blocks.field_150350_a.func_176223_P();
        int cx = x0 + 4, cz = z0 + 4;
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 > 10) continue;
            int depth = d2 < 3 ? 2 : 1;
            for (int dy = 0; dy < 4; dy++) set(w, cx + dx, y + dy, cz + dz, air);
            for (int dy = 1; dy <= depth; dy++) set(w, cx + dx, y - dy, cz + dz, air);
            set(w, cx + dx, y - depth - 1, cz + dz, r.nextInt(4) == 0 ? deco : stone);
        }
        for (int i = 0; i < 7 + r.nextInt(5); i++) {
            int dx = r.nextInt(7) - 3, dz = r.nextInt(7) - 3;
            if (dx * dx + dz * dz > 10) continue;
            int d2 = dx * dx + dz * dz, floor = y - (d2 < 3 ? 2 : 1);
            set(w, cx + dx, floor, cz + dz, r.nextBoolean() ? metal : deco);
        }
        chest(w, r, cx, y - 2, cz);
    }

    /** a bunker: a hatch on the surface, a ladder shaft and a 5x5 room six blocks down with a chest and a lamp */
    static void bunker(World w, Random r, int x0, int y, int z0, IBlockState stone, IBlockState deco, IBlockState hatch, IBlockState light) {
        IBlockState air = Blocks.field_150350_a.func_176223_P();
        int floor = y - 7;
        if (floor < 5) return;
        for (int dx = 0; dx < 7; dx++) for (int dz = 0; dz < 7; dz++)
            for (int dy = 0; dy < 5; dy++) {
                boolean shell = dx == 0 || dz == 0 || dx == 6 || dz == 6 || dy == 0 || dy == 4;
                set(w, x0 + dx, floor + dy, z0 + dz, shell ? (dy == 0 ? deco : stone) : air);
            }
        int sx = x0 + 3, sz = z0 + 1;                                         // shaft above the room's north side
        IBlockState ladder = ironLadder(EnumFacing.SOUTH);
        for (int yy = floor + 1; yy < y; yy++) {
            set(w, sx, yy, sz - 1, stone);
            set(w, sx, yy, sz, ladder);
            if (yy > floor + 3) { set(w, sx - 1, yy, sz, stone); set(w, sx + 1, yy, sz, stone); set(w, sx, yy, sz + 1, stone); }
        }
        set(w, sx, y - 1, sz, air);
        set(w, sx, y, sz - 1, hatch); set(w, sx - 1, y, sz, hatch); set(w, sx + 1, y, sz, hatch);
        chest(w, r, x0 + 3, floor + 1, z0 + 5);
        if (r.nextBoolean()) chest(w, r, x0 + 5, floor + 1, z0 + 5);
        if (light != null) set(w, x0 + 1, floor + 1, z0 + 5, light);
    }
}
