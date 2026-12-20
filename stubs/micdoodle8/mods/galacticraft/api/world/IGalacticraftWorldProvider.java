package micdoodle8.mods.galacticraft.api.world;

public interface IGalacticraftWorldProvider {
    default micdoodle8.mods.galacticraft.api.galaxies.CelestialBody getCelestialBody() { return null; }
    default float getThermalLevelModifier() { return 0; }
    default float getWindLevel() { return 0; }
    default boolean hasNoAtmosphere() { return false; }
    default boolean shouldDisablePrecipitation() { return false; }
}
