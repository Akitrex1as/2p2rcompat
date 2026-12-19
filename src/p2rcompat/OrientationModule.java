package p2rcompat;

import galaxyspace.core.prefab.items.modules.ItemModule;
import galaxyspace.core.util.GSUtils;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * The orientation module: a GalaxySpace module for the jetpack and the space suit chestplates, put in at GalaxySpace's
 * Modification Table like the suit's own modules. The table takes one item per module (its screen has room for one), so
 * the parts go into the module item first. The module item is assembled only at a NASA Workbench, on a page unlocked by
 * a schematic found in End city chests (OrientationSchematic, OrientationContainer, scripts/loot.zs).
 *
 * <p>Why the jetpack needs it: the gravity drive holds on to the mass of the world below, so by itself its field can
 * only pull along the line of gravity, up or down. Tilting the field off that line needs a second field to steer it,
 * and that is this module: a whole Gravity Mechanism (GalaxySpace's gravity block) packed small around a gyroscope that
 * steers the field. With it the jetpack moves sideways and flies, but the sideways part of the field costs three times
 * as much to hold and its work is drawn at 50 % (JetpackPhysics). Its schematic comes from the End, so by the time anyone
 * can build it they have reached the elytra; it is for the worlds elytra do not fly on.
 */
public final class OrientationModule extends ItemModule {

    public static final String NAME = "p2r_orientation";
    public static final OrientationModule INSTANCE = new OrientationModule();

    /**
     * The module as an item, assembled at the NASA Workbench from the module blank between two heavy aluminium wires,
     * over a Gravity Mechanism between two of Ganymede's T6 plates. Its texture is the pack's 16x16 module blank with a
     * cyan core.
     */
    public static Item item;

    private OrientationModule() {
    }

    /** Whether the chest piece carries the module. */
    public static boolean installed(ItemStack stack) {
        if (stack == null || stack.func_190926_b() || !stack.func_77942_o()) {
            return false;
        }
        NBTTagCompound tag = stack.func_77978_p();
        return tag.func_74764_b(NAME) && tag.func_74767_n(NAME);
    }

    @Override
    public String getName() {
        return NAME;
    }

    /** Registers the item; called from the item registry event. */
    public static Item createItem() {
        item = new Item();
        item.setRegistryName("2p2rcompat", "orientation_module");
        item.func_77655_b("p2rcompat.orientation_module");
        item.func_77625_d(1);
        item.func_77637_a(net.minecraft.creativetab.CreativeTabs.field_78029_e);
        return item;
    }

    @Override
    public ItemStack getIcon() {
        return item == null ? ItemStack.field_190927_a : new ItemStack(item);
    }

    @Override
    public EntityEquipmentSlot getEquipmentSlot() {
        return EntityEquipmentSlot.CHEST;
    }

    @Override
    public boolean isActiveModule() {
        return false;
    }

    @Override
    public ItemStack[] getItemsForModule() {
        return new ItemStack[] {getIcon()};
    }

    @Override
    public ItemModule[] getForrbidenModules() {
        return null;
    }

    @Override
    public GSUtils.Module_Type getType() {
        return GSUtils.Module_Type.SPACESUIT;
    }
}
