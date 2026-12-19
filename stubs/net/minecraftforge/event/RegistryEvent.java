package net.minecraftforge.event;

public class RegistryEvent<T extends net.minecraftforge.registries.IForgeRegistryEntry<T>> extends net.minecraftforge.fml.common.eventhandler.GenericEvent<T> implements net.minecraftforge.fml.common.eventhandler.IContextSetter {
    public static class Register<T extends net.minecraftforge.registries.IForgeRegistryEntry<T>> extends net.minecraftforge.event.RegistryEvent<T> {
        public net.minecraftforge.registries.IForgeRegistry<T> getRegistry() { return null; }
    }
}
