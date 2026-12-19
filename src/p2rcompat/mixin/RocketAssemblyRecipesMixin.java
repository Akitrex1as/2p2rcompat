package p2rcompat.mixin;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.missile.MissileParts;

/** The rocket assembler's recipe check: a combat missile first (tier and warhead come from the parts). */
@Mixin(targets = {"galaxyspace.systems.SolarSystem.planets.overworld.recipes.RocketAssemblyRecipes"}, remap = false)
public abstract class RocketAssemblyRecipesMixin {
    @Inject(method = {"findMatchingRecipe"}, at = {@At("HEAD")}, cancellable = true)
    private static void p2rcompat$missile(IInventory inventory, World world, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack missile = MissileParts.match(inventory);
        if (!missile.func_190926_b()) cir.setReturnValue(missile);
    }
}
