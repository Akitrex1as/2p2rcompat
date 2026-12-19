package micdoodle8.mods.galacticraft.api.prefab.entity;

public abstract class EntityAutoRocket extends micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase implements micdoodle8.mods.galacticraft.api.entity.ILandable, net.minecraft.inventory.IInventory, micdoodle8.mods.galacticraft.api.entity.IEntityNoisy {
    public net.minecraft.util.math.BlockPos targetVec;
    public void failRocket() { }
    public void onLaunch() { }
    public void stopRocketSound() { }
}
