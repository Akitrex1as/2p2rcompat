package net.minecraft.command;

public interface ICommandSender {
    default net.minecraft.world.World getEntityWorld() { return null; }
    default void sendMessage(net.minecraft.util.text.ITextComponent a0) { }
    default net.minecraft.util.math.BlockPos getPosition() { return null; }
}
