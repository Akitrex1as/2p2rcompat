package net.minecraftforge.client.event;

public abstract class RenderPlayerEvent extends net.minecraftforge.event.entity.player.PlayerEvent {
    public static class Post extends net.minecraftforge.client.event.RenderPlayerEvent {
    }
    public static class Pre extends net.minecraftforge.client.event.RenderPlayerEvent {
        public net.minecraft.entity.player.EntityPlayer getEntityPlayer() { return null; }
        public double getX() { return 0; }
        public double getY() { return 0; }
        public double getZ() { return 0; }
    }
}
