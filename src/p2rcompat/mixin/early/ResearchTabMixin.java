package p2rcompat.mixin.early;

import net.minecraft.advancements.Advancement;
import net.minecraft.client.gui.advancements.GuiScreenAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The book unlocks planet pages through the research advancements, so the client has to receive them;
 * Triumph's own page hiding stops them being sent. Only the tab is left out of the screen here.
 */
@Mixin(value = GuiScreenAdvancements.class, remap = false)
public abstract class ResearchTabMixin {
    @Inject(method = "func_191931_a", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$skipResearchTab(Advancement root, CallbackInfo ci) {
        if ("triumph:research/root".equals(root.func_192067_g().toString())) {
            ci.cancel();
        }
    }
}
