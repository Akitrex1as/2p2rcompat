package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.text.HardcodedText;

/** The same as GuiTeleportingMixin for AsmodeusCore's own travelling screen. */
@Mixin(targets = "asmodeuscore.core.astronomy.gui.screen.GuiCustomTeleporting", remap = false)
public abstract class GuiCustomTeleportingMixin {

    @Shadow
    @Final
    @Mutable
    private String message;

    @Inject(method = "<init>(I)V", at = @At("RETURN"))
    private void p2rcompat$translate(int dimension, CallbackInfo ci) {
        message = HardcodedText.translate("teleport", message);
    }
}
