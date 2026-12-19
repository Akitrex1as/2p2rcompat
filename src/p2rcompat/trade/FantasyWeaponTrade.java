package p2rcompat.trade;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import java.util.Random;

/**
 * Now and then a weapon smith sells an enchanted weapon whose name gives it a 3D model from the fantasy weapons resource
 * pack (optifine/cit/ua_*.properties there). The pack matches the name, so a name changed here loses its model.
 */
final class FantasyWeaponTrade implements EntityVillager.ITradeList {

    /** Chance that a weapon smith has such a trade. */
    private static final float CHANCE = 0.25F;
    /** Enchantment level 15-30, like the best enchanting tables. */
    private static final int MIN_LEVEL = 15;
    private static final int LEVEL_SPREAD = 16;
    /** 0-5 emeralds on top of the price. */
    private static final int PRICE_SPREAD = 6;

    /** Name, item, price in emeralds. */
    private static final String[][] WEAPONS = {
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

    @Override
    public void addMerchantRecipe(IMerchant merchant, MerchantRecipeList recipes, Random random) {
        if (random.nextFloat() >= CHANCE) {
            return;
        }
        String[] weapon = WEAPONS[random.nextInt(WEAPONS.length)];
        ItemStack stack = new ItemStack(Item.getByNameOrId(weapon[1]));
        stack.setStackDisplayName(weapon[0]);
        EnchantmentHelper.addRandomEnchantment(random, stack, MIN_LEVEL + random.nextInt(LEVEL_SPREAD), false);
        int emeralds = Integer.parseInt(weapon[2]) + random.nextInt(PRICE_SPREAD);
        ItemStack price = new ItemStack(Item.getByNameOrId("minecraft:emerald"), emeralds);
        recipes.add(new MerchantRecipe(price, stack));
    }
}
