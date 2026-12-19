package p2rcompat.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The End's ambient light is bright, but it has no sky light to wash out a tint. Channels of a coloured
 * source fade at different distances, so the edge of its light turned pure red or green. Light stays neutral there.
 */
@Mixin(targets = "com.sumirelabs.pulsar.rgb.RgbClient", remap = false)
public abstract class PulsarEndTintMixin {
    // Pulsar 0.7.3: tintAbgr(IDDD)I only delegates here, and the Celeritas renderer and particles call this one directly
    @Inject(method = "tintAbgr(IDDD[F)I", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$neutralInEnd(int color, double x, double y, double z, float[] dyn, CallbackInfoReturnable<Integer> cir) {
        WorldClient world = Minecraft.func_71410_x().field_71441_e;
        if (world != null && world.field_73011_w.getDimension() == 1) {
            cir.setReturnValue(color);
        }
    }
}
