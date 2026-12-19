package galaxyspace.api.item;

public interface IModificationItem {
    default galaxyspace.core.prefab.items.modules.ItemModule[] getAvailableModules() { return null; }
    default int getModificationCount(net.minecraft.item.ItemStack a0) { return 0; }
}
