package micdoodle8.mods.galacticraft.core.energy.tile;

public abstract class TileBaseElectricBlock extends micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectrical implements micdoodle8.mods.galacticraft.api.tile.IDisableableMachine, micdoodle8.mods.galacticraft.api.transmission.tile.IConnector, ic2.api.tile.IWrenchable {
    public micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage storage;
    public boolean getDisabled(int a0) { return false; }
}
