package net.minecraft.item;

public class ItemStack {
    public static net.minecraft.item.ItemStack EMPTY;
    public ItemStack(net.minecraft.block.Block a0) {}
    public ItemStack(net.minecraft.block.Block a0, int a1) {}
    public ItemStack(net.minecraft.block.Block a0, int a1, int a2) {}
    public ItemStack(net.minecraft.item.Item a0) {}
    public ItemStack(net.minecraft.item.Item a0, int a1) {}
    public ItemStack(net.minecraft.item.Item a0, int a1, int a2) {}
    public ItemStack(net.minecraft.nbt.NBTTagCompound a0) {}
    protected ItemStack() {}
    public net.minecraft.item.ItemStack setStackDisplayName(java.lang.String a0) { return null; }
    public static boolean areItemsEqual(net.minecraft.item.ItemStack a0, net.minecraft.item.ItemStack a1) { return false; }
    public int getCount() { return 0; }
    public void grow(int a0) { }
    public void shrink(int a0) { }
    public void setCount(int a0) { }
    public boolean isEmpty() { return false; }
    public boolean hasTagCompound() { return false; }
    public net.minecraft.item.ItemStack copy() { return null; }
    public int getItemDamage() { return 0; }
    public int getMetadata() { return 0; }
    public static boolean areItemStackTagsEqual(net.minecraft.item.ItemStack a0, net.minecraft.item.ItemStack a1) { return false; }
    public void damageItem(int a0, net.minecraft.entity.EntityLivingBase a1) { }
    public net.minecraft.item.Item getItem() { return null; }
    public int getMaxStackSize() { return 0; }
    public net.minecraft.nbt.NBTTagCompound getTagCompound() { return null; }
    public void setTagCompound(net.minecraft.nbt.NBTTagCompound a0) { }
    public java.lang.String getDisplayName() { return null; }
}
