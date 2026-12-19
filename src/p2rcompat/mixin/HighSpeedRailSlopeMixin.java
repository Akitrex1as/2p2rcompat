package p2rcompat.mixin;

import net.minecraft.block.BlockRailPowered;
import p2rcompat.HighSpeedRail;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Useful Railroads' high-speed rail could not go up slopes (canMakeSlopes was false). Let it, and on a slope push the
 * powered rail's cart like a vanilla powered rail instead of the mod's flat sideways move.
 */
@Mixin(targets = "info.u_team.useful_railroads.block.BlockCustomRailPowered", remap = false)
public abstract class HighSpeedRailSlopeMixin {
    @Inject(method = "canMakeSlopes", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$slopes(IBlockAccess world, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (HighSpeedRail.is(this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "onMinecartPass", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$slopePush(World world, EntityMinecart cart, BlockPos pos, CallbackInfo ci) {
        if (!HighSpeedRail.is(this)) {
            return;
        }
        IBlockState state = world.getBlockState(pos);
        if (!state.getValue(BlockRailPowered.SHAPE).isAscending()) {
            return;
        }
        ci.cancel();
        if (!state.getValue(BlockRailPowered.POWERED).booleanValue()) {
            return;
        }
        double speed = Math.sqrt(cart.motionX * cart.motionX + cart.motionZ * cart.motionZ);
        if (speed > 0.01) {
            cart.motionX += cart.motionX / speed * 0.06;
            cart.motionZ += cart.motionZ / speed * 0.06;
        }
    }
}
