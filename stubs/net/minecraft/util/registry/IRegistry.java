package net.minecraft.util.registry;

public interface IRegistry<K, V> extends java.lang.Iterable<V> {
    default V func_82594_a(K a0) { return null; }
    default void func_82595_a(K a0, V a1) { }
}
