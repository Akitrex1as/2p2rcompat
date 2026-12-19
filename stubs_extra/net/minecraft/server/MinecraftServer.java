package net.minecraft.server;

public abstract class MinecraftServer implements net.minecraft.command.ICommandSender, java.lang.Runnable, net.minecraft.util.IThreadListener, net.minecraft.profiler.ISnooperInfo {
    public com.google.common.util.concurrent.ListenableFuture<java.lang.Object> addScheduledTask(java.lang.Runnable a0) { return null; }
    public boolean isCallingFromMinecraftThread() { return false; }
    public net.minecraft.server.management.PlayerList getPlayerList() { return null; }
    public net.minecraft.world.WorldServer getWorld(int a0) { return null; }
    public void saveAllWorlds(boolean a0) { }
}
