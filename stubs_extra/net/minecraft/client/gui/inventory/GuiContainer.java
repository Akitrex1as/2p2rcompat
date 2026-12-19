package net.minecraft.client.gui.inventory;

public abstract class GuiContainer extends net.minecraft.client.gui.GuiScreen {
    protected int field_146999_f;
    protected int field_147000_g;
    protected int field_147003_i;
    protected int field_147009_r;
    public GuiContainer(net.minecraft.inventory.Container a0) {}
    protected abstract void func_146976_a(float a0, int a1, int a2);
    protected void func_146979_b(int a0, int a1) { }
    protected void func_191948_b(int a0, int a1) { }
    protected GuiContainer() {}
    public void func_73863_a(int a0, int a1, float a2) { }
    public void func_73866_w_() { }
    public int getGuiLeft() { return 0; }
    public int getGuiTop() { return 0; }
    public void func_184098_a(net.minecraft.inventory.Slot a0, int a1, int a2, net.minecraft.inventory.ClickType a3) { }
    public void func_146281_b() { }
    protected void func_73864_a(int a0, int a1, int a2) throws java.io.IOException { }
    public void func_73876_c() { }
}
