package p2rcompat.mixin;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import p2rcompat.AtlasTablet;

/**
 * The empty atlas has no name method of its own (it uses Item's), so one is added: «Порожня планшет-карта» for a
 * player who has flown (see AtlasTablet), the usual name otherwise.
 */
@Mixin(targets = "hunternif.mc.atlas.item.ItemEmptyAtlas", remap = false)
public abstract class EmptyAtlasNameMixin extends Item {

    public String getItemStackDisplayName(ItemStack stack) {
        return AtlasTablet.active() ? AtlasTablet.emptyName() : super.getItemStackDisplayName(stack);
    }
}
