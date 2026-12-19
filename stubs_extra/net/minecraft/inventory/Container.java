package net.minecraft.inventory;

public abstract class Container {
    public java.util.List<net.minecraft.inventory.Slot> field_75151_b;
    public net.minecraft.util.NonNullList<net.minecraft.item.ItemStack> func_75138_a() { return null; }
    protected net.minecraft.inventory.Slot func_75146_a(net.minecraft.inventory.Slot a0) { return null; }
    public abstract boolean func_75145_c(net.minecraft.entity.player.EntityPlayer a0);
    public net.minecraft.item.ItemStack func_82846_b(net.minecraft.entity.player.EntityPlayer a0, int a1) { return null; }
    public void func_75130_a(net.minecraft.inventory.IInventory a0) { }
    public void func_75134_a(net.minecraft.entity.player.EntityPlayer a0) { }
    protected boolean func_75135_a(net.minecraft.item.ItemStack a0, int a1, int a2, boolean a3) { return false; }
    public Container() {}
}
