package net.minecraft.block;

public class Block extends net.minecraftforge.registries.IForgeRegistryEntry.Impl<net.minecraft.block.Block> {
    public boolean field_149783_u;
    public boolean canRenderInLayer(net.minecraft.block.state.IBlockState a0, net.minecraft.util.BlockRenderLayer a1) { return false; }
    public boolean canSustainLeaves(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return false; }
    public net.minecraft.block.Block func_149647_a(net.minecraft.creativetab.CreativeTabs a0) { return null; }
    public net.minecraft.block.Block func_149663_c(java.lang.String a0) { return null; }
    public net.minecraft.block.Block func_149672_a(net.minecraft.block.SoundType a0) { return null; }
    public static net.minecraft.block.Block func_149684_b(java.lang.String a0) { return null; }
    public net.minecraft.block.Block func_149711_c(float a0) { return null; }
    public java.lang.String func_149739_a() { return null; }
    public net.minecraft.block.Block func_149752_b(float a0) { return null; }
    public net.minecraft.block.state.BlockStateContainer func_176194_O() { return null; }
    public int func_176201_c(net.minecraft.block.state.IBlockState a0) { return 0; }
    public net.minecraft.block.state.IBlockState func_176203_a(int a0) { return null; }
    public net.minecraft.block.state.IBlockState func_176223_P() { return null; }
    public void func_180632_j(net.minecraft.block.state.IBlockState a0) { }
    public net.minecraft.item.Item func_180660_a(net.minecraft.block.state.IBlockState a0, java.util.Random a1, int a2) { return null; }
    public net.minecraft.block.state.BlockStateContainer func_180661_e() { return null; }
    public net.minecraft.item.ItemStack func_185473_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2) { return null; }
    public void getDrops(net.minecraft.util.NonNullList a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2, net.minecraft.block.state.IBlockState a3, int a4) { }
    public net.minecraft.util.ResourceLocation getRegistryName() { return null; }
    public boolean isLeaves(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return false; }
    public boolean isWood(net.minecraft.world.IBlockAccess a0, net.minecraft.util.math.BlockPos a1) { return false; }
    public void setHarvestLevel(java.lang.String a0, int a1) { }
    public float getSlipperiness(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2, net.minecraft.entity.Entity a3) { return 0F; }
    public boolean func_149653_t() { return false; }
    public void func_180645_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2, java.util.Random a3) { }
    public boolean hasTileEntity(net.minecraft.block.state.IBlockState a0) { return false; }
    public net.minecraft.block.state.IBlockState getExtendedState(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return null; }
    public boolean isAir(net.minecraft.block.state.IBlockState a0, net.minecraft.world.IBlockAccess a1, net.minecraft.util.math.BlockPos a2) { return false; }
    public float getExplosionResistance(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.entity.Entity a2, net.minecraft.world.Explosion a3) { return 0; }
    public boolean func_149659_a(net.minecraft.world.Explosion a0) { return false; }
    public void func_180653_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2, float a3, int a4) {}
    public void onBlockExploded(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.world.Explosion a2) {}
    public void func_180663_b(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2) {}
    public void func_180652_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.world.Explosion a2) {}
    public Block(net.minecraft.block.material.Material a0) {}
    public Block(net.minecraft.block.material.Material a0, net.minecraft.block.material.MapColor a1) {}
    protected Block() {}
    public static net.minecraft.block.Block func_149634_a(net.minecraft.item.Item a0) { return null; }
    public boolean func_180639_a(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2, net.minecraft.entity.player.EntityPlayer a3, net.minecraft.util.EnumHand a4, net.minecraft.util.EnumFacing a5, float a6, float a7, float a8) { return false; }
}
