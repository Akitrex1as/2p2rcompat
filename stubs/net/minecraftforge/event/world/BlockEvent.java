package net.minecraftforge.event.world;

public class BlockEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public net.minecraft.util.math.BlockPos getPos() { return null; }
    public net.minecraft.block.state.IBlockState getState() { return null; }
    public net.minecraft.world.World getWorld() { return null; }
    public static class BreakEvent extends net.minecraftforge.event.world.BlockEvent {
        public net.minecraft.entity.player.EntityPlayer getPlayer() { return null; }
        public net.minecraft.util.math.BlockPos getPos() { return null; }
        public net.minecraft.block.state.IBlockState getState() { return null; }
        public net.minecraft.world.World getWorld() { return null; }
    }
    public static class NeighborNotifyEvent extends net.minecraftforge.event.world.BlockEvent {
        public net.minecraft.util.math.BlockPos getPos() { return null; }
        public net.minecraft.block.state.IBlockState getState() { return null; }
        public net.minecraft.world.World getWorld() { return null; }
    }
}
