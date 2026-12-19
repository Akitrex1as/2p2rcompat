package galaxyspace.core.prefab.items.modules;

public abstract class ItemModule {
    public ItemModule() {}
    public net.minecraft.inventory.EntityEquipmentSlot getEquipmentSlot() { return null; }
    public galaxyspace.core.prefab.items.modules.ItemModule[] getForrbidenModules() { return null; }
    public net.minecraft.item.ItemStack getIcon() { return null; }
    public net.minecraft.item.ItemStack[] getItemsForModule() { return null; }
    public java.lang.String getName() { return null; }
    public galaxyspace.core.util.GSUtils.Module_Type getType() { return null; }
    public boolean isActiveModule() { return false; }
}
