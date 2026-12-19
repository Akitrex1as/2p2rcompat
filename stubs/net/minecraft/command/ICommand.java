package net.minecraft.command;

public interface ICommand extends java.lang.Comparable<net.minecraft.command.ICommand> {
    default void execute(net.minecraft.server.MinecraftServer a0, net.minecraft.command.ICommandSender a1, java.lang.String[] a2) throws net.minecraft.command.CommandException { }
    default boolean checkPermission(net.minecraft.server.MinecraftServer a0, net.minecraft.command.ICommandSender a1) { return false; }
    default java.lang.String getName() { return null; }
    default java.lang.String getUsage(net.minecraft.command.ICommandSender a0) { return null; }
}
