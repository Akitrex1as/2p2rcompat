package net.minecraftforge.client.event;

public abstract class RenderPlayerEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public net.minecraft.entity.player.EntityPlayer getEntityPlayer() { return null; }
    public float getPartialRenderTick() { return 0; }
    public double getX() { return 0; }
    public double getY() { return 0; }
    public double getZ() { return 0; }
    public static class Pre extends RenderPlayerEvent { }
    public static class Post extends RenderPlayerEvent { }
}
