package net.minecraft.util;

public enum EnumFacing implements net.minecraft.util.IStringSerializable {
    DOWN, UP, NORTH, SOUTH, WEST, EAST;
    public net.minecraft.util.EnumFacing.Axis getAxis() { return null; }
    public int getZOffset() { return 0; }
    public int getXOffset() { return 0; }
    public int getYOffset() { return 0; }
    public static enum Axis implements com.google.common.base.Predicate, net.minecraft.util.IStringSerializable {
        X, Y, Z;
    }
}
