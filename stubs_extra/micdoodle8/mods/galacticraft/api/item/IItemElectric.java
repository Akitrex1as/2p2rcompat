package micdoodle8.mods.galacticraft.api.item;

public interface IItemElectric {
    float discharge(net.minecraft.item.ItemStack a0, float a1, boolean a2);
    float getElectricityStored(net.minecraft.item.ItemStack a0);
    float getMaxElectricityStored(net.minecraft.item.ItemStack a0);
    float recharge(net.minecraft.item.ItemStack a0, float a1, boolean a2);
}
