package net.minecraft.command;

public abstract class CommandBase implements net.minecraft.command.ICommand {
    public CommandBase() {}
    public int compareTo(net.minecraft.command.ICommand a0) { return 0; }
    public static int parseInt(java.lang.String a0) throws net.minecraft.command.NumberInvalidException { return 0; }
    public static int parseInt(java.lang.String a0, int a1, int a2) throws net.minecraft.command.NumberInvalidException { return 0; }
    public static int parseInt(java.lang.String a0, int a1) throws net.minecraft.command.NumberInvalidException { return 0; }
    public boolean checkPermission(net.minecraft.server.MinecraftServer a0, net.minecraft.command.ICommandSender a1) { return false; }
    public int getRequiredPermissionLevel() { return 0; }
}
