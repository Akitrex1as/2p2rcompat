package net.minecraft.block;

public abstract class BlockSlab extends net.minecraft.block.Block {
    public static net.minecraft.block.properties.PropertyEnum<net.minecraft.block.BlockSlab.EnumBlockHalf> field_176554_a;
    public BlockSlab(net.minecraft.block.material.Material a0) {}
    protected BlockSlab() {}
    public java.lang.String func_150002_b(int a0) { return null; }
    public net.minecraft.block.properties.IProperty<?> func_176551_l() { return null; }
    public boolean func_176552_j() { return false; }
    public java.lang.Comparable<?> func_185674_a(net.minecraft.item.ItemStack a0) { return null; }
    public static enum EnumBlockHalf implements net.minecraft.util.IStringSerializable {
        TOP, BOTTOM;
    }
}
