package p2rcompat.missile;

import java.util.UUID;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Galacticraft's laser turret as missile defence (LaserTurretMissileMixin). It aims at falling missiles within REACH
 * blocks (horizontally, as at meteors) that its owner did not launch, once they come below its ceiling: the build limit,
 * or a little above the turret if it stands higher. Until then it keeps its charge for them. One hit brings a missile
 * down. As in Galacticraft, a redstone signal or a lack of power switches the turret off.
 */
public final class Turrets {

    static final double REACH = 90.0;
    static final int CEILING = 256, ABOVE_TURRET = 32;
    /** Energy a shot takes, as in Galacticraft. */
    private static final float SHOT = 1000.0F;

    private Turrets() {
    }

    /** The nearest missile the turret should shoot now, or null. */
    public static Entity target(TileEntity turret, UUID owner) {
        return find(turret, owner, false);
    }

    /** A missile in reach is still above the ceiling: the turret takes no other target meanwhile. */
    public static boolean waiting(TileEntity turret, UUID owner) {
        return find(turret, owner, true) != null;
    }

    public static boolean isMissile(Entity e) {
        return e instanceof EntityMissile;
    }

    private static EntityMissile find(TileEntity turret, UUID owner, boolean anyHeight) {
        World world = turret.func_145831_w();
        if (world == null || world.field_72995_K || Threats.ACTIVE.isEmpty() || !working(turret)) return null;
        BlockPos pos = turret.func_174877_v();
        String ownerId = owner == null ? "" : owner.toString();
        double ceiling = Math.max(CEILING, pos.func_177956_o() + ABOVE_TURRET);
        EntityMissile best = null;
        double bestD = REACH * REACH;
        for (Entity e : world.field_72996_f) {
            if (!(e instanceof EntityMissile)) continue;
            EntityMissile missile = (EntityMissile) e;
            if (!missile.falling() || ownerId.equals(missile.launcherId)) continue;
            if (!anyHeight && e.field_70163_u > ceiling) continue;
            double dx = e.field_70165_t - (pos.func_177958_n() + 0.5), dz = e.field_70161_v - (pos.func_177952_p() + 0.5);
            double d = dx * dx + dz * dz;
            if (d <= bestD) {
                bestD = d;
                best = missile;
            }
        }
        return best;
    }

    private static boolean working(TileEntity turret) {
        if (turret.func_145831_w().func_175640_z(turret.func_174877_v())) return false;
        if (!(turret instanceof TileBaseElectricBlock)) return true;
        TileBaseElectricBlock machine = (TileBaseElectricBlock) turret;
        return machine.storage.getEnergyStoredGC() > SHOT && !machine.getDisabled(0);
    }

    /** The turret has fired at this entity: a missile bursts a moment later (EntityMissile.hitByLaser). */
    public static void shot(TileEntity turret, int entityId) {
        World world = turret.func_145831_w();
        if (world == null || world.field_72995_K) return;
        Entity e = world.func_73045_a(entityId);
        if (!(e instanceof EntityMissile)) return;
        System.out.println("[2P2Rcompat] Лазерна турель на " + turret.func_174877_v() + " (світ "
                + world.field_73011_w.getDimension() + ") стріляє по ракеті " + ((EntityMissile) e).launcherName
                + " на висоті " + (int) e.field_70163_u);
        ((EntityMissile) e).hitByLaser();
    }
}
