package p2rcompat.mixin;

import net.minecraft.client.renderer.RenderItem;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import p2rcompat.emissive.LitItemModel;

/** Faces of an item that bring their own light glow under shaders, see LitItemModel. */
@Mixin(value = RenderItem.class, remap = false)
public abstract class LitItemMixin {

    @ModifyVariable(method = "renderModel(Lnet/minecraft/client/renderer/block/model/IBakedModel;ILnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"), argsOnly = true)
    private IBakedModel p2rcompat$lit(IBakedModel model, IBakedModel same, int colour, ItemStack stack) {
        // the glint of an enchanted item comes here without the item
        return stack.isEmpty() ? model : LitItemModel.wrap(model);
    }
}
