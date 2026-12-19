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
        @Override public String getName() { return "default"; }
    }

    public static final PropertyEnum<Variant> VARIANT = PropertyEnum.create("variant", Variant.class);

    Half half;    // the half slab this one drops (itself for a half slab)

    BlackstoneSlab(String name) {
        super(Material.ROCK);
        IBlockState state = getBlockState().getBaseState().withProperty(VARIANT, Variant.DEFAULT);
        if (!isDouble()) state = state.withProperty(HALF, BlockSlab.EnumBlockHalf.BOTTOM);
        setDefaultState(state);
        setRegistryName("2p2rcompat", name);
        setTranslationKey("2p2rcompat." + name);
        setHardness(2.0f);
        setResistance(6.0f);
        setSoundType(SoundType.STONE);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
        useNeighborBrightness = !isDouble();
    }

    @Override public String getTranslationKey(int meta) { return getTranslationKey(); }
    @Override public IProperty<?> getVariantProperty() { return VARIANT; }
    @Override public Comparable<?> getTypeForItem(ItemStack stack) { return Variant.DEFAULT; }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        IBlockState state = getDefaultState();
        if (isDouble()) return state;
        return state.withProperty(HALF, (meta & 8) != 0 ? BlockSlab.EnumBlockHalf.TOP : BlockSlab.EnumBlockHalf.BOTTOM);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        if (isDouble()) return 0;
        return state.getValue(HALF) == BlockSlab.EnumBlockHalf.TOP ? 8 : 0;
    }

    @Override
    public BlockStateContainer createBlockState() {
        return isDouble() ? new BlockStateContainer(this, new IProperty[]{VARIANT})
                : new BlockStateContainer(this, new IProperty[]{HALF, VARIANT});
    }

    @Override public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Item.getItemFromBlock(half); }
    @Override public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(half); }

    public static final class Half extends BlackstoneSlab {
        public Half(String name) { super(name); half = this; }
        @Override public boolean isDouble() { return false; }
    }

    public static final class Double extends BlackstoneSlab {
        public Double(String name, Half half) { super(name + "_double"); this.half = half; }
        @Override public boolean isDouble() { return true; }
    }
}
