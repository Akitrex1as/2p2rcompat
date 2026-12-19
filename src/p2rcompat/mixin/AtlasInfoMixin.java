package p2rcompat.mixin;

import hunternif.mc.atlas.client.gui.GuiAtlas;
import net.minecraft.client.gui.FontRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.AtlasInfoOverlay;

/**
 * Atlas Extras writes the coordinates and biome of the open atlas just under the book, in the HUD pass. With a large
 * GUI scale that spot is the hotbar and the numbers cannot be read; the book covers anything drawn beside it. So the
 * lines are taken over here and AtlasInfoOverlay draws them on top of the book once the book is drawn.
 */
@Mixin(targets = "de.shyrik.atlasextras.features.OverlayHandler", remap = false)
public abstract class AtlasInfoMixin {

    @Inject(method = "drawOpenAtlasInfoLine", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$moveInfoOntoBook(FontRenderer font, GuiAtlas gui, int line, String text, float scale,
                                                   CallbackInfo ci) {
        AtlasInfoOverlay.collect(font, line, text);
        ci.cancel();
    }
}
