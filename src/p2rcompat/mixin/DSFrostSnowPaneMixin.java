package p2rcompat.mixin;

import java.util.function.Consumer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import org.orecruncher.dsurround.client.weather.frost.FrostFace;
import org.orecruncher.dsurround.client.weather.frost.IFrostWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.FrostPixels;

/** Panes under Snow Real Magic's snow frost too (FrostPixels). */
@Mixin(targets = "org.orecruncher.dsurround.client.weather.frost.FrostField", remap = false)
public abstract class DSFrostSnowPaneMixin {

    @Redirect(method = "scan", at = @At(value = "INVOKE",
            target = "Lorg/orecruncher/dsurround/client/weather/frost/IFrostWorld;frosts(Lnet/minecraft/block/state/IBlockState;)Z"),
            require = 0)
    private boolean p2rcompat$snowyWindow(IFrostWorld world, IBlockState state) {
        return FrostPixels.frosts(world, state);
    }

    @Redirect(method = "scan", at = @At(value = "INVOKE",
            target = "Lorg/orecruncher/dsurround/client/weather/frost/FrostFaces;facesOf(Lorg/orecruncher/dsurround/client/weather/frost/IFrostWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Ljava/util/function/Consumer;)V"),
            require = 0)
    private void p2rcompat$snowyPane(IFrostWorld world, BlockPos pos, IBlockState state, Consumer<FrostFace> out) {
        FrostPixels.faces(world, pos, state, out);
    }
}
