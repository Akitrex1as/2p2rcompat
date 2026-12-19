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
    public List<BakedQuad> func_188616_a(IBlockState state, EnumFacing side, long rand) {
        return Collections.emptyList();
    }

    @Override
    public boolean func_177555_b() {
        return cargo.func_177555_b();
    }

    @Override
    public boolean func_177556_c() {
        return cargo.func_177556_c();
    }

    @Override
    public boolean func_188618_c() {
        return true;
    }

    @Override
    public TextureAtlasSprite func_177554_e() {
        return cargo.func_177554_e();
    }

    @Override
    public ItemCameraTransforms func_177552_f() {
        return cargo.func_177552_f();
    }

    @Override
    public ItemOverrideList func_188617_f() {
        return ItemOverrideList.field_188022_a;
    }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
        Pair<? extends IBakedModel, Matrix4f> p = cargo.handlePerspective(type);
        return Pair.of(this, p.getRight());
    }

    /** Draws the missile item: the model already stands where RenderItem put it. */
    static final class Renderer extends TileEntityItemStackRenderer {
        @Override
        public void func_179022_a(ItemStack stack) {
            MissileLook.draw(MissileItem.warhead(stack));
        }
    }
}
