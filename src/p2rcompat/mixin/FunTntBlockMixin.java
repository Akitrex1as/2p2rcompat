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
    public void func_180652_a(World world, BlockPos pos, Explosion explosion) {
        if (world.field_72995_K) {
            return;
        }
        NewTNT tnt = new NewTNT(world, pos.func_177958_n() + 0.5F, pos.func_177956_o(), pos.func_177952_p() + 0.5F,
                explosion.func_94613_c(), this.strength);
        int fuse = tnt.getFuse();
        tnt.setFuse(world.field_73012_v.nextInt(Math.max(1, fuse / 4)) + fuse / 8);
        world.func_72838_d(tnt);
    }

    /** Quark gunpowder: what it does for vanilla TNT, clear the block and light it. */
    @Override
    public void onIgnitedByFuse(IBlockAccess access, BlockPos pos, IBlockState state) {
        if (access instanceof World) {
            World world = (World) access;
            world.func_175698_g(pos);
            this.func_180692_a(world, pos, state.func_177226_a(BlockTNT.field_176246_a, Boolean.TRUE), null);
        }
    }
}
