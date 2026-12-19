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
        item.func_77655_b("p2rcompat.schematic_missile");
        item.func_77625_d(1);
        item.func_77637_a(net.minecraft.creativetab.CreativeTabs.field_78029_e);
        return item;
    }

    public static final class SchematicItem extends Item {
        @Override
        @SideOnly(Side.CLIENT)
        public void func_77624_a(ItemStack stack, net.minecraft.world.World world, java.util.List<String> tooltip,
                                 net.minecraft.client.util.ITooltipFlag flag) {
            tooltip.add(net.minecraft.client.resources.I18n.func_135052_a("p2rcompat.schematic.missile.tip"));
        }
    }
}
