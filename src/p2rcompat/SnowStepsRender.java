package p2rcompat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockWall;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.SimpleBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.MinecraftForgeClient;
import snownee.snow.SnowTile;

/**
 * Draws Snow Real Magic's snow the way the newer SRM versions show it.
 * <ul>
 * <li>Stairs and slabs under snow (SnowSteps): the block as it is, the snow on each of the four quarters of the block
 * at that quarter's height (the low step, the high step, the slab top), and snow dripping down the sides under it.
 * SRM itself would draw the snow at the bottom of the block, inside the stairs.</li>
 * <li>Fences, walls and panes in snow: SRM draws them standing in the snow; this adds snow caps on the posts and the
 * rails.</li>
 * <li>Plants in snow: a little snow on every leaf (PlantSnow).</li>
 * </ul>
 *
 * <p>Snow thickness on steps: one layer (1/8) on every step; once the snow would be deeper than that, the low parts fill
 * up to the snow's height (6 layers reach 3/4, 7 reach 7/8; 8 is SRM's full snow block). Walking stays on the steps.
 */
public final class SnowStepsRender {

    /** Snow dripping down a side, 2P2R's own texture in the colours of SRM's snow. */
    public static final ResourceLocation DRIP = new ResourceLocation("2p2rcompat", "blocks/snow_drip");

    private static final float PX = 1F / 16F;
    private static final float LAYER = 1F / 8F;
    /** The drips sit this far in front of the side they hang on, so they never flicker with it. */
    private static final float OUT = 0.001F;
    private static final AxisAlignedBB AROUND = new AxisAlignedBB(-1, -1, -1, 2, 2, 2);
    private static final EnumFacing[] SIDES = {EnumFacing.WEST, EnumFacing.EAST, EnumFacing.NORTH, EnumFacing.SOUTH};
    private static final Map<Integer, IBakedModel> MODELS = new ConcurrentHashMap<>();
    private static volatile TextureAtlasSprite snowSprite;
    private static boolean failed;

    private SnowStepsRender() {
    }

    /**
     * True or false when this drew the block (the result of renderBlock), null to let the usual drawing go on: snow
     * on a step, and plain snow in the cutout pass (SnowStepsMixin added it for the drips, see groundDrips).
     */
    public static Boolean render(BlockRendererDispatcher dispatcher, IBlockState state, BlockPos pos, IBlockAccess world,
            BufferBuilder buffer) {
        if (state.func_177230_c() != Blocks.field_150431_aC) {
            return null;
        }
        if (!SnowSteps.holds(state)) {
            if (MinecraftForgeClient.getRenderLayer() != BlockRenderLayer.CUTOUT_MIPPED) {
                return null;
            }
            try {
                return !failed && groundDrips(dispatcher, state, pos, world, buffer); // the snow itself is drawn in solid
            } catch (RuntimeException e) {
                fail(e);
                return false;
            }
        }
        if (failed) {
            return null;
        }
        int layers = state.func_177229_b(BlockSnow.field_176315_a);
        if (layers >= 8) {
            return null;
        }
        TileEntity tile = world.func_175625_s(pos);
        if (!(tile instanceof SnowTile)) {
            return null;
        }
        IBlockState inside = ((SnowTile) tile).getState();
        if (inside == null || !SnowSteps.isStep(inside)) {
            return null;
        }
        try {
            IBlockState actual = actual(inside, world, pos);
            BlockRenderLayer layer = MinecraftForgeClient.getRenderLayer();
            boolean drawn = false;
            if (inside.func_185901_i() == EnumBlockRenderType.MODEL
                    && inside.func_177230_c().canRenderInLayer(inside, layer)) {
                IBakedModel model = dispatcher.func_184389_a(actual);
                IBlockState extended = actual.func_177230_c().getExtendedState(actual, world, pos);
                drawn = dispatcher.func_175019_b().func_178267_a(world, model, extended, pos, buffer, true);
            }
            if (layer == null || layer == BlockRenderLayer.SOLID) {
                IBakedModel snow = stepModel(dispatcher, actual, layers, false);
                drawn |= dispatcher.func_175019_b().func_178267_a(world, snow, state, pos, buffer, false);
            }
            if (layer == null || layer == BlockRenderLayer.CUTOUT_MIPPED) {
                IBakedModel drip = stepModel(dispatcher, actual, layers, true);
                if (drip != null) {
                    drawn |= dispatcher.func_175019_b().func_178267_a(world, drip, state, pos, buffer, false);
                }
            }
            return drawn;
        } catch (RuntimeException e) {
            fail(e);
            return null;
        }
    }

