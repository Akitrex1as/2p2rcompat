package p2rcompat;

import jeresources.api.IJERAPI;
import jeresources.api.conditionals.Conditional;
import jeresources.api.drop.LootDrop;
import jeresources.api.render.TextModifier;
import jeresources.compatibility.JERAPI;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Just Enough Resources reads mob drops from loot tables. Quark drops its Ender Dragon Scale from an event instead, so
 * JER never showed it. Registers the dragon with that drop.
 */
final class JerDrops {

    private JerDrops() {
    }

    static void register() {
        try {
            Item scale = Item.getByNameOrId("quark:enderdragon_scale");
            if (scale == null) {
                return;
            }
            IJERAPI api = JERAPI.getInstance();
            Entity dragon = EntityList.createEntityByIDFromName(new ResourceLocation("minecraft:ender_dragon"), api.getWorld());
            if (!(dragon instanceof EntityLivingBase)) {
                return;
            }
            Conditional respawned = new Conditional("Лише з повторно викликаного дракона", TextModifier.purple);
            api.getMobRegistry().register((EntityLivingBase) dragon, new LootDrop(new ItemStack(scale), 1, 1, respawned));
            System.out.println("[2P2Rcompat] JER: Ender Dragon Scale added to the Ender Dragon");
        } catch (RuntimeException | LinkageError e) {
            System.out.println("[2P2Rcompat] JER: could not add the dragon scale drop: " + e);
        }
    }
}
