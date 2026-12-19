package net.minecraftforge.fml.common.network.simpleimpl;

public class SimpleNetworkWrapper {
    public void sendTo(net.minecraftforge.fml.common.network.simpleimpl.IMessage a0, net.minecraft.entity.player.EntityPlayerMP a1) { }
    public void sendToServer(net.minecraftforge.fml.common.network.simpleimpl.IMessage a0) { }
    public <REQ extends IMessage, REPLY extends IMessage> void registerMessage(Class<? extends IMessageHandler<REQ, REPLY>> a0, Class<REQ> a1, int a2, net.minecraftforge.fml.relauncher.Side a3) { }
    public void sendToAll(net.minecraftforge.fml.common.network.simpleimpl.IMessage a0) { }
}
