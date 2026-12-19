package net.minecraft.block;

public class BlockPane extends net.minecraft.block.Block {
    public static net.minecraft.block.properties.PropertyBool NORTH;
    public static net.minecraft.block.properties.PropertyBool EAST;
    public static net.minecraft.block.properties.PropertyBool SOUTH;
    public static net.minecraft.block.properties.PropertyBool WEST;
    public boolean shouldSideBeRendered(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2, net.minecraft.util.EnumFacing a3) { return false; }
}
