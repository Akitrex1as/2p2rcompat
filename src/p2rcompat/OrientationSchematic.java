package p2rcompat;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicItem;
import micdoodle8.mods.galacticraft.api.recipe.SchematicPage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * The orientation module's schematic: a NASA Workbench page, like Galacticraft's buggy and rocket schematics. The
 * schematic item is found only in End city chests (scripts/loot.zs); put into the workbench it unlocks the page for good,
 * and the page assembles the module from its parts (OrientationContainer). There is no crafting-table recipe.
 */
public final class OrientationSchematic {

    /** Unique among the schematic pages: Galacticraft uses 0, 1 and 2147483647, its planets 2-4, GalaxySpace 11-16. */
    public static final int PAGE_ID = 2602;
    /** The id Galacticraft's gui handler opens the page under; it finds the page by this id, so it must not clash. */
    public static final int GUI_ID = "2p2rcompat".hashCode();

    public static Item item;

    private OrientationSchematic() {
    }

    /** Registers the item; called from the item registry event. */
    public static Item createItem() {
        item = new SchematicItem();
        item.setRegistryName("2p2rcompat", "schematic_orientation");
        item.setTranslationKey("p2rcompat.schematic_orientation");
        item.setMaxStackSize(1);
        item.setCreativeTab(net.minecraft.creativetab.CreativeTabs.TRANSPORTATION);
        return item;
    }

    /** Registers the page with Galacticraft; called at init, after the items exist. */
    public static void registerPage() {
        micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry.registerSchematicRecipe(new Page());
    }

    /** The schematic item; the NASA Workbench's schematic slot takes only ISchematicItem. */
    public static final class SchematicItem extends Item implements ISchematicItem {
    }

    public static final class Page extends SchematicPage {

        public int getPageID() {
            return PAGE_ID;
        }

        public int getGuiID() {
            return GUI_ID;
        }

        public ItemStack getRequiredItem() {
            return new ItemStack(item, 1, 0);
        }

        @SideOnly(Side.CLIENT)
        public net.minecraft.client.gui.GuiScreen getResultScreen(EntityPlayer player, BlockPos pos) {
            return new OrientationGui(player, pos);
        }

        public Container getResultContainer(EntityPlayer player, BlockPos pos) {
            return new OrientationContainer(player, pos);
        }
    }
}
