package p2rcompat.trade;

import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager.ITradeList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

final class FantasyWeaponTrade implements ITradeList {
   private static final String[][] WEAPONS = new String[][]{
      {"Стародавній важкий клинок", "minecraft:diamond_sword", "24"},
      {"Лазурна велика сокира", "minecraft:diamond_axe", "24"},
      {"Лазурний дворучний меч", "minecraft:diamond_sword", "24"},
      {"Лазурна шабля", "minecraft:iron_sword", "14"},
      {"Лазурна коса", "minecraft:iron_sword", "16"},
      {"Лазурний короткий меч", "minecraft:iron_sword", "12"},
      {"Кривавий клинок помсти", "minecraft:diamond_sword", "26"},
      {"Підступний кийок", "minecraft:iron_sword", "14"},
      {"Клеймор", "minecraft:iron_sword", "14"},
      {"Підступний тесак", "minecraft:iron_sword", "14"},
      {"Багряний тесак", "minecraft:iron_sword", "16"},
      {"Демонічний меч", "minecraft:diamond_sword", "26"},
      {"Клинок демонічної крові", "minecraft:diamond_sword", "28"},
      {"Дворучний меч винищувача демонів", "minecraft:diamond_sword", "30"},
      {"Драконячий меч", "minecraft:diamond_sword", "28"},
      {"Жертовний тесак", "minecraft:iron_sword", "16"},
      {"Залізна бойова сокира", "minecraft:iron_axe", "12"},
      {"Залізний палаш", "minecraft:iron_sword", "10"},
      {"Залізна булава", "minecraft:iron_sword", "10"},
      {"Місячне сяйво", "minecraft:diamond_sword", "26"},
      {"Меч природи", "minecraft:iron_sword", "14"},
      {"Окулус", "minecraft:diamond_sword", "24"},
      {"Пронизувач", "minecraft:iron_sword", "12"},
      {"Залізна алебарда", "minecraft:iron_sword", "12"},
      {"Рунічний пронизувач", "minecraft:diamond_sword", "24"},
      {"Сокира скелета", "minecraft:iron_axe", "12"},
      {"Павучий меч", "minecraft:iron_sword", "12"},
      {"Рубник", "minecraft:iron_axe", "16"},
      {"Підступна сокира", "minecraft:iron_axe", "14"},
      {"Дерев'яний кийок", "minecraft:wooden_sword", "10"}
   };

   public void func_190888_a(IMerchant var1, MerchantRecipeList var2, Random var3) {
      if (!(var3.nextFloat() >= 0.25F)) {
         String[] var4 = WEAPONS[var3.nextInt(WEAPONS.length)];
         ItemStack var5 = new ItemStack(Item.func_111206_d(var4[1]));
         var5.func_151001_c(var4[0]);
         EnchantmentHelper.func_77504_a(var3, var5, 15 + var3.nextInt(16), false);
         ItemStack var6 = new ItemStack(Item.func_111206_d("minecraft:emerald"), Integer.parseInt(var4[2]) + var3.nextInt(6));
         var2.add(new MerchantRecipe(var6, var5));
      }
   }
}
