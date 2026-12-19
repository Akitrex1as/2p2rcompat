package net.minecraftforge.registries;

public interface IForgeRegistry<V extends net.minecraftforge.registries.IForgeRegistryEntry<V>> extends java.lang.Iterable<V> {
    default boolean containsKey(net.minecraft.util.ResourceLocation a0) { return false; }
    default java.util.Set<net.minecraft.util.ResourceLocation> getKeys() { return null; }
    default V getValue(net.minecraft.util.ResourceLocation a0) { return null; }
    default java.util.Collection<V> getValuesCollection() { return null; }
    default void register(V a0) { }
}
