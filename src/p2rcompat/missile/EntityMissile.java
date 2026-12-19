package p2rcompat.missile;

import java.util.List;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * A combat missile: Galacticraft's cargo rocket (its model, fuel tank, launch pad, fuel loader and climb) carrying a
 * TNT block instead of cargo. The «Пуск» tab of the mission control station (Control) sets its target and launches it.
 * <ol>
 * <li>On the pad it waits for a target and fuel.</li>
 * <li>It climbs as a cargo rocket; the pad's chunk stays loaded meanwhile.</li>
 * <li>At the edge of space it moves DROP_HEIGHT above the target, in this world or another, and falls straight down.</li>
 * <li>It goes off where it lands or crashes (detonate), unless a laser turret brings it down first (hitByLaser).</li>
 * </ol>
 */
public class EntityMissile extends EntityCargoRocket {

    /** Height above the ground at the target where the missile appears and starts falling. */
    private static final int DROP_HEIGHT = 250;
    /** Ticks from a laser hit to the burst: the turret's beam is drawn on the missile meanwhile. */
    private static final int LASER_TICKS = 6;
    /** The warhead's registry name, synced to clients: the renderer paints that TNT on the cargo bay. */
    private static final DataParameter<String> WARHEAD =
            EntityDataManager.func_187226_a(EntityMissile.class, DataSerializers.field_187194_d);

    public int tier = 1;
    public String warhead = "";
    public boolean hasTarget;
    public int targetDim, targetX, targetZ;
    /** The creative missile: no fuel or energy rules. */
    public boolean creative;
    /** Who launched it: the name for the announcements, the UUID so their own turrets let it through. */
    public String launcherName = "", launcherId = "";
    /** Its entry in Threats while it flies. */
    String threatKey = "";

    /** The launch pad's chunk, kept loaded during the climb. */
    private boolean holdingLaunch;
    private int launchCX, launchCZ;
    private int dropTicks;
    /** Ticks left until a laser's hit tears it apart; 0 if not hit. */
    private int laserHit;
    /** The defence around the target is loaded (Defence, from launch); after a restart taken again when it falls. */
    private boolean defenceLoaded;
    private boolean exploded;
    private long lastStatus = -100L;

    public EntityMissile(World world) {
        super(world);
    }

    public EntityMissile(World world, double x, double y, double z, int tier) {
        super(world, x, y, z, IRocketType.EnumRocketType.DEFAULT);
        this.tier = tier;
    }

    @Override
    public void func_70088_a() {
        super.func_70088_a();
        field_70180_af.func_187214_a(WARHEAD, "");
    }

    void setWarhead(String id) {
        warhead = id == null ? "" : id;
        field_70180_af.func_187227_b(WARHEAD, warhead);
    }

    /** The warhead as the client sees it. */
    public String shownWarhead() {
        return field_70170_p.field_72995_K ? field_70180_af.func_187225_a(WARHEAD) : warhead;
    }

    // ------------------------------------------------------------------------------------------- on the pad

    /** Right-click: the missile's state in chat, at most every two seconds (filling it with a canister clicks it a lot). */
    @Override
    public boolean func_184230_a(EntityPlayer player, EnumHand hand) {
        if (!field_70170_p.field_72995_K && field_70170_p.func_82737_E() - lastStatus >= 40L) {
            lastStatus = field_70170_p.func_82737_E();
            player.func_145747_a(status());
        }
        return true;
    }

    private TextComponentTranslation status() {
        Object target = hasTarget ? new TextComponentTranslation("p2rcompat.missile.target", targetX, targetZ,
                new TextComponentTranslation(Missiles.bodyKey(targetDim)))
                : new TextComponentTranslation("p2rcompat.missile.no_target");
        return new TextComponentTranslation("p2rcompat.missile.status", tier, Missiles.warheadName(warhead),
                fuelTank.getFluidAmount() * 100 / Math.max(1, fuelTank.getCapacity()), target);
    }

