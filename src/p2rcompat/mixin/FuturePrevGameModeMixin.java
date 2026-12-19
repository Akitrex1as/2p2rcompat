package p2rcompat.mixin;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Future MC tells the client its previous game mode (for the F3+F4 switcher) every time the server changes it.
 * SimpleLogin changes the game mode the moment a player joins, before the client has created its player, and Future MC's
 * client handler runs on the network thread and dereferences that missing player: the client then drops the connection
 * ("A fatal error has occurred"). Skip the packet during the first two seconds after a player appears; it only feeds the
 * F3+F4 menu, which the player cannot open that early anyway.
 */
@Mixin(targets = "thedarkcolour.futuremc.network.NetworkHandler", remap = false)
public abstract class FuturePrevGameModeMixin {
    @Inject(method = "sendSetPrevGameMode", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$notWhileJoining(EntityPlayerMP player, GameType type, CallbackInfo ci) {
        if (player.field_70173_aa < 40) {
            ci.cancel();
        }
    }
}
