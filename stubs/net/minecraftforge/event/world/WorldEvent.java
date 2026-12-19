package net.minecraftforge.event.world;

public class WorldEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public net.minecraft.world.World getWorld() { return null; }
    public static class Unload extends net.minecraftforge.event.world.WorldEvent {
        public net.minecraft.world.World getWorld() { return null; }
    }
}
