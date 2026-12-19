package net.minecraft.block;

public abstract class BlockRailBase extends net.minecraft.block.Block {
    public static enum EnumRailDirection implements net.minecraft.util.IStringSerializable {
        NORTH_SOUTH, EAST_WEST, ASCENDING_EAST, ASCENDING_WEST, ASCENDING_NORTH, ASCENDING_SOUTH, SOUTH_EAST, SOUTH_WEST, NORTH_WEST, NORTH_EAST;
        public boolean func_177018_c() { return false; }
    }
}
