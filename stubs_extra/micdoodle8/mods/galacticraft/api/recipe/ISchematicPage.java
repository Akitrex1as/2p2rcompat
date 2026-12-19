package micdoodle8.mods.galacticraft.api.recipe;

public interface ISchematicPage extends java.lang.Comparable<micdoodle8.mods.galacticraft.api.recipe.ISchematicPage> {
    int getPageID();
    int getGuiID();
    net.minecraft.item.ItemStack getRequiredItem();
    net.minecraft.client.gui.GuiScreen getResultScreen(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.math.BlockPos a1);
    net.minecraft.inventory.Container getResultContainer(net.minecraft.entity.player.EntityPlayer a0, net.minecraft.util.math.BlockPos a1);
}
