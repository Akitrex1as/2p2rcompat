package net.minecraftforge.fml.common.gameevent;

public class PlayerEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public static class PlayerLoggedInEvent extends net.minecraftforge.fml.common.gameevent.PlayerEvent {
        public net.minecraft.entity.player.EntityPlayer player;
    }
}
