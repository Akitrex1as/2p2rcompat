package net.minecraft.block;

public class BlockTNT extends net.minecraft.block.Block {
    public static net.minecraft.block.properties.PropertyBool EXPLODE;
    public BlockTNT() {}
    public net.minecraft.block.state.IBlockState getDefaultState() { return null; }
    public void onExplosionDestroy(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.world.Explosion a2) { }
    public void explode(net.minecraft.world.World a0, net.minecraft.util.math.BlockPos a1, net.minecraft.block.state.IBlockState a2, net.minecraft.entity.EntityLivingBase a3) { }
}
