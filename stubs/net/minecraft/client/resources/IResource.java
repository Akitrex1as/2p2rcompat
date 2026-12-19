package net.minecraft.client.resources;

public interface IResource extends java.io.Closeable {
    default void close() { }
    default java.io.InputStream func_110527_b() { return null; }
}
