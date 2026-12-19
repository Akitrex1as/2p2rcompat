package org.orecruncher.dsurround.client.weather.frost;

public interface IFrostWorld {
    default net.minecraft.world.IBlockAccess blocks() { return null; }
    default boolean frosts(net.minecraft.block.state.IBlockState a0) { return false; }
}
