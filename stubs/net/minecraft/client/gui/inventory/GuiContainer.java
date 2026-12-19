package net.minecraft.client.gui.inventory;

public abstract class GuiContainer extends net.minecraft.client.gui.GuiScreen {
    public GuiContainer(net.minecraft.inventory.Container a0) {}
    protected GuiContainer() {}
    public void onGuiClosed() { }
    protected void drawGuiContainerBackgroundLayer(float a0, int a1, int a2) { }
    protected void drawGuiContainerForegroundLayer(int a0, int a1) { }
    public void handleMouseClick(net.minecraft.inventory.Slot a0, int a1, int a2, net.minecraft.inventory.ClickType a3) { }
    public void drawScreen(int a0, int a1, float a2) { }
    protected void mouseClicked(int a0, int a1, int a2) { }
    public void initGui() { }
    public boolean doesGuiPauseGame() { return false; }
    protected void keyTyped(char a0, int a1) { }
    public void updateScreen() { }
    public int getGuiLeft() { return 0; }
    public int getGuiTop() { return 0; }
}
