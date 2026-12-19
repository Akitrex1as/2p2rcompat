package net.minecraftforge.fml.common.network.simpleimpl;

public interface IMessageHandler<REQ extends net.minecraftforge.fml.common.network.simpleimpl.IMessage, REPLY extends net.minecraftforge.fml.common.network.simpleimpl.IMessage> {
    default REPLY onMessage(REQ a0, net.minecraftforge.fml.common.network.simpleimpl.MessageContext a1) { return null; }
}
