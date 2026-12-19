package net.minecraft.inventory;

public class Slot {
    public int slotNumber;
    public int xPos;
    public int yPos;
    public Slot(net.minecraft.inventory.IInventory a0, int a1, int a2, int a3) {}
    public boolean isItemValid(net.minecraft.item.ItemStack a0) { return false; }
    public int getSlotStackLimit() { return 64; }
    public net.minecraft.item.ItemStack getStack() { return null; }
    public boolean getHasStack() { return false; }
    public void putStack(net.minecraft.item.ItemStack a0) { }
    public void onSlotChanged() { }
    public net.minecraft.item.ItemStack onTake(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.item.ItemStack a1) { return null; }
    public net.minecraft.item.ItemStack decrStackSize(int a0) { return null; }
    protected Slot() {}
}
