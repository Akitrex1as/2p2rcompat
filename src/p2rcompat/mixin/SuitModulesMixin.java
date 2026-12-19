package p2rcompat.mixin;

import galaxyspace.core.prefab.items.modules.ItemModule;
import java.util.Arrays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.OrientationModule;

/**
 * Space suits with GalaxySpace's jetpack module fly by JetpackFlight too, so their chestplate can take the orientation
 * module (the Modification Table offers it for the chest piece only).
 */
@Mixin(targets = {
        "galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemSpaceSuitTier1",
        "galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemSpaceSuitLight"
}, remap = false)
public abstract class SuitModulesMixin {

    @Inject(method = "getAvailableModules", at = @At("RETURN"), cancellable = true)
    private void p2rcompat$orientation(CallbackInfoReturnable<ItemModule[]> cir) {
        ItemModule[] modules = cir.getReturnValue();
        ItemModule[] more = Arrays.copyOf(modules, modules.length + 1);
        more[modules.length] = OrientationModule.INSTANCE;
        cir.setReturnValue(more);
    }
}
