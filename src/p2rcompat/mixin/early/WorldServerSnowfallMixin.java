package p2rcompat.mixin.early;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.SnowSteps;

/** Snowfall also starts on stairs and slabs (SnowSteps.snowfall). */
@Mixin(targets = "net.minecraft.world.WorldServer", remap = false)
public abstract class WorldServerSnowfallMixin {

    @Redirect(method = "func_147456_g", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;func_175708_f(Lnet/minecraft/util/math/BlockPos;Z)Z"),
            require = 0)
    private boolean p2rcompat$snowOnSteps(WorldServer world, BlockPos pos, boolean checkLight) {
        if (world.func_175708_f(pos, checkLight)) {
            return true;
        }
        SnowSteps.snowfall(world, pos);
        return false;
    }
}
