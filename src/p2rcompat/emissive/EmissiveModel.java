package p2rcompat.emissive;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.ForgeHooksClient;

import java.util.ArrayList;
import java.util.List;

/**
 * Stands in for a block's model during the emissive pass: gives the glow of the faces from all passes, and the faces
 * themselves only if the block draws in this pass anyway.
 */
final class EmissiveModel implements IBakedModel {

    private final IBakedModel model;
    private final IBlockState state;
    private final boolean drawsInLayer;

    EmissiveModel(IBakedModel model, IBlockState state) {
        this.model = model;
        this.state = state;
        this.drawsInLayer = state.getBlock().canRenderInLayer(state, EmissiveTextures.LAYER);
    }

    /** getQuads. A model may answer differently in each pass, so every pass of the block is set in turn. */
    @Override
    public List<BakedQuad> getQuads(IBlockState extendedState, EnumFacing side, long rand) {
        Block block = state.getBlock();
        List<BakedQuad> quads = new ArrayList<>();
        try {
            for (BlockRenderLayer layer : BlockRenderLayer.values()) {
                if (!block.canRenderInLayer(state, layer)) {
                    continue;
                }
                ForgeHooksClient.setRenderLayer(layer);
                for (BakedQuad quad : model.getQuads(extendedState, side, rand)) {
                    if (layer == EmissiveTextures.LAYER) {
                        quads.add(quad);
                    }
                    BakedQuad emissive = EmissiveTextures.emissiveQuad(quad);
                    if (emissive != null) {
                        quads.add(emissive);
                    }
                }
            }
        } finally {
            ForgeHooksClient.setRenderLayer(EmissiveTextures.LAYER);
        }
        return quads;
    }

    /** Ambient occlusion would darken the corners of the glow, so a block that is here only to glow has none. */
    @Override
    public boolean isAmbientOcclusion() {
        return drawsInLayer && model.isAmbientOcclusion();
    }

    @Override
    public boolean isAmbientOcclusion(IBlockState state) {
        return drawsInLayer && model.isAmbientOcclusion(state);
    }

    // The rest is the block's own model.

    @Override
    public boolean isGui3d() {
        return model.isGui3d();
    }

    @Override
    public boolean isBuiltInRenderer() {
        return model.isBuiltInRenderer();
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return model.getParticleTexture();
    }

    @Override
    public ItemCameraTransforms getItemCameraTransforms() {
        return model.getItemCameraTransforms();
    }

    @Override
    public ItemOverrideList getOverrides() {
        return model.getOverrides();
    }
}
