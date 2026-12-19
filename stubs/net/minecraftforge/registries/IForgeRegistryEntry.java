package net.minecraftforge.registries;

public interface IForgeRegistryEntry<V> {
    public static class Impl<T extends net.minecraftforge.registries.IForgeRegistryEntry<T>> implements net.minecraftforge.registries.IForgeRegistryEntry<T> {
        public net.minecraft.util.ResourceLocation getRegistryName() { return null; }
        public T setRegistryName(java.lang.String a0) { return null; }
        public T setRegistryName(java.lang.String a0, java.lang.String a1) { return null; }
        public T setRegistryName(net.minecraft.util.ResourceLocation a0) { return null; }
    }
}
