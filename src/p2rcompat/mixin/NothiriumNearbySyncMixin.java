package p2rcompat.mixin;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import meldexun.nothirium.api.renderer.chunk.IRenderChunkDispatcher;
import meldexun.nothirium.renderer.chunk.AbstractRenderChunk;
import meldexun.nothirium.util.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.NothiriumUrgent;

/**
 * Nothirium rebuilds every changed section on worker threads, so a block the player breaks or places stays as it was
 * for a few frames and can leave a hole until the neighbouring section catches up. Vanilla rebuilds the sections of the
 * player's own block changes at once; do the same, and leave everything else (redstone, fluids, server updates) async.
 */
@Mixin(value = AbstractRenderChunk.class, remap = false)
public abstract class NothiriumNearbySyncMixin {
    @Redirect(method = "compileAsync", at = @At(value = "INVOKE", target = "Lmeldexun/nothirium/api/renderer/chunk/IRenderChunkDispatcher;runAsync(Ljava/util/function/Supplier;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Object> p2rcompat$urgentNow(IRenderChunkDispatcher dispatcher, Supplier<Object> task) {
        SectionPos pos = ((AbstractRenderChunk) (Object) this).getPos();
        if (NothiriumUrgent.take(pos.getX(), pos.getY(), pos.getZ())) {
            return CompletableFuture.completedFuture(task.get());
        }
        return dispatcher.runAsync(task);
    }
}
