package net.minecraft.command;

public interface ICommand extends java.lang.Comparable<net.minecraft.command.ICommand> {
    default void func_184881_a(net.minecraft.server.MinecraftServer a0, net.minecraft.command.ICommandSender a1, java.lang.String[] a2) throws net.minecraft.command.CommandException { }
    default java.lang.String func_71517_b() { return null; }
    default java.lang.String func_71518_a(net.minecraft.command.ICommandSender a0) { return null; }
}
