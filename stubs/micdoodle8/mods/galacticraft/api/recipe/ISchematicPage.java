package micdoodle8.mods.galacticraft.api.recipe;

public interface ISchematicPage extends java.lang.Comparable<micdoodle8.mods.galacticraft.api.recipe.ISchematicPage> {
    default int getGuiID() { return 0; }
    default int getPageID() { return 0; }
    default net.minecraft.item.ItemStack getRequiredItem() { return null; }
    default net.minecraft.inventory.Container getResultContainer(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.math.BlockPos a1) { return null; }
    default net.minecraft.client.gui.GuiScreen getResultScreen(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.math.BlockPos a1) { return null; }
}
