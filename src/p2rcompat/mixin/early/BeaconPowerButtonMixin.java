package p2rcompat.mixin.early;

import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Quark's button hook reads the outer screen through this name, which the class has no field for at runtime. */
@Mixin(targets = "net.minecraft.client.gui.inventory.GuiBeacon$PowerButton", remap = false)
public abstract class BeaconPowerButtonMixin {
    private GuiBeacon field_146150_o;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void p2rcompat$keepOuter(GuiBeacon outer, int id, int x, int y, Potion effect, int tier, CallbackInfo ci) {
        this.field_146150_o = outer;
    }
}
