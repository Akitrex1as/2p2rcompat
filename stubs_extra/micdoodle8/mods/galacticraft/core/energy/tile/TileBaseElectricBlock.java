package micdoodle8.mods.galacticraft.core.energy.tile;

public abstract class TileBaseElectricBlock extends EnergyStorageTile {
    public boolean hasEnoughEnergyToRun;
    public boolean noRedstoneControl;
    public TileBaseElectricBlock(String a0) { super(a0); }
    public abstract boolean shouldUseEnergy();
    public abstract net.minecraft.util.EnumFacing getElectricInputDirection();
    public abstract net.minecraft.item.ItemStack getBatteryInSlot();
    public abstract net.minecraft.util.EnumFacing getFront();
    public void func_73660_a() { }
    public boolean getDisabled(int a0) { return false; }
    public java.util.EnumSet<net.minecraft.util.EnumFacing> getElectricalInputDirections() { return null; }
    public boolean canConnect(net.minecraft.util.EnumFacing a0, micdoodle8.mods.galacticraft.api.transmission.NetworkType a1) { return false; }
    public net.minecraft.nbt.NBTTagCompound func_189515_b(net.minecraft.nbt.NBTTagCompound a0) { return null; }
    public void func_145839_a(net.minecraft.nbt.NBTTagCompound a0) { }
}
