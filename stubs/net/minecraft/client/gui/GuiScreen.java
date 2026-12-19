package net.minecraft.client.gui;

public abstract class GuiScreen extends net.minecraft.client.gui.Gui implements net.minecraft.client.gui.GuiYesNoCallback {
    public net.minecraft.client.gui.FontRenderer fontRenderer;
    public java.util.List<net.minecraft.client.gui.GuiButton> buttonList;
    public int width;
    public int height;
    public net.minecraft.client.Minecraft mc;
    public GuiScreen() {}
    public void drawDefaultBackground() { }
    public void drawHoveringText(java.lang.String a0, int a1, int a2) { }
    public void onGuiClosed() { }
    public void drawHoveringText(java.util.List<java.lang.String> a0, int a1, int a2) { }
    protected void actionPerformed(net.minecraft.client.gui.GuiButton a0) { }
    public void drawScreen(int a0, int a1, float a2) { }
    protected void mouseClicked(int a0, int a1, int a2) { }
    public void initGui() { }
    public boolean doesGuiPauseGame() { return false; }
    protected void keyTyped(char a0, int a1) { }
    public void updateScreen() { }
}
