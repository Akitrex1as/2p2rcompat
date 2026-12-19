package net.minecraft.block;

public class Block extends net.minecraftforge.registries.IForgeRegistryEntry.Impl<net.minecraft.block.Block> {
    public boolean useNeighborBrightness;
    public Block(net.minecraft.block.material.Material a0) {}
    public Block(net.minecraft.block.material.Material a0, net.minecraft.block.material.MapColor a1) {}
    protected Block() {}
    public boolean canRenderInLayer(net.minecraft.block.state.IBlockState a0, net.minecraft.util.BlockRenderLayer a1) { return false; }
    public boolean canSustainLeaves(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return false; }
    public static net.minecraft.block.Block getBlockFromItem(net.minecraft.item.Item a0) { return null; }
    public net.minecraft.block.Block setCreativeTab(net.minecraft.creativetab.CreativeTabs a0) { return null; }
    public boolean getTickRandomly() { return false; }
    public boolean canDropFromExplosion(net.minecraft.world.Explosion a0) { return false; }
    public net.minecraft.block.Block setTranslationKey(java.lang.String a0) { return null; }
    public net.minecraft.block.Block setSoundType(net.minecraft.block.SoundType a0) { return null; }
    public static net.minecraft.block.Block getBlockFromName(java.lang.String a0) { return null; }
    public net.minecraft.block.Block setHardness(float a0) { return null; }
    public java.lang.String getTranslationKey() { return null; }
    public boolean canProvidePower(net.minecraft.block.state.IBlockState a0) { return false; }
    public net.minecraft.block.Block setResistance(float a0) { return null; }
    public net.minecraft.block.state.BlockStateContainer getBlockState() { return null; }
    public int getMetaFromState(net.minecraft.block.state.IBlockState a0) { return 0; }
    public net.minecraft.block.state.IBlockState getStateFromMeta(int a0) { return null; }
    public net.minecraft.block.state.IBlockState getDefaultState() { return null; }
    public void setDefaultState(net.minecraft.block.state.IBlockState a0) { }
    public boolean onBlockActivated(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2, net.minecraft.entity.player.EntityPlayer a3, net.minecraft.util.EnumHand a4, net.minecraft.util.EnumFacing a5, float a6, float a7, float a8) { return false; }
    public void onExplosionDestroy(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.world.Explosion a2) { }
    public void dropBlockAsItemWithChance(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2, float a3, int a4) { }
    public int getWeakPower(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2, net.minecraft.util.EnumFacing a3) { return 0; }
    public net.minecraft.item.Item getItemDropped(net.minecraft.block.state.IBlockState a0, java.util.Random a1, int a2) { return null; }
    public net.minecraft.block.state.BlockStateContainer createBlockState() { return null; }
    public void breakBlock(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2) { }
    public net.minecraft.item.ItemStack getItem(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2) { return null; }
    public void getDrops(net.minecraft.util.NonNullList a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3, int a4) { }
    public float getExplosionResistance(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.entity.Entity a2, net.minecraft.world.Explosion a3) { return 0; }
    public net.minecraft.block.state.IBlockState getExtendedState(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return null; }
    public net.minecraft.util.ResourceLocation getRegistryName() { return null; }
    public float getSlipperiness(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2, net.minecraft.entity.Entity a3) { return 0; }
    public boolean hasTileEntity(net.minecraft.block.state.IBlockState a0) { return false; }
    public boolean isAir(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return false; }
    public boolean isLeaves(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return false; }
    public boolean isWood(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return false; }
    public void onBlockExploded(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.world.Explosion a2) { }
    public void setHarvestLevel(java.lang.String a0, int a1) { }
}
