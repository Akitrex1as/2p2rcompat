package net.minecraft.world.storage;

public interface ISaveHandler {
    default java.io.File getWorldDirectory() { return null; }
}
