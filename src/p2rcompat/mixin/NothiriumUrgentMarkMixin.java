package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.NothiriumUrgent;

/** Flag 8 is vanilla's "rerender on the main thread": set only for the player's own breaking and placing. */
@Mixin(targets = "net.minecraft.client.renderer.RenderGlobal", remap = false)
public abstract class NothiriumUrgentMarkMixin {
    @Inject(method = "func_184376_a", at = @At("HEAD"))
    private void p2rcompat$mark(World world, BlockPos pos, IBlockState oldState, IBlockState newState, int flags, CallbackInfo ci) {
        if ((flags & 8) != 0) {
            NothiriumUrgent.mark(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
        }
    }
}
