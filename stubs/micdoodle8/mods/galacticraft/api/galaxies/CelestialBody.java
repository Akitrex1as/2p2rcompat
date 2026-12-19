package micdoodle8.mods.galacticraft.api.galaxies;

public abstract class CelestialBody extends micdoodle8.mods.galacticraft.api.galaxies.CelestialObject implements java.lang.Comparable<micdoodle8.mods.galacticraft.api.galaxies.CelestialBody> {
    public micdoodle8.mods.galacticraft.api.world.AtmosphereInfo atmosphere;
    public net.minecraft.util.ResourceLocation getBodyIcon() { return null; }
    public int getDimensionID() { return 0; }
    public java.lang.String getName() { return null; }
    public int getTierRequirement() { return 0; }
    public java.lang.String getTranslationKey() { return null; }
    public boolean isReachable() { return false; }
}
