package meldexun.nothirium.api.renderer.chunk;

public interface IRenderChunkDispatcher {
    default <T> java.util.concurrent.CompletableFuture<T> runAsync(java.util.function.Supplier<T> a0) { return null; }
}
