package net.minecraft.client.gui;

public abstract class GuiScreen extends net.minecraft.client.gui.Gui implements net.minecraft.client.gui.GuiYesNoCallback {
    public int width;
    public int height;
    protected java.util.List<net.minecraft.client.gui.GuiButton> buttonList;
    public net.minecraft.client.Minecraft mc;
    protected net.minecraft.client.gui.FontRenderer fontRenderer;
    protected net.minecraft.client.renderer.RenderItem itemRender;
    public void initGui() { }
    protected void actionPerformed(net.minecraft.client.gui.GuiButton a0) throws java.io.IOException { }
    public void drawScreen(int a0, int a1, float a2) { }
    public void drawDefaultBackground() { }
    protected void mouseClicked(int a0, int a1, int a2) throws java.io.IOException { }
    public boolean doesGuiPauseGame() { return false; }
    protected void keyTyped(char a0, int a1) throws java.io.IOException { }
    public void updateScreen() { }
    public GuiScreen() {}
    public void onGuiClosed() { }
    public void drawHoveringText(java.util.List<String> a0, int a1, int a2) { }
}
