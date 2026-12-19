package net.minecraftforge.client.event;

public class GuiScreenEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public net.minecraft.client.gui.GuiScreen getGui() { return null; }
    public static class ActionPerformedEvent extends net.minecraftforge.client.event.GuiScreenEvent {
        public net.minecraft.client.gui.GuiButton getButton() { return null; }
        public static class Post extends net.minecraftforge.client.event.GuiScreenEvent.ActionPerformedEvent {
            public net.minecraft.client.gui.GuiButton getButton() { return null; }
            public net.minecraft.client.gui.GuiScreen getGui() { return null; }
        }
    }
    public static class DrawScreenEvent extends net.minecraftforge.client.event.GuiScreenEvent {
        public static class Post extends net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent {
            public net.minecraft.client.gui.GuiScreen getGui() { return null; }
        }
    }
    public static class InitGuiEvent extends net.minecraftforge.client.event.GuiScreenEvent {
        public java.util.List<net.minecraft.client.gui.GuiButton> getButtonList() { return null; }
        public static class Post extends net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent {
            public java.util.List getButtonList() { return null; }
            public net.minecraft.client.gui.GuiScreen getGui() { return null; }
        }
        public static class Pre extends net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent {
        }
    }
}
