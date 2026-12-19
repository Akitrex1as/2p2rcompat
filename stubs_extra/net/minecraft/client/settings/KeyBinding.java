package net.minecraft.client.settings;

public class KeyBinding {
    public KeyBinding(String description, int keyCode, String category) { }
    public boolean isKeyDown() { return false; }
    public String getKeyDescription() { return null; }
    public int getKeyCode() { return 0; }
    public net.minecraftforge.client.settings.KeyModifier getKeyModifier() { return null; }
    public void setKeyModifierAndCode(net.minecraftforge.client.settings.KeyModifier keyModifier, int keyCode) { }
    public static void resetKeyBindingArrayAndHash() { }
    protected KeyBinding() {}
}
