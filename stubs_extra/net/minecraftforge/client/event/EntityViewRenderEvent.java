package net.minecraftforge.client.event;

public abstract class EntityViewRenderEvent extends net.minecraftforge.fml.common.eventhandler.Event {
    public double getRenderPartialTicks() { return 0; }
    public static class CameraSetup extends EntityViewRenderEvent {
        public float getRoll() { return 0; }
        public void setRoll(float roll) { }
        public float getYaw() { return 0; }
        public void setYaw(float yaw) { }
        public float getPitch() { return 0; }
        public void setPitch(float pitch) { }
    }
    public static class RenderFogEvent extends EntityViewRenderEvent {
        public float getFarPlaneDistance() { return 0; }
        public int getFogMode() { return 0; }
    }
}
