package p2rcompat.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.emissive.EmissiveTextures;

/**
 * Celeritas, which Demonica renders chunks with, also compiles them itself: the same as NothiriumEmissiveMixin. Demonica
 * wraps this call too; its mixins come later (priority 1100), so they wrap this redirect and both work.
 */
@Mixin(targets = "org.taumc.celeritas.impl.render.terrain.compile.task.ChunkBuilderMeshingTask", remap = false)
public abstract class CeleritasEmissiveMixin {

    @Redirect(method = "execute(Lorg/embeddedt/embeddium/impl/render/chunk/compile/ChunkBuildContext;Lorg/embeddedt/embeddium/impl/util/task/CancellationToken;)Lorg/embeddedt/embeddium/impl/render/chunk/compile/ChunkBuildOutput;",
            require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/Block;canRenderInLayer(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/BlockRenderLayer;)Z"))
    private boolean p2rcompat$addEmissivePass(Block block, IBlockState state, BlockRenderLayer layer) {
        return block.canRenderInLayer(state, layer) || EmissiveTextures.needsPass(block, layer);
    }
}
