package net.minecraftforge.event.entity;

public class EntityTravelToDimensionEvent extends net.minecraftforge.event.entity.EntityEvent {
    public int getDimension() { return 0; }
    public net.minecraft.entity.Entity getEntity() { return null; }
    public void setCanceled(boolean a0) { }
}
