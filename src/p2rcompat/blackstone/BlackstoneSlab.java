package p2rcompat.blackstone;

import java.util.Random;

import net.minecraft.block.BlockSlab;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * A working slab for the blackstone family. Future-MC 0.2.21 has slab blocks for blackstone, but they lack the
 * half/double state their own blockstate files ask for, so these replace them; the models are Future-MC's.
 * As with vanilla slabs, a half block and a separate double block; isDouble() is a constant of the subclass because
 * BlockSlab's constructor already asks for it.
 */
public abstract class BlackstoneSlab extends BlockSlab {

    public enum Variant implements IStringSerializable {
        DEFAULT;
        @Override public String func_176610_l() { return "default"; }
    }

    public static final PropertyEnum<Variant> VARIANT = PropertyEnum.func_177709_a("variant", Variant.class);

    Half half;    // the half slab this one drops (itself for a half slab)

    BlackstoneSlab(String name) {
        super(Material.field_151576_e);
        IBlockState state = func_176194_O().func_177621_b().func_177226_a(VARIANT, Variant.DEFAULT);
        if (!func_176552_j()) state = state.func_177226_a(field_176554_a, BlockSlab.EnumBlockHalf.BOTTOM);
        func_180632_j(state);
        setRegistryName("2p2rcompat", name);
        func_149663_c("2p2rcompat." + name);
        func_149711_c(2.0f);
        func_149752_b(6.0f);
        func_149672_a(SoundType.field_185851_d);
        setHarvestLevel("pickaxe", 0);
        func_149647_a(CreativeTabs.field_78030_b);
        field_149783_u = !func_176552_j();
    }

    @Override public String func_150002_b(int meta) { return func_149739_a(); }
    @Override public IProperty<?> func_176551_l() { return VARIANT; }
    @Override public Comparable<?> func_185674_a(ItemStack stack) { return Variant.DEFAULT; }

    @Override
    public IBlockState func_176203_a(int meta) {
        IBlockState state = func_176223_P();
        if (func_176552_j()) return state;
        return state.func_177226_a(field_176554_a, (meta & 8) != 0 ? BlockSlab.EnumBlockHalf.TOP : BlockSlab.EnumBlockHalf.BOTTOM);
    }

    @Override
    public int func_176201_c(IBlockState state) {
        if (func_176552_j()) return 0;
        return state.func_177229_b(field_176554_a) == BlockSlab.EnumBlockHalf.TOP ? 8 : 0;
    }

    @Override
    public BlockStateContainer func_180661_e() {
        return func_176552_j() ? new BlockStateContainer(this, new IProperty[]{VARIANT})
                : new BlockStateContainer(this, new IProperty[]{field_176554_a, VARIANT});
    }

    @Override public Item func_180660_a(IBlockState state, Random rand, int fortune) { return Item.func_150898_a(half); }
    @Override public ItemStack func_185473_a(World world, BlockPos pos, IBlockState state) { return new ItemStack(half); }

    public static final class Half extends BlackstoneSlab {
        public Half(String name) { super(name); half = this; }
        @Override public boolean func_176552_j() { return false; }
    }

    public static final class Double extends BlackstoneSlab {
        public Double(String name, Half half) { super(name + "_double"); this.half = half; }
        @Override public boolean func_176552_j() { return true; }
    }
}
