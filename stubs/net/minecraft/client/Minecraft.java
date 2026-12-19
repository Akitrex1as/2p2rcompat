package net.minecraft.client;

public class Minecraft implements net.minecraft.util.IThreadListener, net.minecraft.profiler.ISnooperInfo {
    public java.io.File gameDir;
    public net.minecraft.client.entity.EntityPlayerSP player;
    public net.minecraft.client.multiplayer.WorldClient world;
    public net.minecraft.client.gui.GuiScreen currentScreen;
    public net.minecraft.client.gui.FontRenderer fontRenderer;
    public net.minecraft.client.settings.GameSettings gameSettings;
    public net.minecraft.client.renderer.texture.TextureManager getTextureManager() { return null; }
    public net.minecraft.client.resources.IResourceManager getResourceManager() { return null; }
    public net.minecraft.client.multiplayer.ServerData getCurrentServerData() { return null; }
    public void displayGuiScreen(net.minecraft.client.gui.GuiScreen a0) { }
    public net.minecraft.client.shader.Framebuffer getFramebuffer() { return null; }
    public boolean isGamePaused() { return false; }
    public net.minecraft.client.network.NetHandlerPlayClient getConnection() { return null; }
    public net.minecraft.client.renderer.texture.TextureMap getTextureMapBlocks() { return null; }
    public net.minecraft.client.audio.SoundHandler getSoundHandler() { return null; }
    public <V> com.google.common.util.concurrent.ListenableFuture<V> addScheduledTask(java.util.concurrent.Callable<V> a0) { return null; }
    public com.google.common.util.concurrent.ListenableFuture<java.lang.Object> addScheduledTask(java.lang.Runnable a0) { return null; }
    public boolean isCallingFromMinecraftThread() { return false; }
    public net.minecraft.client.renderer.RenderItem getRenderItem() { return null; }
    public net.minecraft.client.renderer.BlockRendererDispatcher getBlockRendererDispatcher() { return null; }
    public net.minecraft.entity.Entity getRenderViewEntity() { return null; }
    public static boolean isAmbientOcclusionEnabled() { return false; }
    public net.minecraft.server.integrated.IntegratedServer getIntegratedServer() { return null; }
    public static net.minecraft.client.Minecraft getMinecraft() { return null; }
}
