package galaxyspace.api.item;

public interface IJetpackArmor {
    default boolean canFly(net.minecraft.item.ItemStack a0, net.minecraft.entity.player.EntityPlayer a1) { return false; }
    default boolean isActivated(net.minecraft.item.ItemStack a0) { return false; }
    default void switchState(net.minecraft.item.ItemStack a0, boolean a1) { }
}
