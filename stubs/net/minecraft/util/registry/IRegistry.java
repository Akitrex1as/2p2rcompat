package net.minecraft.util.registry;

public interface IRegistry<K, V> extends java.lang.Iterable<V> {
    default V getObject(K a0) { return null; }
    default void putObject(K a0, V a1) { }
}
