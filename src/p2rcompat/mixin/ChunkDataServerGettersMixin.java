package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Pulsar's RGB lighting mode sends a colour packet after every chunk packet and reads the chunk position with
 * SPacketChunkData.getChunkX()/getChunkZ(). Vanilla marks both getters client-only, so a dedicated server strips them
 * and crashes with NoSuchMethodError as soon as a player starts loading chunks. This adds them back on the server only
 * (registered in the "server" list); the client keeps its own copies.
 */
@Mixin(targets = "net.minecraft.network.play.server.SPacketChunkData", remap = false)
public abstract class ChunkDataServerGettersMixin {
    @Shadow private int chunkX;
    @Shadow private int chunkZ;

    /** getChunkX */
    public int getChunkX() {
        return this.chunkX;
    }

    /** getChunkZ */
    public int getChunkZ() {
        return this.chunkZ;
    }
}
