package p2rcompat.mixin.early;

import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** ChunkProviderServer.saveChunkData, private: what saveChunks does for each chunk (stamp the time, write it). */
@Mixin(targets = "net.minecraft.world.gen.ChunkProviderServer", remap = false)
public interface ChunkProviderServerSaveInvoker {

    @Invoker(value = "saveChunkData", remap = false)
    void p2rcompat$saveChunkData(Chunk chunk);
}
