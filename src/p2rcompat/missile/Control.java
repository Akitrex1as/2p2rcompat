package p2rcompat.missile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.energy.tile.EnergyStorage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

/**
 * The «Пуск» tab of the mission control station, on the server: which missiles it controls (on pads within RANGE
 * blocks), which bodies their tiers reach, and the two orders, set target and launch, checked here whatever the
 * screen showed. What a launch takes is Rules'.
 */
final class Control {

    static final String STATION = "galacticresearch:mission_control_station";
    /** Missiles this close to the station (any direction) are its own. */
    static final double RANGE = 24.0;
    private static final int WORLD_EDGE = 30_000_000;

    /** Every body a missile can land on, lowest tier first; built once, from the registry. */
    private static List<MissileNet.Body> allBodies;

    private Control() {
    }

    static boolean isStation(World world, BlockPos pos) {
        return STATION.equals(String.valueOf(world.func_180495_p(pos).func_177230_c().getRegistryName()));
    }

    static List<EntityMissile> missiles(EntityPlayerMP player, BlockPos pos) {
        AxisAlignedBB box = new AxisAlignedBB(pos).func_186662_g(RANGE);
        List<EntityMissile> list = new ArrayList<>(player.field_70170_p.func_72872_a(EntityMissile.class, box));
        list.removeIf(m -> m.field_70128_L);
        list.sort((a, b) -> Double.compare(a.func_174831_c(pos), b.func_174831_c(pos)));
        return list;
    }

    // ------------------------------------------------------------------------------------------- bodies

    private static List<MissileNet.Body> allBodies() {
        if (allBodies == null) {
            List<CelestialBody> found = new ArrayList<>(GalaxyRegistry.getPlanets());
            found.addAll(GalaxyRegistry.getMoons());
            Map<Integer, MissileNet.Body> map = new LinkedHashMap<>();
            for (CelestialBody body : found) {
                int dim = body.getDimensionID();
                int tier = Math.max(1, body.getTierRequirement());
                if (!body.isReachable() || dim == -1 || map.containsKey(dim) || tier > MissileItem.TIERS) continue;
                map.put(dim, body(dim, tier, body.getTranslationKey()));
            }
            List<MissileNet.Body> list = new ArrayList<>(map.values());
            list.sort((a, b) -> a.minTier != b.minTier ? Integer.compare(a.minTier, b.minTier) : a.key.compareTo(b.key));
            allBodies = list;
        }
        return allBodies;
    }

    private static MissileNet.Body body(int dim, int minTier, String key) {
        MissileNet.Body b = new MissileNet.Body();
        b.dim = dim;
        b.minTier = minTier;
        b.key = key;
        return b;
    }

    /** Bodies the missiles here can reach, each with the lowest tier that gets there; this body first, any tier. */
    static List<MissileNet.Body> bodies(EntityPlayerMP player) {
        int here = player.field_70170_p.field_73011_w.getDimension();
        List<MissileNet.Body> list = new ArrayList<>();
        list.add(body(here, 1, Missiles.bodyKey(here)));
        for (MissileNet.Body b : allBodies()) if (b.dim != here) list.add(b);
        return list;
    }

