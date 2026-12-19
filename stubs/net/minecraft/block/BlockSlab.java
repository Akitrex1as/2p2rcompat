package net.minecraft.block;

public abstract class BlockSlab extends net.minecraft.block.Block {
    public static net.minecraft.block.properties.PropertyEnum<net.minecraft.block.BlockSlab.EnumBlockHalf> HALF;
    public BlockSlab(net.minecraft.block.material.Material a0) {}
    protected BlockSlab() {}
    public java.lang.String getTranslationKey(int a0) { return null; }
    public net.minecraft.block.properties.IProperty<?> getVariantProperty() { return null; }
    public boolean isDouble() { return false; }
    public java.lang.Comparable<?> getTypeForItem(net.minecraft.item.ItemStack a0) { return null; }
    public static enum EnumBlockHalf implements net.minecraft.util.IStringSerializable {
        TOP, BOTTOM;
    }
}
