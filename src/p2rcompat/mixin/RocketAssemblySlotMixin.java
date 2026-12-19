package p2rcompat.mixin;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.missile.MissileParts;

/** GalaxySpace's rocket assembler slots also take the combat missile's parts (MissileParts). */
@Mixin(targets = {"galaxyspace.systems.SolarSystem.planets.overworld.inventory.SlotRocketAssembly"}, remap = false)
public abstract class RocketAssemblySlotMixin {
    @Shadow @Final private int index;

    @Inject(method = {"func_75214_a"}, at = {@At("HEAD")}, cancellable = true)
    private void p2rcompat$missileParts(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (MissileParts.accepts(index, stack)) cir.setReturnValue(true);
    }
}
