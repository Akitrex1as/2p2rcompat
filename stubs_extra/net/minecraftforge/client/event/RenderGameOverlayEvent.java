package net.minecraftforge.client.event;

public class RenderGameOverlayEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public float getPartialTicks() { return 0; }
    public net.minecraft.client.gui.ScaledResolution getResolution() { return null; }
    public RenderGameOverlayEvent.ElementType getType() { return null; }
    public static enum ElementType { ALL, HELMET, PORTAL, CROSSHAIRS }
    public static class Post extends RenderGameOverlayEvent { }
}
