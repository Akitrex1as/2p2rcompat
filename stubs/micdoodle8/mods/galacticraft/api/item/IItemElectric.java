package micdoodle8.mods.galacticraft.api.item;

public interface IItemElectric {
    default float discharge(net.minecraft.item.ItemStack a0, float a1, boolean a2) { return 0; }
    default float getElectricityStored(net.minecraft.item.ItemStack a0) { return 0; }
    default float getMaxElectricityStored(net.minecraft.item.ItemStack a0) { return 0; }
    default float recharge(net.minecraft.item.ItemStack a0, float a1, boolean a2) { return 0; }
}
