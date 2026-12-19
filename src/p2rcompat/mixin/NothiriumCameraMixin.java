package p2rcompat.mixin;

import meldexun.nothirium.api.renderer.chunk.IRenderChunkProvider;
import meldexun.renderlib.util.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.NothiriumUrgent;

/**
 * Part of the switched-off experiment with rebuilding the player's own block changes at once (NothiriumUrgent): tells it
 * that a new frame begins. Not listed in mixins.2p2rcompat.json, so it does nothing.
 */
@Mixin(targets = "meldexun.nothirium.renderer.chunk.AbstractChunkRenderer", remap = false)
public abstract class NothiriumCameraMixin {

    @Inject(method = "setup", at = @At("HEAD"))
    private void p2rcompat$frame(IRenderChunkProvider<?> provider, double x, double y, double z, Frustum frustum, int frame, CallbackInfo ci) {
        NothiriumUrgent.frame();
    }
}
