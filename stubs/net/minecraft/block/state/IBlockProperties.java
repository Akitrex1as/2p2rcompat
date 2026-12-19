package net.minecraft.block.state;

public interface IBlockProperties {
    default net.minecraft.block.material.Material getMaterial() { return null; }
    default boolean isFullBlock() { return false; }
}
