package micdoodle8.mods.galacticraft.core.entities;

public class EntityAlienVillager extends net.minecraft.entity.EntityAgeable implements net.minecraft.entity.IMerchant, net.minecraft.entity.INpc, micdoodle8.mods.galacticraft.api.entity.IEntityBreathable {
    public EntityAlienVillager(net.minecraft.world.World a0) {}
    protected EntityAlienVillager() {}
    public static interface ITradeList {
        default void modifyMerchantRecipeList(net.minecraft.village.MerchantRecipeList a0, java.util.Random a1) { }
    }
}
