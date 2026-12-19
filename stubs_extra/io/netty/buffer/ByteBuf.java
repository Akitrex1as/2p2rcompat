package io.netty.buffer;

public abstract class ByteBuf {
    public abstract boolean readBoolean();
    public abstract float readFloat();
    public abstract short readUnsignedByte();
    public abstract ByteBuf writeByte(int a0);
    public abstract ByteBuf writeBoolean(boolean a0);
    public abstract ByteBuf writeFloat(float a0);
    public abstract byte readByte();
    public abstract int readInt();
    public abstract double readDouble();
    public abstract ByteBuf writeInt(int a0);
    public abstract ByteBuf writeDouble(double a0);
    public abstract long readLong();
    public abstract short readShort();
    public abstract ByteBuf writeLong(long a0);
    public abstract ByteBuf writeShort(int a0);
}
