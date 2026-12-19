package org.orecruncher.dsurround.client.weather.frost;

public interface IFrostWorld {
    net.minecraft.world.IBlockAccess blocks();
    boolean frosts(net.minecraft.block.state.IBlockState a0);
}
