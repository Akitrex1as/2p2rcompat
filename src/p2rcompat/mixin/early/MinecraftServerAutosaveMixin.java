package p2rcompat.mixin.early;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.AutoSaveSpread;

/** The autosave every 900 ticks (not the full saves on pause, /save-all or shutdown) writes its chunks over several
 * ticks: AutoSaveSpread. */
@Mixin(targets = "net.minecraft.server.MinecraftServer", remap = false)
public abstract class MinecraftServerAutosaveMixin {

    @Redirect(method = "func_71217_p", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;func_71267_a(Z)V"))
    private void p2rcompat$spreadAutosave(MinecraftServer server, boolean silent) {
        AutoSaveSpread.periodic(server, silent);
    }
}
