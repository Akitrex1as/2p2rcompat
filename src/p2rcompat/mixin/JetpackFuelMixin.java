package p2rcompat.mixin;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * GalaxySpace drains a flying jetpack by a fixed amount each tick. JetpackNet drains it by the power the nozzles really
 * draw at the moment (more climbing, less descending), so the fixed drain is dropped.
 */
@Mixin(targets = "galaxyspace.core.events.GSEventHandler", remap = false)
public abstract class JetpackFuelMixin {

    @Redirect(method = "onEntityUpdate", at = @At(value = "INVOKE",
            target = "Lgalaxyspace/api/item/IJetpackArmor;decrementFuel(Lnet/minecraft/item/ItemStack;)V"))
    private void p2rcompat$byPower(galaxyspace.api.item.IJetpackArmor jetpack, ItemStack stack) {
        // drained in JetpackNet instead
    }
}
