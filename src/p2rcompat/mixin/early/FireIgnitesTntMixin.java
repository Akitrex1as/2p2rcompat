package p2rcompat.mixin.early;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.FunTnt;

/**
 * Fire lights only the vanilla TNT block when it burns one away. This remembers a modded TNT block the fire is
 * looking at and lights it if the fire really took it. Forge renames the method, so both names are listed; the
 * handlers take no method arguments so either signature fits. Flowing burning liquid is shown to the fire as air
 * (see Combustion.asFuel).
 */
@Mixin(targets = "net.minecraft.block.BlockFire", remap = false)
public abstract class FireIgnitesTntMixin {
    private static World p2rcompat$world;
    private static BlockPos p2rcompat$pos;
    private static IBlockState p2rcompat$state;

    @Redirect(method = {"func_176536_a", "tryCatchFire"}, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_180495_p(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;"))
    private IBlockState p2rcompat$noteTnt(World world, BlockPos pos) {
        IBlockState state = world.func_180495_p(pos);
        if (!world.field_72995_K) {
            state = p2rcompat.Combustion.asFuel(world, pos, state);
        }
        if (!world.field_72995_K && FunTnt.isModdedTnt(state.func_177230_c())) {
            p2rcompat$world = world;
            p2rcompat$pos = pos;
            p2rcompat$state = state;
        }
        return state;
    }

    @Inject(method = {"func_176536_a", "tryCatchFire"}, at = @At("RETURN"), require = 0)
    private void p2rcompat$lightBurnedTnt(CallbackInfo ci) {
        World world = p2rcompat$world;
        if (world == null) {
            return;
        }
        BlockPos pos = p2rcompat$pos;
        IBlockState state = p2rcompat$state;
        p2rcompat$world = null;
        p2rcompat$pos = null;
        p2rcompat$state = null;
        if (world.func_180495_p(pos).func_177230_c() != state.func_177230_c()) {
            FunTnt.ignite(world, pos, state);
        }
    }
}
