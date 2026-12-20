package p2rcompat.mixin;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.GasEscape;

/**
 * AdPother's smoke and dust on airless worlds (GasEscape.escapePollutant). Pollutant has the scheduled tick that moves
 * a cloud, GasEmission (carbon, sulfur, dust) its own random tick; a smoke cloud resting at its height only gets the
 * random one.
 */
@Mixin(targets = {"com.endertech.minecraft.mods.adpother.blocks.Pollutant",
        "com.endertech.minecraft.mods.adpother.blocks.GasEmission"}, remap = false)
public abstract class PollutantEscapeMixin {

    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$escapeOnTick(World world, BlockPos pos, IBlockState state, Random rand, CallbackInfo ci) {
        if (GasEscape.escapePollutant((Block) (Object) this, world, pos)) {
            ci.cancel();
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$escapeOnRandomTick(World world, BlockPos pos, IBlockState state, Random rand, CallbackInfo ci) {
        if (GasEscape.escapePollutant((Block) (Object) this, world, pos)) {
            ci.cancel();
        } else {
            GasEscape.wakeSmoke((Block) (Object) this, world, pos);
        }
    }
}
