package p2rcompat.mixin.early;

import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.ChunkProviderServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.AutoSaveSpread;

/** WorldServer.saveAllChunks: during the periodic autosave its chunks are queued instead of written at once. */
@Mixin(targets = "net.minecraft.world.WorldServer", remap = false)
public abstract class WorldServerAutosaveMixin {

    @Redirect(method = "func_73044_a", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/gen/ChunkProviderServer;func_186027_a(Z)Z"))
    private boolean p2rcompat$queueChunks(ChunkProviderServer provider, boolean all) {
        return AutoSaveSpread.saveChunks((WorldServer) (Object) this, provider, all);
    }
}
