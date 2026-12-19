package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.TravelScreen;
import p2rcompat.text.HardcodedText;

/**
 * The line on Galacticraft's travelling screen ("Taking one small step", "Prepare for entry!") is written into its code in
 * English. Translates it through p2rcompat.teleport.* in the lang files. Also closes the screen if it is stuck (TravelScreen).
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.client.gui.screen.GuiTeleporting", remap = false)
public abstract class GuiTeleportingMixin {

    @Shadow
    protected String message;

    @Shadow
    @Final
    private int targetDimensionID;

    /** Ticks spent on the screen in the new world. */
    @Unique
    private int p2rcompat$waited;

    @Inject(method = "<init>(I)V", at = @At("RETURN"))
    private void p2rcompat$translate(int dimension, CallbackInfo ci) {
        message = HardcodedText.translate("teleport", message);
    }

    @Inject(method = "func_73876_c", at = @At("RETURN"))
    private void p2rcompat$closeIfStuck(CallbackInfo ci) {
        p2rcompat$waited = TravelScreen.tick(targetDimensionID, p2rcompat$waited);
    }
}
