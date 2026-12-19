package net.minecraftforge.fml.common.gameevent;

public class TickEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public net.minecraftforge.fml.common.gameevent.TickEvent.Phase phase;
    public static class ClientTickEvent extends net.minecraftforge.fml.common.gameevent.TickEvent {
        public net.minecraftforge.fml.common.gameevent.TickEvent.Phase phase;
    }
    public static enum Phase {
        START, END;
    }
    public static class PlayerTickEvent extends net.minecraftforge.fml.common.gameevent.TickEvent {
        public net.minecraftforge.fml.common.gameevent.TickEvent.Phase phase;
        public net.minecraft.entity.player.EntityPlayer player;
    }
    public static class ServerTickEvent extends net.minecraftforge.fml.common.gameevent.TickEvent {
        public net.minecraftforge.fml.common.gameevent.TickEvent.Phase phase;
    }
    public static class WorldTickEvent extends net.minecraftforge.fml.common.gameevent.TickEvent {
        public net.minecraftforge.fml.common.gameevent.TickEvent.Phase phase;
        public net.minecraft.world.World world;
    }
}
