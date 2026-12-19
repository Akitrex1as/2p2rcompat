package net.minecraft.client.resources;

public interface IResource extends java.io.Closeable {
    default void close() { }
    default java.io.InputStream getInputStream() { return null; }
}
