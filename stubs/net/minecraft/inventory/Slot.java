package net.minecraft.inventory;

public class Slot {
    public Slot(net.minecraft.inventory.IInventory a0, int a1, int a2, int a3) {}
    protected Slot() {}
    public net.minecraft.item.ItemStack onTake(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.item.ItemStack a1) { return null; }
    public net.minecraft.item.ItemStack getStack() { return null; }
    public boolean isItemValid(net.minecraft.item.ItemStack a0) { return false; }
    public void putStack(net.minecraft.item.ItemStack a0) { }
    public boolean getHasStack() { return false; }
    public void onSlotChanged() { }
    public int getSlotStackLimit() { return 0; }
}
