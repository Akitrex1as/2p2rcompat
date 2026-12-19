package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.IBakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.emissive.EmissiveTextures;

@Mixin(
   value = {BlockRendererDispatcher.class},
   remap = false
)
public abstract class BlockRendererDispatcherMixin {
   @Redirect(
      method = {"func_175018_a"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/BlockRendererDispatcher;func_184389_a(Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/client/renderer/block/model/IBakedModel;"
      )}
   )
   private IBakedModel p2rcompat$wrapModel(BlockRendererDispatcher var1, IBlockState var2) {
      return EmissiveTextures.wrap(var2, var1.func_184389_a(var2));
   }
}
