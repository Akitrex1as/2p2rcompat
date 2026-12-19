package p2rcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import p2rcompat.AtlasTablet;

/**
 * Antique Atlas draws the biome tiles at half opacity (GlStateManager.color(1, 1, 1, 0.5)) so the ink looks soaked
 * into the parchment. The tablet's flat tiles would then show the dark screen through them, and where neighbouring
 * tiles overlap by a pixel the doubled opacity draws a bright grid. With the tablet look they are drawn opaque.
 */
@Mixin(targets = "hunternif.mc.atlas.client.gui.GuiAtlas", remap = false)
public abstract class AtlasTabletAlphaMixin {

    @ModifyArg(method = "func_73863_a", index = 3, at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/renderer/GlStateManager;func_179131_c(FFFF)V"))
    private float p2rcompat$opaqueTiles(float alpha) {
        return AtlasTablet.active() ? 1.0F : alpha;
    }
}
