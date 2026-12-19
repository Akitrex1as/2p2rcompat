package p2rcompat.mixin;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidTank;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.LiquidPump;

/** The liquid extractor's per-cycle step: pump the fluid body under the machine to any depth (see LiquidPump).
 *  When nothing was pumped, the original runs (ice and other blocks it turns into water). */
@Mixin(targets = {"galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityLiquidExtractor"}, remap = false)
public abstract class LiquidExtractorMixin {
    @Shadow public FluidTank waterTank;

    @Inject(method = {"smeltItem"}, at = {@At("HEAD")}, cancellable = true)
    private void p2rcompat$deepPump(int index, CallbackInfo ci) {
        if (LiquidPump.pump((TileEntity) (Object) this, waterTank)) ci.cancel();
    }
}
