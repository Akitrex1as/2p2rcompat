package p2rcompat.missile;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * The missile's schematic: the key in GalaxySpace's rocket assembler (MissileParts), like the assembler's own rocket
 * keys, but it stays in the slot after each missile. Found in Moon dungeon chests (scripts/loot.zs).
 */
public final class MissileSchematic {

    private MissileSchematic() {
    }

    static Item createItem() {
        Item item = new SchematicItem();
        item.setRegistryName("2p2rcompat", "schematic_missile");
        item.setTranslationKey("p2rcompat.schematic_missile");
        item.setMaxStackSize(1);
        item.setCreativeTab(net.minecraft.creativetab.CreativeTabs.TRANSPORTATION);
        return item;
    }

    public static final class SchematicItem extends Item {
        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, net.minecraft.world.World world, java.util.List<String> tooltip,
                                 net.minecraft.client.util.ITooltipFlag flag) {
            tooltip.add(net.minecraft.client.resources.I18n.format("p2rcompat.schematic.missile.tip"));
        }
    }
}
