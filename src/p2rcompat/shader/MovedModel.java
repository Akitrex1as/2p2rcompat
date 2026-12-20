package p2rcompat.shader;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;
import p2rcompat.emissive.WrappedModel;

import java.util.ArrayList;
import java.util.List;

/**
 * A shader pack may draw a block in another layer than the game does: Complementary puts glass, glass panes and the beacon
 * among the see-through blocks. The connected textures mod (CTM) gives the faces of a model only in the layers it knows, so
 * these blocks had none in the new one and were invisible. Here the faces of all the block's own layers are drawn in it.
 */
public final class MovedModel extends WrappedModel {

    private static final BlockRenderLayer[] LAYERS = BlockRenderLayer.values();

    private final IBlockState state;

    private MovedModel(IBakedModel model, IBlockState state) {
        super(model);
        this.state = state;
    }

    /** The model to draw a placed block with in the current layer; asked for every block of a chunk. */
    public static IBakedModel wrap(IBlockState state, IBakedModel model) {
        BlockRenderLayer moved = Shaders.movedTo(state.getBlock());
        return moved != null && moved == MinecraftForgeClient.getRenderLayer() ? new MovedModel(model, state) : model;
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState extendedState, EnumFacing side, long rand) {
        BlockRenderLayer current = MinecraftForgeClient.getRenderLayer();
        List<BakedQuad> quads = new ArrayList<>();
        try {
            for (BlockRenderLayer layer : LAYERS) {
                if (state.getBlock().canRenderInLayer(state, layer)) {
                    ForgeHooksClient.setRenderLayer(layer);
                    quads.addAll(model.getQuads(extendedState, side, rand));
                }
            }
        } finally {
            ForgeHooksClient.setRenderLayer(current);
        }
        return quads;
    }
}
