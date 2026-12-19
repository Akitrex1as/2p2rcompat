package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Nothirium builds chunk meshes on a pool of availableProcessors - 2 worker threads, which inherit the priority of the
 * thread that starts them: the client thread, which chibi (LoliASM) raises to 7 (above normal on Windows) while it
 * lowers the integrated server thread to 3 (below normal). With every core busy meshing (joining a world, a big crater
 * to redraw) the server thread then got no CPU for up to two seconds at a time. Meshing can wait a frame; a server tick
 * cannot, so the workers run below normal (LagSampler puts the server thread back up).
 */
@Mixin(targets = "meldexun.nothirium.mc.renderer.chunk.RenderChunkDispatcher$1", remap = false)
public abstract class NothiriumWorkerPriorityMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void p2rcompat$background(CallbackInfo ci) {
        ((Thread) (Object) this).setPriority(Thread.NORM_PRIORITY - 1);
    }
}
