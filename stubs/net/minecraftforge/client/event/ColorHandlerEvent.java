package net.minecraftforge.client.event;

public abstract class ColorHandlerEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public static class Item extends net.minecraftforge.client.event.ColorHandlerEvent {
        public net.minecraft.client.renderer.color.ItemColors getItemColors() { return null; }
    }
}
