package p2rcompat.mixin;

import java.util.concurrent.CompletableFuture;
import meldexun.nothirium.renderer.chunk.AbstractRenderChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nothirium cancels a section's running mesh build whenever the section is marked dirty again and queues a new one at
 * the back of the pool. Dynamic lights re-mark the sections around a moving light every 50 ms, so with any backlog the
 * build never finishes and the light only catches up once the player stops. Let a running build finish (the section
 * stays dirty and is rebuilt on the first frame after it), and don't throw away a finished build's pending upload.
 */
@Mixin(value = AbstractRenderChunk.class, remap = false)
public abstract class NothiriumNoRestartMixin {
    @Shadow private boolean dirty;
    @Shadow private CompletableFuture<?> lastCompileTaskResult;

    @Inject(method = "compileAsync", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$waitForRunning(CallbackInfo ci) {
        if (this.dirty && this.lastCompileTaskResult != null && !this.lastCompileTaskResult.isDone()) {
            ci.cancel();
        }
    }

    @Redirect(method = "compileAsync", at = @At(value = "INVOKE", target = "Lmeldexun/nothirium/renderer/chunk/AbstractRenderChunk;cancelTask()V"))
    private void p2rcompat$keepFinished(AbstractRenderChunk self) {
        // the previous build is done; its upload is already queued ahead of the new one, so let it land
    }
}
