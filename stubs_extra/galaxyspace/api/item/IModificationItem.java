package galaxyspace.api.item;

public interface IModificationItem {
    galaxyspace.core.util.GSUtils.Module_Type getType(net.minecraft.item.ItemStack a0);
    galaxyspace.core.prefab.items.modules.ItemModule[] getAvailableModules();
    int getModificationCount(net.minecraft.item.ItemStack a0);
}
