package p2rcompat;

import galaxyspace.api.item.IJetpackArmor;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * The jetpack's tooltip says whether it has the orientation module (OrientationModule); a suit's chestplate says so once
 * it has. The module's schematic tells where to use it.
 */
public final class JetpackTooltip {

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.func_190926_b()) {
            return;
        }
        if (OrientationSchematic.item != null && stack.func_77973_b() == OrientationSchematic.item) {
            add(event, "p2rcompat.schematic.orientation.tip1");
            add(event, "p2rcompat.schematic.orientation.tip2");
        } else if (stack.func_77973_b() instanceof IJetpackArmor) {
            if (OrientationModule.installed(stack)) {
                add(event, "p2rcompat.jetpack.oriented");
            } else if (stack.func_77973_b().getClass().getSimpleName().equals("ItemJetpack")) {
                add(event, "p2rcompat.jetpack.vertical");
            }
        }
    }

    private static void add(ItemTooltipEvent event, String key) {
        event.getToolTip().add(I18n.func_135052_a(key));
    }
}
