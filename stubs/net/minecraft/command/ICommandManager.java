package net.minecraft.command;

public interface ICommandManager {
    default java.util.List<java.lang.String> getTabCompletions(net.minecraft.command.ICommandSender a0, java.lang.String a1, net.minecraft.util.math.BlockPos a2) { return null; }
}
