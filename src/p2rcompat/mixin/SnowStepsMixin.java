package p2rcompat.mixin;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.SnowSteps;
import snownee.snow.ModConfig;

/** Snow Real Magic's snow also takes bottom stairs and slabs; see SnowSteps. */
@Mixin(targets = "snownee.snow.ModSnowBlock", remap = false)
public abstract class SnowStepsMixin {

    @Inject(method = "canContainState", at = @At("RETURN"), cancellable = true)
    private static void p2rcompat$steps(IBlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && ModConfig.placeSnowInBlock && SnowSteps.isStep(state)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "placeLayersOn", at = @At("HEAD"))
    private static void p2rcompat$placing(World world, BlockPos pos, int layers, boolean falling, boolean playSound,
            int flags, CallbackInfoReturnable<Boolean> cir) {
        SnowSteps.placing(world, pos);
    }

    @Inject(method = "placeLayersOn", at = @At("RETURN"))
    private static void p2rcompat$placed(World world, BlockPos pos, int layers, boolean falling, boolean playSound,
            int flags, CallbackInfoReturnable<Boolean> cir) {
        SnowSteps.placed();
    }

    /**
     * Plain snow is drawn in the cutout pass too, where SnowStepsRender adds only the snow hanging down the block
     * under it (the snow itself stays in the solid pass).
     */
    @Inject(method = "canRenderInLayer", at = @At("RETURN"), cancellable = true, require = 0)
    private void p2rcompat$dripPass(IBlockState state, BlockRenderLayer layer, CallbackInfoReturnable<Boolean> cir) {
        if (layer == BlockRenderLayer.CUTOUT_MIPPED) {
            cir.setReturnValue(true);
        }
    }

    /** Forge's per-position light opacity: the held block's. */
    public int getLightOpacity(IBlockState state, IBlockAccess world, BlockPos pos) {
        return SnowSteps.opacity(state, world, pos);
    }

    /** useNeighborBrightness: a snow block holding something takes its light from around it, like stairs. */
    public boolean func_185481_k(IBlockState state) {
        return SnowSteps.holds(state);
    }

    @Redirect(method = "func_180645_a", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;func_175642_b(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I"),
            require = 0)
    private int p2rcompat$meltLight(World world, EnumSkyBlock type, BlockPos pos) {
        return SnowSteps.meltLight(world, type, pos);
    }
    /** Snow covers the plants next to it in the cold (SnowSteps.spread). */
    @Inject(method = "func_180645_a", at = @At("TAIL"), require = 0)
    private void p2rcompat$spread(World world, BlockPos pos, IBlockState state, Random random, CallbackInfo ci) {
        SnowSteps.spread(world, pos, state, random);
    }
}
