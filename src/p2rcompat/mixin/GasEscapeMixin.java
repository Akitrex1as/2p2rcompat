package p2rcompat.mixin;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.GasEscape;

/** GalaxySpace gas blocks escape into space on airless worlds, see GasEscape. */
@Mixin(targets = {"galaxyspace.core.prefab.blocks.BlockFluidGS", "galaxyspace.core.prefab.blocks.BlockFluidNatureGas"}, remap = false)
public abstract class GasEscapeMixin {

    @Inject(method = "func_180650_b", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$escape(World world, BlockPos pos, IBlockState state, Random rand, CallbackInfo ci) {
        if (GasEscape.escape(world, pos, state)) {
            ci.cancel();
        }
    }
}