    /** Fuel for the flight: the climb and the way, times the warhead's weight (Rules); NUKE! takes nearly a full tank. */
    public int fuelNeeded() {
        int tank = fuelTank.getCapacity();
        int need = (int) Math.ceil((climbFuel() + travelFuel()) * Rules.fuelWeight(warhead));
        if (Warheads.nuclear(warhead)) need = Math.max(need, tank * 9 / 10);
        return Math.min(tank, need);
    }

    /** What the engine burns on the way up. */
    private int climbFuel() {
        return fuelTank.getCapacity() / 5;
    }

    /** On this body one unit per 20 blocks, to another body half a tank; nothing without a target. */
    private int travelFuel() {
        if (!hasTarget) return 0;
        if (targetDim != field_70170_p.field_73011_w.getDimension()) return fuelTank.getCapacity() / 2;
        double dx = targetX - field_70165_t, dz = targetZ - field_70161_v;
        return (int) (Math.sqrt(dx * dx + dz * dz) / 20.0);
    }

    /** Control has checked everything: the rest of the fuel is burnt now (the climb burns its own), and off it goes. */
    void launch() {
        launchCX = (int) Math.floor(field_70165_t) >> 4;
        launchCZ = (int) Math.floor(field_70161_v) >> 4;
        holdingLaunch = true;
        MissileChunks.hold(field_70170_p, launchCX, launchCZ, threatKey);
        int rest = fuelNeeded() - climbFuel();
        if (rest > 0) fuelTank.drain(rest, true);
        setLaunchPhase(EntitySpaceshipBase.EnumLaunchPhase.IGNITED);
    }

    /** The cargo rocket takes its launch pad along; a missile leaves it for the next one. */
    @Override
    public void onLaunch() {
        Missiles.keepPad = true;
        try {
            super.onLaunch();
        } finally {
            Missiles.keepPad = false;
        }
    }

    private void releaseLaunch() {
        if (!holdingLaunch) return;
        holdingLaunch = false;
        MissileChunks.release(field_70170_p, launchCX, launchCZ, threatKey);
    }

    // ------------------------------------------------------------------------------------------- flight

    /** Space reached: on to the target, in this world or another. */
    @Override
    public void onReachAtmosphere() {
        if (field_70170_p.field_72995_K) {
            super.onReachAtmosphere();
            return;
        }
        releaseLaunch();
        if (!hasTarget) {
            lost();
            return;
        }
        WorldProvider provider = WorldUtil.getProviderForDimensionServer(targetDim);
        if (provider == null || !(provider.field_76579_a instanceof WorldServer)) {
            System.out.println("[2P2Rcompat] Ракету втрачено: світ цілі " + targetDim + " недоступний");
            lost();
            return;
        }
        WorldServer target = (WorldServer) provider.field_76579_a;
        MissileChunks.hold(target, targetX >> 4, targetZ >> 4, threatKey);
        double y = target.func_175645_m(new BlockPos(targetX, 0, targetZ)).func_177956_o() + DROP_HEIGHT;
        func_70107_b(targetX + 0.5, y, targetZ + 0.5);
        if (targetDim == field_70170_p.field_73011_w.getDimension()) {
            beginDrop();
            return;
        }
        Entity moved = WorldUtil.transferEntityToDimension(this, targetDim, target, false, null);
        if (moved instanceof EntityMissile) {
            moved.func_70107_b(targetX + 0.5, y, targetZ + 0.5);
            ((EntityMissile) moved).beginDrop();
        } else {
            System.out.println("[2P2Rcompat] Ракета не змогла перейти у світ цілі " + targetDim);
            if (moved != null) moved.func_70106_y();
            MissileChunks.release(target, targetX >> 4, targetZ >> 4, threatKey);
            lost();
        }
    }

    /** Gone without going off: nobody is in danger any more, and the chunks loaded for it are let go. */
    private void lost() {
        func_70106_y();
        Threats.remove(field_70170_p.func_73046_m(), threatKey);
        Defence.release(threatKey);
    }

    /** The copy in the target world: the cargo rocket would steer to a pad here, a missile falls. */
    @Override
    public void onWorldTransferred(World world) {
        beginDrop();
    }

