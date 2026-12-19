package p2rcompat.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.emissive.EmissiveTextures;

/**
 * Nothirium compiles chunks itself instead of through RenderChunk, so the emissive pass RenderChunkMixin adds never ran.
 * It still draws through BlockRendererDispatcher, where the glow model is applied; this only lets the block into that pass.
 */
@Mixin(targets = "meldexun.nothirium.mc.renderer.chunk.RenderChunkTaskCompile", remap = false)
public abstract class NothiriumEmissiveMixin {

    @Redirect(method = "renderBlockState", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/Block;canRenderInLayer(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/BlockRenderLayer;)Z"))
    private boolean p2rcompat$addEmissivePass(Block block, IBlockState state, BlockRenderLayer layer) {
        return block.canRenderInLayer(state, layer) || EmissiveTextures.needsPass(block, layer);
    }
}
