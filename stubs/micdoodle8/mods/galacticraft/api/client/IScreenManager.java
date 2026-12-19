package micdoodle8.mods.galacticraft.api.client;

public interface IScreenManager {
    default net.minecraft.world.WorldProvider getWorldProvider() { return null; }
}
