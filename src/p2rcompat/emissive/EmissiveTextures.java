package p2rcompat.emissive;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import p2rcompat.shader.PlanetSky;

/**
 * Draws the OptiFine-format emissive textures (texture_e.png) of resource packs on placed blocks: OptiFine itself does
 * not work in this pack. The glow is a second copy of the block's faces, drawn bright in the cutout pass.
 *
 * <p>The way of a texture: TextureMapMixin stitches what {@link #collect} finds; RenderChunkMixin,
 * NothiriumEmissiveMixin and CeleritasEmissiveMixin let glowing blocks into the cutout pass ({@link #needsPass}); there BlockRendererDispatcherMixin
 * swaps their model for an {@link EmissiveModel} ({@link #wrap}).
 *
 * <p>The maps are concurrent because chunks are built on several threads.
 */
public final class EmissiveTextures {

    /** The pass the glow is drawn in. */
    public static final BlockRenderLayer LAYER = BlockRenderLayer.CUTOUT_MIPPED;

    /** Light level 15 as a lightmap coordinate: sky light in the upper half, block light in the lower. */
    private static final int FULL_BRIGHT = 240 << 16 | 240;
    /** Ints per vertex of DefaultVertexFormats.BLOCK: x, y, z, colour, u, v, light. */
    static final int BLOCK_STRIDE = 7;
    private static final int WHITE = -1;
    /**
     * Shaders work out the light themselves and would leave the glow dark in a cave. For them the opacity of the vertices
     * carries the light level: 200 + 3 * level, a value no other block face has. PackEdits reads it and makes it opaque.
     */
    private static final int GLOW_MARK = 200, GLOW_MARK_STEP = 3;
    private static final Pattern LIGHT_LEVEL = Pattern.compile("\"emissive\"\\s*:\\s*\\{[^}]*\"light\"\\s*:\\s*(\\d+)");

    /** Every list of quads a model has: null holds the faces that no neighbour can hide. */
    static final EnumFacing[] SIDES = {
            null, EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST
    };

    /** Sprite name -> name of its emissive sprite. */
    private static final Map<String, String> EMISSIVE_NAMES = new ConcurrentHashMap<>();
    /** Sprite name -> light level 0-15, only for the textures that set one. */
    private static final Map<String, Integer> LIGHT = new ConcurrentHashMap<>();
    /** Blocks already scanned -> whether they glow. */
    private static final Map<Block, Boolean> GLOWING_BLOCKS = new ConcurrentHashMap<>();

    private EmissiveTextures() {
    }

    /** Finds which of the atlas sprites have an emissive texture, and returns those textures to stitch. */
    public static List<ResourceLocation> collect(Iterable<String> sprites, IResourceManager resources) {
        EMISSIVE_NAMES.clear();
        GLOWING_BLOCKS.clear();
        LIGHT.clear();
        LitModel.forget();

        Map<String, String> suffixes = new HashMap<>();
        List<ResourceLocation> found = new ArrayList<>();
        for (String name : sprites) {
            ResourceLocation sprite = new ResourceLocation(name);
            String domain = sprite.getNamespace();
            String suffix = suffixes.get(domain);
            if (suffix == null) {
                suffix = readSuffix(domain, resources);
                suffixes.put(domain, suffix);
            }
            if (suffix.isEmpty() || sprite.getPath().endsWith(suffix)) {
                continue;
            }
            String path = sprite.getPath() + suffix;
            if (!exists(new ResourceLocation(domain, "textures/" + path + ".png"), resources)) {
                continue;
            }
            EMISSIVE_NAMES.put(name, domain + ":" + path);
            found.add(new ResourceLocation(domain, path));
            Integer light = readLight(new ResourceLocation(domain, "textures/" + path + ".png.mcmeta"), resources);
            if (light != null) {
                LIGHT.put(name, light);
            }
        }
        System.out.println("[2P2Rcompat] Found " + found.size() + " emissive textures");
        return found;
    }

    /** The ending of emissive texture names in a resource domain, usually "_e"; empty when the domain has none. */
    private static String readSuffix(String domain, IResourceManager resources) {
        for (String folder : new String[]{"optifine", "mcpatcher"}) {
            ResourceLocation file = new ResourceLocation(domain, folder + "/emissive.properties");
            try (IResource resource = resources.getResource(file)) {
                Properties properties = new Properties();
                properties.load(resource.getInputStream());
                return properties.getProperty("suffix.emissive", "").trim();
            } catch (IOException ignored) {
                // no such file in this folder
            }
        }
        return "";
    }

