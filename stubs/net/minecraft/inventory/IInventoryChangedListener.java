package net.minecraft.inventory;

public interface IInventoryChangedListener {
    default void onInventoryChanged(net.minecraft.inventory.IInventory a0) { }
}
