package net.minecraftforge.client.event;

public abstract class EntityViewRenderEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public static class CameraSetup extends net.minecraftforge.client.event.EntityViewRenderEvent {
    }
    public static class RenderFogEvent extends net.minecraftforge.client.event.EntityViewRenderEvent {
        public float getFarPlaneDistance() { return 0; }
    }
}
