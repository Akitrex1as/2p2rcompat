package net.minecraftforge.fml.common.network.simpleimpl;

public interface IMessage {
    default void fromBytes(io.netty.buffer.ByteBuf a0) { }
    default void toBytes(io.netty.buffer.ByteBuf a0) { }
}
