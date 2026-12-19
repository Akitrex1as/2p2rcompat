package net.minecraft.inventory;

public abstract class Container {
    public Container() {}
    public void onContainerClosed(net.minecraft.entity.player.EntityPlayer a0) { }
    public net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> getInventory() { return null; }
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer a0) { return false; }
    public net.minecraft.item.ItemStack transferStackInSlot(net.minecraft.entity.player.EntityPlayer a0, int a1) { return null; }
}
