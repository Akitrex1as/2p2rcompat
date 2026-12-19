package net.minecraft.inventory;

public abstract class Container {
    public java.util.List<net.minecraft.inventory.Slot> inventorySlots;
    public net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> getInventory() { return null; }
    protected net.minecraft.inventory.Slot addSlotToContainer(net.minecraft.inventory.Slot a0) { return null; }
    public abstract boolean canInteractWith(net.minecraft.entity.player.EntityPlayer a0);
    public net.minecraft.item.ItemStack transferStackInSlot(net.minecraft.entity.player.EntityPlayer a0, int a1) { return null; }
    public void onCraftMatrixChanged(net.minecraft.inventory.IInventory a0) { }
    public void onContainerClosed(net.minecraft.entity.player.EntityPlayer a0) { }
    protected boolean mergeItemStack(net.minecraft.item.ItemStack a0, int a1, int a2, boolean a3) { return false; }
    public Container() {}
}
