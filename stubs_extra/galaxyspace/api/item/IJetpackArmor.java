package galaxyspace.api.item;

public interface IJetpackArmor {
    boolean canFly(net.minecraft.item.ItemStack a0, net.minecraft.entity.player.EntityPlayer a1);
    boolean isActivated(net.minecraft.item.ItemStack a0);
    void decrementFuel(net.minecraft.item.ItemStack a0);
    void switchState(net.minecraft.item.ItemStack a0, boolean a1);
}
