package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.SnowStepsRender;

/** Snow on stairs and slabs drawn on the steps, snow caps on fences, walls and panes (SnowStepsRender). */
@Mixin(value = BlockRendererDispatcher.class, remap = false)
public abstract class SnowStepsRenderMixin {

    @Inject(method = "func_175018_a", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$snowSteps(IBlockState state, BlockPos pos, IBlockAccess world, BufferBuilder buffer,
            CallbackInfoReturnable<Boolean> cir) {
        Boolean drawn = SnowStepsRender.render((BlockRendererDispatcher) (Object) this, state, pos, world, buffer);
        if (drawn != null) {
            cir.setReturnValue(drawn);
        }
    }

    @Inject(method = "func_175018_a", at = @At("RETURN"), cancellable = true)
    private void p2rcompat$snowCaps(IBlockState state, BlockPos pos, IBlockAccess world, BufferBuilder buffer,
            CallbackInfoReturnable<Boolean> cir) {
        if (SnowStepsRender.after((BlockRendererDispatcher) (Object) this, state, pos, world, buffer)) {
            cir.setReturnValue(true);
        }
    }
}
