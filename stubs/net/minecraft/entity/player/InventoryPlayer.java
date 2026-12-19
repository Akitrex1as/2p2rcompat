package net.minecraft.entity.player;

public class InventoryPlayer implements net.minecraft.inventory.IInventory {
    public net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> offHandInventory;
    public net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> armorInventory;
    public net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> mainInventory;
    public boolean addItemStackToInventory(net.minecraft.item.ItemStack a0) { return false; }
}
