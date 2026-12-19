package net.minecraft.world;

public class WorldServer extends net.minecraft.world.World implements net.minecraft.util.IThreadListener {
    public com.google.common.util.concurrent.ListenableFuture<java.lang.Object> addScheduledTask(java.lang.Runnable a0) { return null; }
    public net.minecraft.util.math.BlockPos getHeight(net.minecraft.util.math.BlockPos a0) { return null; }
    public boolean canSnowAt(net.minecraft.util.math.BlockPos a0, boolean a1) { return false; }
    public void spawnParticle(net.minecraft.util.EnumParticleTypes a0, double a1, double a2, double a3, int a4, double a5, double a6, double a7, double a8, int... a9) { }
    public void spawnParticle(net.minecraft.util.EnumParticleTypes a0, boolean a1, double a2, double a3, double a4, int a5, double a6, double a7, double a8, double a9, int... a10) { }
    public void spawnParticle(net.minecraft.entity.player.EntityPlayerMP a0, net.minecraft.util.EnumParticleTypes a1, boolean a2, double a3, double a4, double a5, int a6, double a7, double a8, double a9, double a10, int... a11) { }
    public net.minecraft.server.management.PlayerChunkMap getPlayerChunkMap() { return null; }
    public net.minecraft.world.gen.ChunkProviderServer getChunkProvider() { return null; }
    public net.minecraft.world.GameRules getGameRules() { return null; }
    public long getTotalWorldTime() { return 0; }
}