    private void beginDrop() {
        setLaunchPhase(EntitySpaceshipBase.EnumLaunchPhase.LANDING);
        targetVec = null;
        dropTicks = 0;
        field_70125_A = 0.0F;
    }

    boolean dropping() {
        return launchPhase == EntitySpaceshipBase.EnumLaunchPhase.LANDING.ordinal();
    }

    /** Falling on its target and not yet hit: what laser turrets shoot at. */
    boolean falling() {
        return dropping() && !gone() && laserHit == 0;
    }

    boolean gone() {
        return exploded || field_70128_L;
    }

    @Override
    public void func_70071_h_() {
        if (dropping()) {
            // no pad to steer to: straight down, faster and faster
            targetVec = null;
            field_70125_A = 0.0F;
            field_70181_x = -Math.min(5.0, 2.0 + dropTicks * 0.1);
        }
        super.func_70071_h_();
        if (field_70170_p.field_72995_K || !dropping() || field_70128_L) return;
        dropTicks++;
        if (!defenceLoaded) {
            defenceLoaded = true;
            Defence.hold(field_70170_p, threatKey, targetX, targetZ);
        }
        boolean landed = field_70122_E || field_70124_G;
        if (laserHit > 0) {
            // hit by a laser: it bursts a moment later, or on landing, and never goes off
            if (--laserHit == 0 || landed) intercepted();
        } else if (landed || dropTicks > 600) {
            detonate();
        }
    }

    /** Any crash on the way: the warhead goes off where the missile is. */
    @Override
    public void failRocket() {
        if (!field_70170_p.field_72995_K) detonate();
    }

    // ------------------------------------------------------------------------------------------- the end

    /** A laser turret has hit it (Turrets.shot). */
    void hitByLaser() {
        if (!gone() && laserHit == 0) laserHit = LASER_TICKS;
    }

    /** Ends the flight once: the missile, its chunks and its threat go. False if it had already ended. */
    private boolean end() {
        if (gone()) return false;
        exploded = true;
        releaseLaunch();
        stopRocketSound();
        func_70106_y();
        MissileChunks.release(field_70170_p, (int) Math.floor(field_70165_t) >> 4, (int) Math.floor(field_70161_v) >> 4,
                threatKey);
        Threats.remove(field_70170_p.func_73046_m(), threatKey);
        Defence.release(threatKey);
        return true;
    }

    /** Brought down by a laser: it bursts in the air, Minecraft style, breaking nothing; the warhead is lost. */
    private void intercepted() {
        double x = field_70165_t, y = field_70163_u, z = field_70161_v;
        if (!end()) return;
        if (field_70170_p instanceof WorldServer) {
            WorldServer ws = (WorldServer) field_70170_p;
            ws.func_180505_a(EnumParticleTypes.EXPLOSION_HUGE, true, x, y + 1.0, z, 2, 1.5, 1.5, 1.5, 0.0);
            ws.func_180505_a(EnumParticleTypes.FLAME, true, x, y + 1.0, z, 40, 2.0, 2.0, 2.0, 0.05);
            ws.func_180505_a(EnumParticleTypes.SMOKE_LARGE, true, x, y + 1.0, z, 40, 2.5, 2.5, 2.5, 0.03);
        }
        SoundEvent boom = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode"));
        if (boom != null) field_70170_p.func_184148_a(null, x, y + 1.0, z, boom, SoundCategory.BLOCKS, 10.0F, 0.8F);
        Missiles.announce(field_70170_p, "p2rcompat.missile.announce.intercepted", launcherName,
                Missiles.area(x), Missiles.area(z), Missiles.body(field_70170_p));
        System.out.println("[2P2Rcompat] Ракету (" + warhead + ") гравця " + launcherName + " перехоплено в "
                + field_70170_p.field_73011_w.getDimension() + ": " + (int) x + " " + (int) y + " " + (int) z);
    }

