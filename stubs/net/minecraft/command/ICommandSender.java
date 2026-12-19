package net.minecraft.command;

public interface ICommandSender {
    default net.minecraft.world.World func_130014_f_() { return null; }
    default void func_145747_a(net.minecraft.util.text.ITextComponent a0) { }
    default net.minecraft.util.math.BlockPos func_180425_c() { return null; }
}
