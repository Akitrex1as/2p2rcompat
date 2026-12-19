package micdoodle8.mods.galacticraft.api.prefab.entity;

public abstract class EntitySpaceshipBase extends net.minecraft.entity.Entity implements micdoodle8.mods.galacticraft.core.network.IPacketReceiver, micdoodle8.mods.galacticraft.api.entity.IIgnoreShift, micdoodle8.mods.galacticraft.api.entity.ITelemetry {
    public net.minecraftforge.fluids.FluidTank fuelTank;
    public int launchPhase;
    public float getRenderOffsetY() { return 0; }
    public void setLaunchPhase(micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase a0) { }
    public static enum EnumLaunchPhase {
        UNIGNITED, IGNITED, LAUNCHED, LANDING;
    }
}
