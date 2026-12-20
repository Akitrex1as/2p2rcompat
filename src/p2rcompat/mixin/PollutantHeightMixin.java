package p2rcompat.mixin;

import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.GasEscape;

/** Lets AdPother's smoke rise up to the clouds on Titan, see GasEscape. Every move of the smoke asks this method. */
@Mixin(targets = "com.endertech.minecraft.mods.adpother.blocks.Pollutant", remap = false)
public abstract class PollutantHeightMixin {

    @Inject(method = "getMotionFacing", at = @At("HEAD"), cancellable = true, require = 0)
    private void p2rcompat$riseToClouds(World world, BlockPos pos, CallbackInfoReturnable<Optional<EnumFacing>> cir) {
        if (GasEscape.risesHigher((Block) (Object) this, world)) {
            cir.setReturnValue(GasEscape.smokeFacing(pos));
        }
    }
}
