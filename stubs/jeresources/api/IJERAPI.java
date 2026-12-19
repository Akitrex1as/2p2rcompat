package jeresources.api;

public interface IJERAPI {
    default jeresources.api.IMobRegistry getMobRegistry() { return null; }
    default net.minecraft.world.World getWorld() { return null; }
}
