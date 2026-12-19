package net.minecraftforge.fml.relauncher;

public enum Side {
    CLIENT, SERVER;
    public boolean isClient() { return false; }
}
