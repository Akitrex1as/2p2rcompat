package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import p2rcompat.text.HardcodedText;

// Galactic Research copies the AsmodeusCore map and overrides parts of it, so both classes hold these strings
@Mixin(targets = {"asmodeuscore.core.astronomy.gui.screen.NewGuiCelestialSelection",
        "igentuman.galacticresearch.client.gui.GRGuiCelestialSelectionGalaxySpace"}, remap = false)
public abstract class CelestialSelectionTextMixin {

    @ModifyConstant(method = {"drawButtons", "drawTransitBar", "drawAgeCircle"}, constant = {
            @Constant(stringValue = "Small Mode"),
            @Constant(stringValue = "Normal Mode"),
            @Constant(stringValue = "Disable Info"),
            @Constant(stringValue = "Enable Info"),
            @Constant(stringValue = "Disable Zones"),
            @Constant(stringValue = "Enable Zones"),
            @Constant(stringValue = "AsmodeusCore Galaxy Map"),
            @Constant(stringValue = "Boost: x"),
            @Constant(stringValue = " l.y."),
            @Constant(stringValue = " 24h 0m"),
            @Constant(stringValue = "h"),
            @Constant(stringValue = "m")
    })
    private String p2rcompat$translateMapText(String text) {
        return HardcodedText.translate("map", text);
    }
}
