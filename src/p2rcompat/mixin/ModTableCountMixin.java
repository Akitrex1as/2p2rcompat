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

    @Inject(method = "update", at = @At("TAIL"))
    private void p2rcompat$slots(CallbackInfo ci) {
        ItemStack stack = ((net.minecraft.inventory.IInventory) this).getStackInSlot(0);
        if (stack == null || stack.isEmpty() || !(stack.getItem() instanceof IModificationItem)
                || !stack.hasTagCompound()) {
            return;
        }
        NBTTagCompound tag = stack.getTagCompound();
        if (tag.hasKey(COUNT)) {
            return;
        }
        IModificationItem item = (IModificationItem) stack.getItem();
        int free = item.getModificationCount(stack);
        for (ItemModule module : item.getAvailableModules()) {
            if (tag.hasKey(module.getName())) {
                free--;
            }
        }
        tag.setInteger(COUNT, Math.max(0, free));
    }
}