    /**
     * After SRM drew snow holding something (grass, a flower, a fence...): the drips on the block under it, and the
     * snow caps on a fence, wall or pane.
     */
    public static boolean after(BlockRendererDispatcher dispatcher, IBlockState state, BlockPos pos, IBlockAccess world,
            BufferBuilder buffer) {
        if (state.func_177230_c() != Blocks.field_150431_aC || failed || !SnowSteps.holds(state)) {
            return false;
        }
        BlockRenderLayer layer = MinecraftForgeClient.getRenderLayer();
        if (layer == BlockRenderLayer.CUTOUT_MIPPED) {
            try {
                boolean drawn = groundDrips(dispatcher, state, pos, world, buffer);
                return plantSnow(dispatcher, state, pos, world, buffer) | drawn;
            } catch (RuntimeException e) {
                fail(e);
                return false;
            }
        }
        if (layer != null && layer != BlockRenderLayer.SOLID || state.func_177229_b(BlockSnow.field_176315_a) >= 8) {
            return false;
        }
        TileEntity tile = world.func_175625_s(pos);
        if (!(tile instanceof SnowTile)) {
            return false;
        }
        IBlockState inside = ((SnowTile) tile).getState();
        Block block = inside == null ? null : inside.func_177230_c();
        int kind = block instanceof BlockFence ? 1 : block instanceof BlockWall ? 2 : block instanceof BlockPane ? 3 : 0;
        if (kind == 0) {
            return false;
        }
        try {
            IBlockState actual = actual(inside, world, pos);
            int key = 1 << 28 | kind << 5 | flag(actual, "north") | flag(actual, "east") << 1 | flag(actual, "south") << 2
                    | flag(actual, "west") << 3 | flag(actual, "up") << 4;
            TextureAtlasSprite tex = snow(dispatcher);
            IBakedModel model = MODELS.get(key);
            if (model == null) {
                model = caps(kind, key, tex);
                MODELS.put(key, model);
            }
            return dispatcher.func_175019_b().func_178267_a(world, model, state, pos, buffer, false);
        } catch (RuntimeException e) {
            fail(e);
            return false;
        }
    }