    private static boolean reaches(EntityPlayerMP player, EntityMissile missile, int dim) {
        for (MissileNet.Body b : bodies(player)) {
            if (b.dim == dim) return b.minTier <= missile.tier;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------- the screen

    /** Opens the tab, or refreshes it, with the answer to the last order. */
    static void show(EntityPlayerMP player, BlockPos pos, String status, Object... args) {
        MissileNet.ToClient m = new MissileNet.ToClient();
        m.pos = pos.func_177986_g();
        m.here = player.field_70170_p.field_73011_w.getDimension();
        EnergyStorage battery = Rules.station(player.field_70170_p, pos);
        if (battery != null) m.power = (int) battery.getEnergyStoredGC();
        m.status = status;
        for (Object a : args) m.args.add(String.valueOf(a));
        for (EntityMissile missile : missiles(player, pos)) {
            MissileNet.Entry e = new MissileNet.Entry();
            e.id = missile.func_145782_y();
            e.tier = missile.tier;
            e.fuel = missile.fuelTank.getFluidAmount();
            e.capacity = missile.fuelTank.getCapacity();
            e.need = missile.fuelNeeded();
            e.energy = missile.creative ? 0 : (int) Rules.guidance(missile.warhead);
            e.hasTarget = missile.hasTarget;
            e.launched = missile.launchPhase != EntitySpaceshipBase.EnumLaunchPhase.UNIGNITED.ordinal();
            e.dim = missile.targetDim;
            e.x = missile.targetX;
            e.z = missile.targetZ;
            e.warhead = missile.warhead;
            m.missiles.add(e);
        }
        m.bodies.addAll(bodies(player));
        Missiles.net.sendTo(m, player);
    }

    private static void refuse(EntityPlayerMP player, BlockPos pos, Object[] why) {
        show(player, pos, (String) why[0], Arrays.copyOfRange(why, 1, why.length));
    }

    /** Back to one of the station's own tabs, as its own tab buttons open them (gui 2 missions, 3 locator). */
    private static void openStationTab(EntityPlayerMP player, BlockPos pos, boolean locator) {
        ModContainer mod = Loader.instance().getIndexedModList().get("galacticresearch");
        if (mod == null) return;
        if (locator) {
            TileEntity tile = player.field_70170_p.func_175625_s(pos);
            try {
                tile.getClass().getMethod("fetchPlayerStations", EntityPlayer.class).invoke(tile, player);
            } catch (ReflectiveOperationException | RuntimeException e) {
                System.out.println("[2P2Rcompat] Локатор станції: " + e);
            }
        }
        player.openGui(mod.getMod(), locator ? 3 : 2, player.field_70170_p, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    }

    // ------------------------------------------------------------------------------------------- orders

    static void request(EntityPlayerMP player, MissileNet.ToServer m) {
        BlockPos pos = BlockPos.func_177969_a(m.pos);
        if (player.func_174831_c(pos) > 64.0 || !isStation(player.field_70170_p, pos)) return;
        switch (m.kind) {
            case MissileNet.ToServer.OPEN:
                // leaving the station's own tab: close its container here, without the packet that would close the
                // client's screen (and grab the mouse) before the «Пуск» tab opens
                player.func_71128_l();
                show(player, pos, "");
                return;
            case MissileNet.ToServer.REFRESH:
                show(player, pos, "");
                return;
            case MissileNet.ToServer.MISSIONS:
            case MissileNet.ToServer.LOCATOR:
                openStationTab(player, pos, m.kind == MissileNet.ToServer.LOCATOR);
                return;
            default:
                break;
        }
        EntityMissile missile = null;
        for (EntityMissile e : missiles(player, pos)) if (e.func_145782_y() == m.id) missile = e;
        if (missile == null) {
            show(player, pos, "p2rcompat.control.gone");
        } else if (missile.launchPhase != EntitySpaceshipBase.EnumLaunchPhase.UNIGNITED.ordinal()) {
            show(player, pos, "p2rcompat.control.already");
        } else if (m.kind == MissileNet.ToServer.TARGET) {
            setTarget(player, pos, missile, m.dim, m.x, m.z);
        } else if (m.kind == MissileNet.ToServer.LAUNCH) {
            launch(player, pos, missile);
        }
    }

    private static void setTarget(EntityPlayerMP player, BlockPos pos, EntityMissile missile, int dim, int x, int z) {
        Object[] why;
        if (Math.abs(x) > WORLD_EDGE || Math.abs(z) > WORLD_EDGE) {
            show(player, pos, "p2rcompat.control.bad_coords");
        } else if (!reaches(player, missile, dim)) {
            show(player, pos, "p2rcompat.control.too_far", missile.tier);
        } else if ((why = Rules.checkTarget(dim, x, z)) != null) {
            refuse(player, pos, why);
        } else {
            missile.hasTarget = true;
            missile.targetDim = dim;
            missile.targetX = x;
            missile.targetZ = z;
            show(player, pos, "p2rcompat.control.target_set");
        }
    }

    private static void launch(EntityPlayerMP player, BlockPos pos, EntityMissile missile) {
        EnergyStorage battery = Rules.station(player.field_70170_p, pos);
        float guidance = missile.creative || battery == null ? 0.0F : Rules.guidance(missile.warhead);
        Object[] why;
        if (missile.warhead.isEmpty()) {
            show(player, pos, "p2rcompat.control.need_warhead");
        } else if (!missile.hasTarget) {
            show(player, pos, "p2rcompat.control.need_target");
        } else if (!reaches(player, missile, missile.targetDim)) {
            show(player, pos, "p2rcompat.control.too_far", missile.tier);
        } else if (missile.fuelTank.getFluidAmount() < missile.fuelNeeded()) {
            show(player, pos, "p2rcompat.control.need_fuel", missile.fuelNeeded(), missile.fuelTank.getFluidAmount());
        } else if (guidance > 0 && battery.getEnergyStoredGC() < guidance) {
            show(player, pos, "p2rcompat.control.need_energy", (int) guidance, (int) battery.getEnergyStoredGC());
        } else if ((why = Rules.checkTarget(missile.targetDim, missile.targetX, missile.targetZ)) != null) {
            refuse(player, pos, why);
        } else {
            if (guidance > 0) battery.extractEnergyGCnoMax(guidance, false);
            missile.launcherName = player.func_70005_c_();
            missile.launcherId = player.func_110124_au().toString();
            missile.threatKey = UUID.randomUUID().toString();
            missile.launch();
            Threats.add(player.field_71133_b, missile.threatKey, missile.targetDim, missile.targetX, missile.targetZ);
            Defence.holdFor(missile);
            Missiles.announce(player.field_70170_p, "p2rcompat.missile.announce.launch", missile.launcherName,
                    Missiles.warheadName(missile.warhead), new TextComponentTranslation(Missiles.bodyKey(missile.targetDim)),
                    Missiles.area(missile.targetX), Missiles.area(missile.targetZ));
            System.out.println("[2P2Rcompat] " + missile.launcherName + " запустив ракету (" + missile.warhead + ") на "
                    + missile.targetX + " " + missile.targetZ + " у світі " + missile.targetDim);
            show(player, pos, "p2rcompat.control.launched");
        }
    }
}
