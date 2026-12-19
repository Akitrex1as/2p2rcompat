package net.minecraftforge.fml.common.network.simpleimpl;

public class SimpleNetworkWrapper {
    public <REQ extends net.minecraftforge.fml.common.network.simpleimpl.IMessage, REPLY extends net.minecraftforge.fml.common.network.simpleimpl.IMessage> void registerMessage(java.lang.Class<? extends net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler<REQ, REPLY>> a0, java.lang.Class<REQ> a1, int a2, net.minecraftforge.fml.relauncher.Side a3) { }
    public <REQ extends net.minecraftforge.fml.common.network.simpleimpl.IMessage, REPLY extends net.minecraftforge.fml.common.network.simpleimpl.IMessage> void registerMessage(net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler<? super REQ, ? extends REPLY> a0, java.lang.Class<REQ> a1, int a2, net.minecraftforge.fml.relauncher.Side a3) { }
    public void sendTo(net.minecraftforge.fml.common.network.simpleimpl.IMessage a0, net.minecraft.entity.player.EntityPlayerMP a1) { }
    public void sendToAll(net.minecraftforge.fml.common.network.simpleimpl.IMessage a0) { }
    public void sendToServer(net.minecraftforge.fml.common.network.simpleimpl.IMessage a0) { }
}
