package net.minecraftforge.common;

public class ForgeChunkManager {
    public static void forceChunk(net.minecraftforge.common.ForgeChunkManager.Ticket a0, net.minecraft.util.math.ChunkPos a1) { }
    public static void releaseTicket(net.minecraftforge.common.ForgeChunkManager.Ticket a0) { }
    public static net.minecraftforge.common.ForgeChunkManager.Ticket requestTicket(java.lang.Object a0, net.minecraft.world.World a1, net.minecraftforge.common.ForgeChunkManager.Type a2) { return null; }
    public static void setForcedChunkLoadingCallback(java.lang.Object a0, net.minecraftforge.common.ForgeChunkManager.LoadingCallback a1) { }
    public static interface LoadingCallback {
        default void ticketsLoaded(java.util.List<net.minecraftforge.common.ForgeChunkManager.Ticket> a0, net.minecraft.world.World a1) { }
    }
    public static class Ticket {
        public net.minecraft.world.World world;
        public net.minecraft.nbt.NBTTagCompound getModData() { return null; }
    }
    public static enum Type {
        NORMAL, ENTITY;
    }
}
