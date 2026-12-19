package p2rcompat.missile;

import java.util.Collections;
import java.util.List;
import javax.vecmath.Matrix4f;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import org.apache.commons.lang3.tuple.Pair;

/**
 * The missile item's model: placed in the hand, the GUI and on the ground exactly as Galacticraft's cargo rocket item
 * (its transforms), but drawn by the item's renderer (Renderer below), so the warhead shows on the cargo bay.
 */
final class MissileItemModel implements IBakedModel {

    private final IBakedModel cargo;

    MissileItemModel(IBakedModel cargo) {
        this.cargo = cargo;
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
        return Collections.emptyList();
    }

    @Override
    public boolean isAmbientOcclusion() {
        return cargo.isAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return cargo.isGui3d();
    }

    @Override
    public boolean isBuiltInRenderer() {
        return true;
    }

    @Override
    public TextureAtlasSprite getParticleTexture() {
        return cargo.getParticleTexture();
    }

    @Override
    public ItemCameraTransforms getItemCameraTransforms() {
        return cargo.getItemCameraTransforms();
    }

    @Override
    public ItemOverrideList getOverrides() {
        return ItemOverrideList.NONE;
    }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
        Pair<? extends IBakedModel, Matrix4f> p = cargo.handlePerspective(type);
        return Pair.of(this, p.getRight());
    }

    /** Draws the missile item: the model already stands where RenderItem put it. */
    static final class Renderer extends TileEntityItemStackRenderer {
        @Override
        public void renderByItem(ItemStack stack) {
            MissileLook.draw(MissileItem.warhead(stack));
        }
    }
}