    /** The warhead goes off as its TNT would (without one, a crashing rocket's small blast); NUKE! leaves radiation. */
    private void detonate() {
        double x = field_70165_t, y = field_70163_u, z = field_70161_v;
        if (!end()) return;
        float strength = Warheads.strength(warhead);
        field_70170_p.func_72885_a(this, x, y, z, strength > 0 ? strength : 5.0F, false, true);
        if (Warheads.nuclear(warhead)) {
            RadiationZones.add(field_70170_p, x, y, z, Math.max(24.0F, 2.0F * p2rcompat.blast.BlastPlanner.lastRadius));
        }
        if (!launcherName.isEmpty()) {
            Missiles.announce(field_70170_p, "p2rcompat.missile.announce.hit", launcherName, Missiles.warheadName(warhead),
                    Missiles.area(x), Missiles.area(z), Missiles.body(field_70170_p));
        }
        System.out.println("[2P2Rcompat] Ракета (" + warhead + ") вибухнула в " + field_70170_p.field_73011_w.getDimension()
                + ": " + (int) x + " " + (int) y + " " + (int) z);
    }

    // ------------------------------------------------------------------------------------------- items and saving

    private ItemStack asItem(String head) {
        return creative ? MissileItem.creative(head) : MissileItem.create(tier, head);
    }

    @Override
    public ItemStack getPickedResult(RayTraceResult target) {
        return asItem(shownWarhead());
    }

    @Override
    public List<ItemStack> getItemsDropped(List<ItemStack> list) {
        ItemStack rocket = asItem(warhead);
        rocket.func_77978_p().func_74768_a("RocketFuel", fuelTank.getFluidAmount());
        list.add(rocket);
        return list;
    }

    @Override
    public void func_70014_b(NBTTagCompound nbt) {
        super.func_70014_b(nbt);
        nbt.func_74768_a("P2RTier", tier);
        nbt.func_74778_a("P2RWarhead", warhead);
        nbt.func_74757_a("P2RHasTarget", hasTarget);
        nbt.func_74768_a("P2RDim", targetDim);
        nbt.func_74768_a("P2RX", targetX);
        nbt.func_74768_a("P2RZ", targetZ);
        nbt.func_74768_a("P2RDrop", dropTicks);
        nbt.func_74778_a("P2RLauncher", launcherName);
        nbt.func_74778_a("P2RLauncherId", launcherId);
        nbt.func_74778_a("P2RThreat", threatKey);
        nbt.func_74757_a("P2RCreative", creative);
        nbt.func_74757_a("P2RHoldLaunch", holdingLaunch);
        nbt.func_74768_a("P2RLaunchCX", launchCX);
        nbt.func_74768_a("P2RLaunchCZ", launchCZ);
    }

    @Override
    public void func_70037_a(NBTTagCompound nbt) {
        super.func_70037_a(nbt);
        tier = Math.max(1, nbt.func_74762_e("P2RTier"));
        setWarhead(nbt.func_74779_i("P2RWarhead"));
        hasTarget = nbt.func_74767_n("P2RHasTarget");
        targetDim = nbt.func_74762_e("P2RDim");
        targetX = nbt.func_74762_e("P2RX");
        targetZ = nbt.func_74762_e("P2RZ");
        dropTicks = nbt.func_74762_e("P2RDrop");
        launcherName = nbt.func_74779_i("P2RLauncher");
        launcherId = nbt.func_74779_i("P2RLauncherId");
        threatKey = nbt.func_74779_i("P2RThreat");
        creative = nbt.func_74767_n("P2RCreative");
        holdingLaunch = nbt.func_74767_n("P2RHoldLaunch");
        launchCX = nbt.func_74762_e("P2RLaunchCX");
        launchCZ = nbt.func_74762_e("P2RLaunchCZ");
        // back after a restart, or the copy made in the target's world: still in the air
        if (!threatKey.isEmpty() && field_70170_p != null && !field_70170_p.field_72995_K && hasTarget
                && launchPhase != EntitySpaceshipBase.EnumLaunchPhase.UNIGNITED.ordinal()) {
            Threats.add(field_70170_p.func_73046_m(), threatKey, targetDim, targetX, targetZ);
        }
    }
}
