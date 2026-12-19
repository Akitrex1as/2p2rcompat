package net.minecraftforge.fml.common;

public interface ModContainer {
    default java.lang.Object getMod() { return null; }
    default java.io.File getSource() { return null; }
}
