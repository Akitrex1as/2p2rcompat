package p2rcompat.mixin;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import meldexun.nothirium.api.renderer.chunk.IRenderChunkDispatcher;
import meldexun.nothirium.renderer.chunk.AbstractRenderChunk;
import meldexun.nothirium.util.SectionPos;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Nothirium's pool takes section builds first come, first served, so the sections around the player (a moving dynamic
 * light, a block just broken) wait behind every far chunk that is loading in. Build the 3x3x3 sections around the
 * camera on two threads of their own instead; everything else stays on Nothirium's pool.
 */
@Mixin(value = AbstractRenderChunk.class, remap = false)
public abstract class NothiriumNearFirstMixin {
    @Unique
    private static final ExecutorService P2R_NEAR = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "2P2R near chunk builder");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY);
        return t;
    });

    @Redirect(method = "compileAsync", at = @At(value = "INVOKE", target = "Lmeldexun/nothirium/api/renderer/chunk/IRenderChunkDispatcher;runAsync(Ljava/util/function/Supplier;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Object> p2rcompat$nearFirst(IRenderChunkDispatcher dispatcher, Supplier<Object> task) {
        Entity view = Minecraft.func_71410_x().func_175606_aa();
        if (view != null) {
            SectionPos pos = ((AbstractRenderChunk) (Object) this).getPos();
            int cx = (int) Math.floor(view.field_70165_t) >> 4;
            int cy = (int) Math.floor(view.field_70163_u + view.func_70047_e()) >> 4;
            int cz = (int) Math.floor(view.field_70161_v) >> 4;
            if (Math.abs(pos.getX() - cx) <= 1 && Math.abs(pos.getY() - cy) <= 1 && Math.abs(pos.getZ() - cz) <= 1) {
                CompletableFuture<Object> f = CompletableFuture.supplyAsync(task, P2R_NEAR);
                f.whenComplete((r, t) -> {
                    if (t != null) {
                        t.printStackTrace();
                    }
                });
                return f;
            }
        }
        return dispatcher.runAsync(task);
    }
}
