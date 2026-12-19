package micdoodle8.mods.galacticraft.api.world;

public interface IGalacticraftWorldProvider {
    default float getThermalLevelModifier() { return 0; }
    default boolean hasNoAtmosphere() { return false; }
}
