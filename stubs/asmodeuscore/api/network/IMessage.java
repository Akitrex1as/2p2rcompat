package asmodeuscore.api.network;

public interface IMessage {
    default void handleClientSide(net.minecraft.entity.player.EntityPlayer a0) { }
}
