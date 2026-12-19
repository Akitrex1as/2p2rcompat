package p2rcompat.mixin;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.AtlasTablet;

/** «Старовинний атлас #N» becomes «Планшет-карта #N» for a player who has flown (see AtlasTablet). */
@Mixin(targets = "hunternif.mc.atlas.item.ItemAtlas", remap = false)
public abstract class AtlasNameMixin {

    @Inject(method = "getItemStackDisplayName", at = @At("HEAD"), cancellable = true)
    private void p2rcompat$tabletName(ItemStack stack, CallbackInfoReturnable<String> cir) {
        if (AtlasTablet.active()) cir.setReturnValue(AtlasTablet.name(stack.getItemDamage()));
    }
}
