package galaxyspace.core.prefab.items.modules;

public abstract class ItemModule {
    public ItemModule() {}
    public abstract java.lang.String getName();
    public abstract net.minecraft.item.ItemStack getIcon();
    public abstract net.minecraft.inventory.EntityEquipmentSlot getEquipmentSlot();
    public abstract boolean isActiveModule();
    public abstract net.minecraft.item.ItemStack[] getItemsForModule();
    public abstract galaxyspace.core.prefab.items.modules.ItemModule[] getForrbidenModules();
    public abstract galaxyspace.core.util.GSUtils.Module_Type getType();
    public int getDischargeCount() { return 0; }
    public void onUpdate(net.minecraft.world.World a0, net.minecraft.entity.player.EntityPlayer a1, net.minecraft.item.ItemStack a2, boolean a3) { }
    public boolean isLoading() { return false; }
}
