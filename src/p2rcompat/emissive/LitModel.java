package p2rcompat.emissive;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;
import p2rcompat.shader.PlanetSky;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The connected textures mod (CTM) lets a texture ask for light of its own: gems in ore, powered rails, repeaters. It writes
 * the light into the vertices, where shaders take it for the light of the world and leave the faces nearly as dark as the
 * stone around. While shaders are on, such faces get the same mark as our emissive textures, see EmissiveTextures.
 */
public final class LitModel extends WrappedModel {

    /** Block -> a bit for every layer in which it has faces with light of their own. */
    private static final Map<Block, Integer> LIT_LAYERS = new ConcurrentHashMap<>();

    private LitModel(IBakedModel model) {
        super(model);
    }

    /** New textures: the blocks have to be looked through again. */
    static void forget() {
        LIT_LAYERS.clear();
    }

    /** The model to draw a placed block with in the current layer; asked for every block of a chunk. */
    public static IBakedModel wrap(IBlockState state, IBakedModel model) {
        if (!PlanetSky.readsGlowMarks()) {
            return model;
        }
        BlockRenderLayer layer = MinecraftForgeClient.getRenderLayer();
        // among the see-through blocks the mark would be taken for opacity
        if (layer == null || layer == BlockRenderLayer.TRANSLUCENT) {
            return model;
        }
        Integer lit = LIT_LAYERS.get(state.getBlock());
        if (lit == null) {
            lit = scan(state.getBlock());
            LIT_LAYERS.put(state.getBlock(), lit);
        }
        return (lit & 1 << layer.ordinal()) != 0 ? new LitModel(model) : model;
    }

    private static int scan(Block block) {
        BlockRendererDispatcher dispatcher = Minecraft.getMinecraft().getBlockRendererDispatcher();
        BlockRenderLayer previous = MinecraftForgeClient.getRenderLayer();
        int lit = 0;
        try {
            for (IBlockState state : block.getBlockState().getValidStates()) {
                if (state.getRenderType() != EnumBlockRenderType.MODEL) {
                    continue;
                }
                IBakedModel model = dispatcher.getModelForState(state);
                for (BlockRenderLayer layer : BlockRenderLayer.values()) {
                    int bit = 1 << layer.ordinal();
                    if ((lit & bit) == 0 && block.canRenderInLayer(state, layer)) {
                        ForgeHooksClient.setRenderLayer(layer);
                        if (hasLight(model, state)) {
                            lit |= bit;
                        }
                    }
                }
            }
        } finally {
            ForgeHooksClient.setRenderLayer(previous);
        }
        return lit;
    }

    private static boolean hasLight(IBakedModel model, IBlockState state) {
        for (EnumFacing side : EmissiveTextures.SIDES) {
            try {
                for (BakedQuad quad : model.getQuads(state, side, 0L)) {
                    if (level(quad) > 0) {
                        return true;
                    }
                }
            } catch (RuntimeException ignored) {
                // some models need the extended state they only get in the world
            }
        }
        return false;
    }

    /** The light level 0-15 the face asks for; other formats of vertices have no place for it. */
    static int level(BakedQuad quad) {
        if (quad.getFormat() != DefaultVertexFormats.BLOCK) {
            return 0;
        }
        // the last int of a vertex: sky light in the upper half, block light in the lower, 16 for each level, give or take rounding
        int light = quad.getVertexData()[EmissiveTextures.BLOCK_STRIDE - 1];
        return Math.min(15, Math.max(light >>> 16, light & 0xFFFF) + 8 >> 4);
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState extendedState, EnumFacing side, long rand) {
        List<BakedQuad> quads = new ArrayList<>();
        for (BakedQuad quad : model.getQuads(extendedState, side, rand)) {
            int level = level(quad);
            quads.add(level > 0 ? marked(quad, level) : quad);
        }
        return quads;
    }

    private static BakedQuad marked(BakedQuad quad, int level) {
        int[] data = quad.getVertexData().clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            int colour = vertex * EmissiveTextures.BLOCK_STRIDE + 3;
            data[colour] = EmissiveTextures.glowMark(level) | data[colour] & 0xFFFFFF;
        }
        return new BakedQuad(data, quad.getTintIndex(), quad.getFace(), quad.getSprite(), false, DefaultVertexFormats.BLOCK);
    }

    /** The shader pack gets the shade of corners in the same number as the mark, so there must be none. */
    @Override
    public boolean isAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isAmbientOcclusion(IBlockState state) {
        return false;
    }
}