    /**
     * Snow lying on a block hangs down the block's open sides, like the newer SRM shows it (grass included: its
     * snowy side is only a flat band). Not on leaves, ice or snow.
     */
    private static boolean groundDrips(BlockRendererDispatcher dispatcher, IBlockState state, BlockPos pos,
            IBlockAccess world, BufferBuilder buffer) {
        BlockPos below = pos.func_177977_b();
        IBlockState ground = world.func_180495_p(below);
        Block block = ground.func_177230_c();
        if (block == Blocks.field_150350_a || block == Blocks.field_150433_aE || block == Blocks.field_150432_aD
                || block == Blocks.field_150403_cj || block == Blocks.field_150431_aC
                || ground.func_185901_i() != EnumBlockRenderType.MODEL || block.isLeaves(ground, world, below)) {
            return false;
        }
        int mask = 0;
        for (int i = 0; i < 4; i++) {
            if (ground.func_185894_c(world, below, SIDES[i])) {
                mask |= 1 << i;
            }
        }
        if (mask == 0) {
            return false;
        }
        snow(dispatcher);
        int key = 1 << 29 | mask;
        IBakedModel model = MODELS.get(key);
        if (model == null) {
            TextureAtlasSprite d = drip();
            if (d == null) {
                return false;
            }
            List<BakedQuad> quads = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                if ((mask & 1 << i) != 0) {
                    float x0 = 0, x1 = 1, z0 = 0, z1 = 1;
                    switch (SIDES[i]) {
                        case WEST: x0 = -OUT; break;
                        case EAST: x1 = 1 + OUT; break;
                        case NORTH: z0 = -OUT; break;
                        default: z1 = 1 + OUT; break;
                    }
                    quads.add(quad(SIDES[i], x0, -0.5F, z0, x1, 0, z1, d, 0));
                }
            }
            model = model(quads, d);
            MODELS.put(key, model);
        }
        return dispatcher.func_175019_b().func_178267_a(world, model, state, pos, buffer, false);
    }

    /** Snow on the leaves of a plant standing in the snow (PlantSnow). */
    private static boolean plantSnow(BlockRendererDispatcher dispatcher, IBlockState state, BlockPos pos,
            IBlockAccess world, BufferBuilder buffer) {
        if (state.func_177229_b(BlockSnow.field_176315_a) >= 8) {
            return false;
        }
        TileEntity tile = world.func_175625_s(pos);
        if (!(tile instanceof SnowTile)) {
            return false;
        }
        IBlockState inside = ((SnowTile) tile).getState();
        if (inside == null) {
            return false;
        }
        Block block = inside.func_177230_c();
        if (block == Blocks.field_150350_a || block instanceof BlockFence || block instanceof BlockWall
                || block instanceof BlockPane || SnowSteps.isStep(inside)
                || inside.func_185901_i() != EnumBlockRenderType.MODEL) {
            return false;
        }
        IBlockState actual = actual(inside, world, pos);
        TextureAtlasSprite tex = snow(dispatcher);
        List<BakedQuad> quads = PlantSnow.quads(dispatcher.func_184389_a(actual), actual, pos, tex);
        if (quads.isEmpty()) {
            return false;
        }
        return dispatcher.func_175019_b().func_178267_a(world, model(quads, tex, false), actual, pos, buffer, false);
    }

    /** The drip texture, null if it did not get into the atlas. */
    private static TextureAtlasSprite drip() {
        TextureAtlasSprite d = Minecraft.func_71410_x().func_147117_R().func_110572_b(DRIP.toString());
        return d != null && DRIP.toString().equals(d.func_94215_i()) ? d : null;
    }

    private static void fail(RuntimeException e) {
        failed = true;
        System.err.println("[2P2Rcompat] snow on stairs and fences: drawing failed, leaving it to Snow Real Magic: " + e);
        e.printStackTrace();
    }

    private static IBlockState actual(IBlockState inside, IBlockAccess world, BlockPos pos) {
        try {
            return inside.func_185899_b(world, pos);
        } catch (RuntimeException e) {
            return inside; // a neighbour it could not read: draw it straight
        }
    }

    /** 1 when the block has a true boolean property of that name (a fence's or wall's connections, a wall's post). */
    private static int flag(IBlockState state, String name) {
        for (IProperty<?> p : state.func_177227_a()) {
            if (name.equals(p.func_177701_a())) {
                return Boolean.TRUE.equals(state.func_177229_b(p)) ? 1 : 0;
            }
        }
        return 0;
    }

    private static TextureAtlasSprite snow(BlockRendererDispatcher dispatcher) {
        TextureAtlasSprite tex = dispatcher.func_175023_a().func_178122_a(Blocks.field_150433_aE.func_176223_P());
        if (tex != snowSprite) {
            MODELS.clear(); // textures reloaded
            PlantSnow.clear();
            snowSprite = tex;
        }
        return tex;
    }

    /** The snow on a step (drip false), or the snow dripping down its sides (true; null without the texture). */
    private static IBakedModel stepModel(BlockRendererDispatcher dispatcher, IBlockState step, int layers, boolean drip) {
        TextureAtlasSprite tex = snow(dispatcher);
        int[] h = heights(step);
        int key = (drip ? 1 << 27 : 0) | layers | h[0] << 4 | h[1] << 9 | h[2] << 14 | h[3] << 19;
        IBakedModel model = MODELS.get(key);
        if (model == null) {
            if (drip) {
                TextureAtlasSprite d = drip();
                if (d == null) {
                    return null;
                }
                model = drips(h, d);
            } else {
                model = steps(h, layers, tex);
            }
            MODELS.put(key, model);
        }
        return model;
    }

    /** Top of the block in each quarter, in sixteenths: [x-z-, x+z-, x-z+, x+z+]. */
    private static int[] heights(IBlockState step) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        try {
            step.func_185908_a(null, BlockPos.field_177992_a, AROUND, boxes, null, true);
        } catch (RuntimeException e) {
            boxes.clear();
        }
        int[] h = new int[4];
        for (int q = 0; q < 4; q++) {
            double cx = (q & 1) == 0 ? 0.25 : 0.75, cz = (q & 2) == 0 ? 0.25 : 0.75, top = 0;
            for (AxisAlignedBB b : boxes) {
                if (b.field_72340_a <= cx && cx <= b.field_72336_d && b.field_72339_c <= cz && cz <= b.field_72334_f) {
                    top = Math.max(top, b.field_72337_e);
                }
            }
            h[q] = top <= 0 ? 8 : (int) Math.round(Math.min(top, 1.0) * 16);
        }
        return h;
    }

    private static IBakedModel steps(int[] h, int layers, TextureAtlasSprite tex) {
        float[] base = new float[4], top = new float[4];
        for (int q = 0; q < 4; q++) {
            base[q] = h[q] / 16F;
            top[q] = Math.max(base[q] + LAYER, layers * LAYER);
        }
        List<BakedQuad> quads = new ArrayList<>();
        for (int q = 0; q < 4; q++) {
            float x0 = (q & 1) * 0.5F, z0 = (q >> 1) * 0.5F, x1 = x0 + 0.5F, z1 = z0 + 0.5F;
            float y0 = base[q], y1 = top[q];
            for (EnumFacing f : SIDES) {
                int n = neighbour(q, f);
                if (n >= 0 && (base[n] >= y1 || base[n] <= y0 && top[n] >= y1)) {
                    continue; // against the high step, or covered by the snow next to it
                }
                quads.add(quad(f, x0, y0, z0, x1, y1, z1, tex, (float) Math.floor(y0) + 1));
            }
        }
        tops(quads, top, tex);
        return model(quads, tex);
    }

    /**
     * The snow's top, quarters at the same height joined into one face: separate quarters leave hairline gaps in the
     * snow at a distance.
     */
    private static void tops(List<BakedQuad> quads, float[] top, TextureAtlasSprite tex) {
        boolean[] done = new boolean[4];
        if (top[0] == top[1] && top[1] == top[2] && top[2] == top[3]) {
            quads.add(quad(EnumFacing.UP, 0, 0, 0, 1, top[0], 1, tex, 0));
            return;
        }
        boolean rows = top[0] == top[1] && top[2] == top[3];
        boolean cols = !rows && top[0] == top[2] && top[1] == top[3];
        for (int q = 0; q < 4; q++) {
            if (done[q]) {
                continue;
            }
            float x0 = (q & 1) * 0.5F, z0 = (q >> 1) * 0.5F, x1 = x0 + 0.5F, z1 = z0 + 0.5F;
            int east = (q & 1) == 0 ? q + 1 : -1, south = (q & 2) == 0 ? q + 2 : -1;
            if (!cols && east >= 0 && !done[east] && top[east] == top[q]) {
                x1 = 1;
                done[east] = true;
            } else if (!rows && south >= 0 && !done[south] && top[south] == top[q]) {
                z1 = 1;
                done[south] = true;
            }
            done[q] = true;
            quads.add(quad(EnumFacing.UP, x0, 0, z0, x1, top[q], z1, tex, 0));
        }
    }

    /** Drips hanging from each step's edge: on the outer sides, and on the riser down to a lower step. */
    private static IBakedModel drips(int[] h, TextureAtlasSprite tex) {
        List<BakedQuad> quads = new ArrayList<>();
        for (int q = 0; q < 4; q++) {
            float x0 = (q & 1) * 0.5F, z0 = (q >> 1) * 0.5F, x1 = x0 + 0.5F, z1 = z0 + 0.5F;
            float b = h[q] / 16F;
            for (EnumFacing f : SIDES) {
                int n = neighbour(q, f);
                float low;
                if (n < 0) {
                    low = Math.max(0, b - 0.5F); // the outer side of the block
                } else if (h[n] < h[q]) {
                    low = h[n] / 16F; // the riser above the lower step
                } else {
                    continue;
                }
                float ax0 = x0, ax1 = x1, az0 = z0, az1 = z1;
                switch (f) {
                    case WEST: ax0 = x0 - OUT; break;
                    case EAST: ax1 = x1 + OUT; break;
                    case NORTH: az0 = z0 - OUT; break;
                    default: az1 = z1 + OUT; break;
                }
                quads.add(quad(f, ax0, low, az0, ax1, b, az1, tex, b));
            }
        }
        return model(quads, tex);
    }

    /** Snow caps: kind 1 fence, 2 wall, 3 pane; key bits 0-3 north, east, south, west connected, 4 a wall's post. */
    private static IBakedModel caps(int kind, int key, TextureAtlasSprite tex) {
        boolean[] side = {(key & 1) != 0, (key & 2) != 0, (key & 4) != 0, (key & 8) != 0};
        boolean post = kind != 2 || (key & 16) != 0; // a wall without its post is a straight one
        List<BakedQuad> quads = new ArrayList<>();
        switch (kind) {
            case 1: // fence: 4-wide post to the top, two 2-wide rails with tops at 15 and 9
                box(quads, tex, 6, 16, 6, 10, 18, 10);
                arms(quads, tex, side, 7, 9, 6, 15, 16);
                arms(quads, tex, side, 7, 9, 6, 9, 10);
                break;
            case 2: // wall: 8-wide post to the top, 6-wide sides 14 high
                if (post) {
                    box(quads, tex, 4, 16, 4, 12, 18, 12);
                    arms(quads, tex, side, 5, 11, 4, 14, 15);
                } else {
                    arms(quads, tex, side, 5, 11, 8, 14, 15);
                }
                break;
            default: // pane: 2 wide, full height
                box(quads, tex, 7, 16, 7, 9, 17, 9);
                arms(quads, tex, side, 7, 9, 7, 16, 17);
                break;
        }
        return model(quads, tex);
    }

    /** Caps along the connected sides, from the post (reach pixels from the edge) to the edge of the block. */
    private static void arms(List<BakedQuad> quads, TextureAtlasSprite tex, boolean[] side, int a, int b, int reach,
            int y0, int y1) {
        if (side[0]) box(quads, tex, a, y0, 0, b, y1, reach);
        if (side[1]) box(quads, tex, 16 - reach, y0, a, 16, y1, b);
        if (side[2]) box(quads, tex, a, y0, 16 - reach, b, y1, 16);
        if (side[3]) box(quads, tex, 0, y0, a, reach, y1, b);
    }

    /** A snow box in pixels, without its bottom. */
    private static void box(List<BakedQuad> quads, TextureAtlasSprite tex, int x0, int y0, int z0, int x1, int y1, int z1) {
        float fx0 = x0 * PX, fy0 = y0 * PX, fz0 = z0 * PX, fx1 = x1 * PX, fy1 = y1 * PX, fz1 = z1 * PX;
        quads.add(quad(EnumFacing.UP, fx0, fy0, fz0, fx1, fy1, fz1, tex, 0));
        for (EnumFacing f : SIDES) {
            quads.add(quad(f, fx0, fy0, fz0, fx1, fy1, fz1, tex, fy1));
        }
    }

    private static IBakedModel model(List<BakedQuad> quads, TextureAtlasSprite tex) {
        return model(quads, tex, true);
    }

    private static IBakedModel model(List<BakedQuad> quads, TextureAtlasSprite tex, boolean ao) {
        Map<EnumFacing, List<BakedQuad>> faces = new EnumMap<>(EnumFacing.class);
        for (EnumFacing f : EnumFacing.values()) {
            faces.put(f, Collections.<BakedQuad>emptyList());
        }
        return new SimpleBakedModel(quads, faces, ao, false, tex, ItemCameraTransforms.field_178357_a,
                ItemOverrideList.field_188022_a);
    }

    /** The quarter next to q in that direction inside the block, or -1. */
    private static int neighbour(int q, EnumFacing f) {
        switch (f) {
            case WEST: return (q & 1) == 1 ? q - 1 : -1;
            case EAST: return (q & 1) == 0 ? q + 1 : -1;
            case NORTH: return (q & 2) == 2 ? q - 2 : -1;
            case SOUTH: return (q & 2) == 0 ? q + 2 : -1;
            default: return -1;
        }
    }

    /**
     * One face of the box, corners in vanilla's order (FaceBakery), item vertex format like baked models. Side faces
     * take the texture's top row at height vTop.
     */
    private static BakedQuad quad(EnumFacing f, float x0, float y0, float z0, float x1, float y1, float z1,
            TextureAtlasSprite tex, float vTop) {
        float[][] v;
        switch (f) {
            case UP: v = new float[][] {{x0, y1, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}}; break;
            case DOWN: v = new float[][] {{x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}}; break;
            case NORTH: v = new float[][] {{x1, y1, z0}, {x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}}; break;
            case SOUTH: v = new float[][] {{x0, y1, z1}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}}; break;
            case WEST: v = new float[][] {{x0, y1, z0}, {x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}}; break;
            default: v = new float[][] {{x1, y1, z1}, {x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}}; break;
        }
        int normal = (f.func_82601_c() * 127 & 255) | (f.func_96559_d() * 127 & 255) << 8 | (f.func_82599_e() * 127 & 255) << 16;
        int[] data = new int[28];
        for (int i = 0; i < 4; i++) {
            float x = v[i][0], y = v[i][1], z = v[i][2], u, w;
            switch (f) {
                case UP: u = x; w = z; break;
                case DOWN: u = x; w = 1 - z; break;
                case NORTH: u = 1 - x; w = vTop - y; break;
                case SOUTH: u = x; w = vTop - y; break;
                case WEST: u = z; w = vTop - y; break;
                default: u = 1 - z; w = vTop - y; break;
            }
            u = Math.min(1, Math.max(0, u));
            w = Math.min(1, Math.max(0, w));
            int o = i * 7;
            data[o] = Float.floatToRawIntBits(x);
            data[o + 1] = Float.floatToRawIntBits(y);
            data[o + 2] = Float.floatToRawIntBits(z);
            data[o + 3] = -1;
            data[o + 4] = Float.floatToRawIntBits(tex.func_94214_a(u * 16));
            data[o + 5] = Float.floatToRawIntBits(tex.func_94207_b(w * 16));
            data[o + 6] = normal;
        }
        return new BakedQuad(data, -1, f, tex, true, DefaultVertexFormats.field_176599_b);
    }
}
