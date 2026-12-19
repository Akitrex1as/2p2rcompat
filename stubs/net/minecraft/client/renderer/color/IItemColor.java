package net.minecraft.client.renderer.color;

public interface IItemColor {
    default int colorMultiplier(net.minecraft.item.ItemStack a0, int a1) { return 0; }
}
