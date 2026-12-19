package net.minecraft.server;

public abstract class MinecraftServer implements net.minecraft.command.ICommandSender, java.lang.Runnable, net.minecraft.util.IThreadListener, net.minecraft.profiler.ISnooperInfo {
    public com.google.common.util.concurrent.ListenableFuture<java.lang.Object> func_152344_a(java.lang.Runnable a0) { return null; }
    public boolean func_152345_ab() { return false; }
    public net.minecraft.server.management.PlayerList func_184103_al() { return null; }
    public net.minecraft.world.WorldServer func_71218_a(int a0) { return null; }
    public void func_71267_a(boolean a0) { }
}
