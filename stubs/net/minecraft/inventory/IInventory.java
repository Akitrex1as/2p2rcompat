package net.minecraft.inventory;

public interface IInventory extends net.minecraft.world.IWorldNameable {
    default void setInventorySlotContents(int a0, net.minecraft.item.ItemStack a1) { }
    default net.minecraft.item.ItemStack getStackInSlot(int a0) { return null; }
    default int getSizeInventory() { return 0; }
}
