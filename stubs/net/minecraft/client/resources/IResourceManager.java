package net.minecraft.client.resources;

public interface IResourceManager {
    default net.minecraft.client.resources.IResource getResource(net.minecraft.util.ResourceLocation a0) throws java.io.IOException { return null; }
}
