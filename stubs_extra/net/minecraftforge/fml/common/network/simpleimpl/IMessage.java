package net.minecraftforge.fml.common.network.simpleimpl;

public interface IMessage {
    void fromBytes(io.netty.buffer.ByteBuf a0);
    void toBytes(io.netty.buffer.ByteBuf a0);
}
