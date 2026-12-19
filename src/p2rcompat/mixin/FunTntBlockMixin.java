package p2rcompat.mixin;

import naturix.funtnt.blocks.TNTEntities.NewTNT;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import vazkii.quark.api.IFuseIgnitable;

/**
 * Fun TNT replaces only the explosion it starts itself. A nearby blast therefore lit it as plain vanilla TNT, and
 * Quark's gunpowder trail did not see it at all. Both now light its own charge.
 */
@Mixin(targets = "naturix.funtnt.blocks.TNTBase", remap = false)
public abstract class FunTntBlockMixin extends BlockTNT implements IFuseIgnitable {
    @Shadow
    protected float strength;

    /** Chain reaction: its own charge and strength, with the short random fuse vanilla gives TNT caught in a blast. */
    @Override
    public void onExplosionDestroy(World world, BlockPos pos, Explosion explosion) {
        if (world.isRemote) {
            return;
        }
        NewTNT tnt = new NewTNT(world, pos.getX() + 0.5F, pos.getY(), pos.getZ() + 0.5F,
                explosion.getExplosivePlacedBy(), this.strength);
        int fuse = tnt.getFuse();
        tnt.setFuse(world.rand.nextInt(Math.max(1, fuse / 4)) + fuse / 8);
        world.spawnEntity(tnt);
    }

    /** Quark gunpowder: what it does for vanilla TNT, clear the block and light it. */
    @Override
    public void onIgnitedByFuse(IBlockAccess access, BlockPos pos, IBlockState state) {
        if (access instanceof World) {
            World world = (World) access;
            world.setBlockToAir(pos);
            this.explode(world, pos, state.withProperty(BlockTNT.EXPLODE, Boolean.TRUE), null);
        }
    }
}
