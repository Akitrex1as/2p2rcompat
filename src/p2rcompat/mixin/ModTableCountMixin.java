package p2rcompat.mixin;

import galaxyspace.api.item.IModificationItem;
import galaxyspace.core.prefab.items.modules.ItemModule;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Modification Table gives an item its free module slots only when the item has no NBT at all; the space suit
 * sets them itself, the jetpack does not, and a charged jetpack already has NBT. So an item on the table without the
 * count gets it here: its slots less the modules already in.
 */
@Mixin(targets = "galaxyspace.systems.SolarSystem.planets.overworld.tile.TileEntityModificationTable", remap = false)
public abstract class ModTableCountMixin {

    private static final String COUNT = "modification_count";

    @Inject(method = "func_73660_a", at = @At("TAIL"))
    private void p2rcompat$slots(CallbackInfo ci) {
        ItemStack stack = ((net.minecraft.inventory.IInventory) this).func_70301_a(0);
        if (stack == null || stack.func_190926_b() || !(stack.func_77973_b() instanceof IModificationItem)
                || !stack.func_77942_o()) {
            return;
        }
        NBTTagCompound tag = stack.func_77978_p();
        if (tag.func_74764_b(COUNT)) {
            return;
        }
        IModificationItem item = (IModificationItem) stack.func_77973_b();
        int free = item.getModificationCount(stack);
        for (ItemModule module : item.getAvailableModules()) {
            if (tag.func_74764_b(module.getName())) {
                free--;
            }
        }
        tag.func_74768_a(COUNT, Math.max(0, free));
    }
}
