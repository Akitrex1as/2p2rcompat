package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.IBakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.emissive.EmissiveTextures;
import p2rcompat.emissive.LitModel;
import p2rcompat.shader.MovedModel;

/**
 * Draws placed blocks (renderBlock) with the glowing model during the emissive pass, see EmissiveTextures, and in the layer a
 * shader pack moved them to, see MovedModel. Faces that bring their own light glow under shaders, see LitModel.
 */
@Mixin(value = BlockRendererDispatcher.class, remap = false)
public abstract class BlockRendererDispatcherMixin {

    @Redirect(method = "renderBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/BlockRendererDispatcher;getModelForState(Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/client/renderer/block/model/IBakedModel;"))
    private IBakedModel p2rcompat$wrapModel(BlockRendererDispatcher dispatcher, IBlockState state) {
        return LitModel.wrap(state, EmissiveTextures.wrap(state, MovedModel.wrap(state, dispatcher.getModelForState(state))));
    }
}
