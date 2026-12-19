package micdoodle8.mods.galacticraft.core.energy.tile;

public abstract class EnergyStorageTile extends micdoodle8.mods.galacticraft.core.tile.TileEntityInventory {
    public EnergyStorage storage;
    public EnergyStorageTile(String a0) { super(a0); }
    public float getEnergyStoredGC() { return 0; }
    public float getMaxEnergyStoredGC() { return 0; }
}
