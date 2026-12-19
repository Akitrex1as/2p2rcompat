package p2rcompat.mixin;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** GalaxySpace's own jetpack lift (straight up while jump is held) is replaced by JetpackFlight. */
@Mixin(targets = "galaxyspace.core.events.GSClientTickHandler", remap = false)
public abstract class JetpackKeysMixin {

    @Inject(method = "parseKeybindings", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$replaced(EntityPlayer player, CallbackInfo ci) {
        ci.cancel();
    }
}
