package p2rcompat;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * More materials the Galacticraft Deconstructor (machine2:12) gives back. It breaks an item down along its recipes
 * and returns only the materials on its salvage list, each with a 75% chance; out of the box GalaxySpace's metals,
 * silicon and redstone are not on it, so cobalt armour or nickel parts gave nothing back.
 * Added: GalaxySpace cobalt, magnesium and nickel ingots (galaxyspace:ingots 0-2) and compressed plates
 * (galaxyspace:compressed_plates 1-3), Galacticraft raw silicon (basic_item 2), redstone.
 */
final class Salvage {

    private Salvage() {}

    static final Object[][] EXTRA = {
        {"galaxyspace:ingots", 0}, {"galaxyspace:ingots", 1}, {"galaxyspace:ingots", 2},
        {"galaxyspace:compressed_plates", 1}, {"galaxyspace:compressed_plates", 2}, {"galaxyspace:compressed_plates", 3},
        {"galacticraftcore:basic_item", 2},
        {"minecraft:redstone", 0},
    };

    static void register() {
        java.lang.reflect.Method add;
        try {   // by reflection: the tile class drags in optional energy APIs (IC2, Mekanism) the pack does not have
            add = Class.forName("micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor").getMethod("addSalvage", ItemStack.class);
        } catch (ReflectiveOperationException e) {
            TreeFeller.LOG.warn("Deconstructor: Galacticraft's salvage list not found, nothing added");
            return;
        }
        int added = 0;
        for (Object[] e : EXTRA) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation((String) e[0]));
            if (item == null) continue;
            try { add.invoke(null, new ItemStack(item, 1, (Integer) e[1])); added++; }
            catch (ReflectiveOperationException ex) { TreeFeller.LOG.warn("Deconstructor: could not add {}", e[0]); }
        }
        TreeFeller.LOG.info("Deconstructor: {} more salvageable materials", added);
    }
}
