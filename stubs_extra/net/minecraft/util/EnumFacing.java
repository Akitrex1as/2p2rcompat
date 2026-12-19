package net.minecraft.util;

public enum EnumFacing implements net.minecraft.util.IStringSerializable {
    DOWN, UP, NORTH, SOUTH, WEST, EAST;
    public int getXOffset() { return 0; }
    public int getYOffset() { return 0; }
    public int getZOffset() { return 0; }
}
