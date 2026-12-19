package p2rcompat.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockRenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.emissive.EmissiveTextures;

/**
 * Lets blocks with emissive textures into the pass their glow is drawn in (rebuildChunk), see EmissiveTextures.
 * Nothirium builds chunks without this class; NothiriumEmissiveMixin does the same there.
 */
@Mixin(value = RenderChunk.class, remap = false)
public abstract class RenderChunkMixin {

    @Redirect(method = "func_178581_b", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/Block;canRenderInLayer(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/BlockRenderLayer;)Z"))
    private boolean p2rcompat$addEmissivePass(Block block, IBlockState state, BlockRenderLayer layer) {
        return block.canRenderInLayer(state, layer) || EmissiveTextures.needsPass(block, layer);
    }
}
