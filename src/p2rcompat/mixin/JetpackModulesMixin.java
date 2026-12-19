package p2rcompat.mixin;

import galaxyspace.api.item.IModificationItem;
import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.util.GSUtils;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import p2rcompat.OrientationModule;

/**
 * GalaxySpace's jetpack takes modules at the Modification Table, as the space suit does: one slot, for the
 * orientation module.
 */
@Mixin(targets = "galaxyspace.systems.SolarSystem.planets.overworld.items.armor.ItemJetpack", remap = false)
public abstract class JetpackModulesMixin implements IModificationItem {

    @Override
    public GSUtils.Module_Type getType(ItemStack stack) {
        return GSUtils.Module_Type.SPACESUIT;
    }

    @Override
    public ItemModule[] getAvailableModules() {
        return new ItemModule[] {OrientationModule.INSTANCE};
    }

    @Override
    public int getModificationCount(ItemStack stack) {
        return 1;
    }
}
