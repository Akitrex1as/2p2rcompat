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

final class JerDrops {
   private JerDrops() {
   }

   static void register() {
      try {
         Item var0 = Item.func_111206_d("quark:enderdragon_scale");
         if (var0 == null) {
            return;
         }

         IJERAPI var1 = JERAPI.getInstance();
         Entity var2 = EntityList.func_188429_b(new ResourceLocation("minecraft:ender_dragon"), var1.getWorld());
         if (!(var2 instanceof EntityLivingBase)) {
            return;
         }

         Conditional var3 = new Conditional("Лише з повторно викликаного дракона", new TextModifier[]{TextModifier.purple});
         var1.getMobRegistry().register((EntityLivingBase)var2, new LootDrop[]{new LootDrop(new ItemStack(var0), 1, 1, new Conditional[]{var3})});
         System.out.println("[2P2Rcompat] JER: Ender Dragon Scale added to the Ender Dragon");
      } catch (LinkageError | RuntimeException var4) {
         System.out.println("[2P2Rcompat] JER: could not add the dragon scale drop: " + var4);
      }
   }
}