    /**
     * The glow's light level from {"emissive": {"light": n}} in the texture's .mcmeta, or null. It is a minimum: Forge
     * takes the larger of it and the light of the world, so it never darkens a block.
     */
    private static Integer readLight(ResourceLocation file, IResourceManager resources) {
        try (IResource resource = resources.getResource(file)) {
            Scanner scanner = new Scanner(resource.getInputStream(), "UTF-8").useDelimiter("\\A");   // the whole file
            Matcher matcher = LIGHT_LEVEL.matcher(scanner.hasNext() ? scanner.next() : "");
            if (!matcher.find()) {
                return null;
            }
            return Math.max(0, Math.min(15, Integer.parseInt(matcher.group(1))));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean exists(ResourceLocation file, IResourceManager resources) {
        try (IResource ignored = resources.getResource(file)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Whether the block must also be drawn in this pass because of its glow. Asked for every block of a chunk. */
    public static boolean needsPass(Block block, BlockRenderLayer layer) {
        return layer == LAYER && hasEmissive(block);
    }

    /** The model to draw a placed block with in the current pass. */
    public static IBakedModel wrap(IBlockState state, IBakedModel model) {
        if (MinecraftForgeClient.getRenderLayer() == LAYER && hasEmissive(state.getBlock())) {
            return new EmissiveModel(model, state);
        }
        return model;
    }

    /** Rendering uses the actual state of the block, so any glowing state marks the whole block. */
    private static boolean hasEmissive(Block block) {
        if (EMISSIVE_NAMES.isEmpty()) {
            return false;
        }
        Boolean known = GLOWING_BLOCKS.get(block);
        if (known == null) {
            known = scan(block);
            GLOWING_BLOCKS.put(block, known);
        }
        return known;
    }

    private static boolean scan(Block block) {
        BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
        BlockRenderLayer previous = MinecraftForgeClient.getRenderLayer();
        try {
            List<IBlockState> states = block.getBlockState().getValidStates();
            for (IBlockState state : states) {
                if (state.getRenderType() == EnumBlockRenderType.MODEL
                        && hasEmissive(block, state, dispatcher.getModelForState(state))) {
                    return true;
                }
            }
            return false;
        } finally {
            ForgeHooksClient.setRenderLayer(previous);
        }
    }

    private static boolean hasEmissive(Block block, IBlockState state, IBakedModel model) {
        for (BlockRenderLayer layer : BlockRenderLayer.values()) {
            if (!block.canRenderInLayer(state, layer)) {
                continue;
            }
            ForgeHooksClient.setRenderLayer(layer);
            for (EnumFacing side : SIDES) {
                try {
                    for (BakedQuad quad : model.getQuads(state, side, 0L)) {
                        if (emissiveSprite(quad.getSprite()) != null) {
                            return true;
                        }
                    }
                } catch (RuntimeException ignored) {
                    // some models need the extended state they only get in the world
                }
            }
        }
        return false;
    }

    private static TextureAtlasSprite emissiveSprite(TextureAtlasSprite sprite) {
        if (sprite == null) {
            return null;
        }
        String name = EMISSIVE_NAMES.get(sprite.getIconName());
        return name == null ? null : Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(name);
    }

    /** The opacity that tells the shaders a light level, in its place in a vertex colour. */
    static int glowMark(int level) {
        return GLOW_MARK + GLOW_MARK_STEP * level << 24;
    }

    /** The glowing copy of a quad, or null when its texture has no emissive part. */
    static BakedQuad emissiveQuad(BakedQuad quad) {
        TextureAtlasSprite sprite = quad.getSprite();
        TextureAtlasSprite emissive = emissiveSprite(sprite);
        if (emissive == null) {
            return null;
        }
        VertexFormat format = quad.getFormat();
        int stride = format.getIntegerSize();
        int uv = format.getUvOffsetById(0) / 4;   // bytes -> ints
        int[] from = quad.getVertexData();
        int[] to = new int[BLOCK_STRIDE * 4];
        Integer level = LIGHT.get(sprite.getIconName());
        int light = level == null ? FULL_BRIGHT : level * 16 << 16 | level * 16;
        int colour = WHITE;
        if (PlanetSky.readsGlowMarks()) {
            colour = glowMark(level == null ? 15 : level) | 0xFFFFFF;
        }
        for (int vertex = 0; vertex < 4; vertex++) {
            int in = vertex * stride;
            int out = vertex * BLOCK_STRIDE;
            to[out] = from[in];
            to[out + 1] = from[in + 1];
            to[out + 2] = from[in + 2];
            to[out + 3] = colour;
            // place in the atlas -> place inside the sprite -> the same place inside the emissive sprite
            float u = sprite.getUnInterpolatedU(Float.intBitsToFloat(from[in + uv]));
            float v = sprite.getUnInterpolatedV(Float.intBitsToFloat(from[in + uv + 1]));
            to[out + 4] = Float.floatToRawIntBits(emissive.getInterpolatedU(u));
            to[out + 5] = Float.floatToRawIntBits(emissive.getInterpolatedV(v));
            to[out + 6] = light;
        }
        return new BakedQuad(to, -1, quad.getFace(), emissive, false, DefaultVertexFormats.BLOCK);
    }
}
