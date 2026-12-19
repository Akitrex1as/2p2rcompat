package net.minecraft.entity.passive;

public class EntityVillager extends net.minecraft.entity.EntityAgeable implements net.minecraft.entity.INpc, net.minecraft.entity.IMerchant {
    public static interface ITradeList {
        default void addMerchantRecipe(net.minecraft.entity.IMerchant a0, net.minecraft.village.MerchantRecipeList a1, java.util.Random a2) { }
    }
}
