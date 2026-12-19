package net.minecraft.inventory;

public interface IInventory extends net.minecraft.world.IWorldNameable {
    default void func_70299_a(int a0, net.minecraft.item.ItemStack a1) { }
    default net.minecraft.item.ItemStack func_70301_a(int a0) { return null; }
    default int func_70302_i_() { return 0; }
}
