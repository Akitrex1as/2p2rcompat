package net.minecraft.client.gui.inventory;

public abstract class GuiContainer extends net.minecraft.client.gui.GuiScreen {
    protected int xSize;
    protected int ySize;
    protected int guiLeft;
    protected int guiTop;
    public GuiContainer(net.minecraft.inventory.Container a0) {}
    protected abstract void drawGuiContainerBackgroundLayer(float a0, int a1, int a2);
    protected void drawGuiContainerForegroundLayer(int a0, int a1) { }
    protected void renderHoveredToolTip(int a0, int a1) { }
    protected GuiContainer() {}
    public void drawScreen(int a0, int a1, float a2) { }
    public void initGui() { }
    public int getGuiLeft() { return 0; }
    public int getGuiTop() { return 0; }
    public void handleMouseClick(net.minecraft.inventory.Slot a0, int a1, int a2, net.minecraft.inventory.ClickType a3) { }
    public void onGuiClosed() { }
    protected void mouseClicked(int a0, int a1, int a2) throws java.io.IOException { }
    public void updateScreen() { }
}
