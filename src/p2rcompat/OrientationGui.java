package p2rcompat;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

/**
 * The orientation module's NASA Workbench page, laid out like Galacticraft's buggy page (same size, back and next
 * buttons, player inventory below). Empty input slots show their part greyed out, since the page has no JEI category.
 */
public final class OrientationGui extends GuiContainer implements ISchematicResultPage {

    private static final ResourceLocation TEXTURE = new ResourceLocation("2p2rcompat", "textures/gui/orientation_bench.png");

    private final OrientationContainer container;
    private int pageIndex;

    public OrientationGui(EntityPlayer player, BlockPos pos) {
        this(new OrientationContainer(player, pos));
    }

    private OrientationGui(OrientationContainer container) {
        super(container);
        this.container = container;
        this.xSize = 176;
        this.ySize = 221;
    }

    public void setPageIndex(int index) {
        this.pageIndex = index;
    }

    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        int x = this.width / 2 - 130;
        int y = this.height / 2 - 110;
        this.buttonList.add(new GuiButton(0, x, y, 40, 20, I18n.format("gui.button.back.name")));
        this.buttonList.add(new GuiButton(1, x, y + 25, 40, 20, I18n.format("gui.button.next.name")));
    }

    protected void actionPerformed(GuiButton button) {
        if (!button.enabled) {
            return;
        }
        if (button.id == 0) {
            SchematicRegistry.flipToLastPage(this, this.pageIndex);
        } else if (button.id == 1) {
            SchematicRegistry.flipToNextPage(this, this.pageIndex);
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("schematic.p2r_orientation.name"), 7, 7, 4210752);
        this.fontRenderer.drawSplitString(I18n.format("p2rcompat.schematic.orientation.info"), 7, 20, 162, 0x5A5A5A);
        this.fontRenderer.drawString(I18n.format("container.inventory"), 8, 127, 4210752);
    }

    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);
        // the part each empty slot takes, faded
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < OrientationContainer.INPUTS; i++) {
            ItemStack in = this.container.inventorySlots.get(i).getStack();
            ItemStack ghost = OrientationContainer.part(i);
            if ((in == null || in.isEmpty()) && !ghost.isEmpty()) {
                this.itemRender.renderItemAndEffectIntoGUI(ghost, left + OrientationContainer.POS[i][0], top + OrientationContainer.POS[i][1]);
            }
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        for (int i = 0; i < OrientationContainer.INPUTS; i++) {
            ItemStack in = this.container.inventorySlots.get(i).getStack();
            if (in == null || in.isEmpty()) {
                int x = left + OrientationContainer.POS[i][0];
                int y = top + OrientationContainer.POS[i][1];
                net.minecraft.client.gui.Gui.drawRect(x, y, x + 16, y + 16, 0xA08B8B8B);
            }
        }
        GlStateManager.enableDepth();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
