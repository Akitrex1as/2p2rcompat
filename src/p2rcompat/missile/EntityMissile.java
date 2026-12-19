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
            EntityDataManager.createKey(EntityMissile.class, DataSerializers.STRING);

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
    public void entityInit() {
        super.entityInit();
        dataManager.register(WARHEAD, "");
    }

    void setWarhead(String id) {
        warhead = id == null ? "" : id;
        dataManager.set(WARHEAD, warhead);
    }

    /** The warhead as the client sees it. */
    public String shownWarhead() {
        return world.isRemote ? dataManager.get(WARHEAD) : warhead;
    }

    // ------------------------------------------------------------------------------------------- on the pad

    /** Right-click: the missile's state in chat, at most every two seconds (filling it with a canister clicks it a lot). */
    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!world.isRemote && world.getTotalWorldTime() - lastStatus >= 40L) {
            lastStatus = world.getTotalWorldTime();
            player.sendMessage(status());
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
        if (targetDim != world.provider.getDimension()) return fuelTank.getCapacity() / 2;
        double dx = targetX - posX, dz = targetZ - posZ;
        return (int) (Math.sqrt(dx * dx + dz * dz) / 20.0);
    }

    /** Control has checked everything: the rest of the fuel is burnt now (the climb burns its own), and off it goes. */
    void launch() {
        launchCX = (int) Math.floor(posX) >> 4;
        launchCZ = (int) Math.floor(posZ) >> 4;
        holdingLaunch = true;
        MissileChunks.hold(world, launchCX, launchCZ, threatKey);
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
        MissileChunks.release(world, launchCX, launchCZ, threatKey);
    }

    // ------------------------------------------------------------------------------------------- flight

    /** Space reached: on to the target, in this world or another. */
    @Override
    public void onReachAtmosphere() {
        if (world.isRemote) {
            super.onReachAtmosphere();
            return;
        }
        releaseLaunch();
        if (!hasTarget) {
            lost();
            return;
        }
        WorldProvider provider = WorldUtil.getProviderForDimensionServer(targetDim);
        if (provider == null || !(provider.world instanceof WorldServer)) {
            System.out.println("[2P2Rcompat] Ракету втрачено: світ цілі " + targetDim + " недоступний");
            lost();
            return;
        }
        WorldServer target = (WorldServer) provider.world;
        MissileChunks.hold(target, targetX >> 4, targetZ >> 4, threatKey);
        double y = target.getHeight(new BlockPos(targetX, 0, targetZ)).getY() + DROP_HEIGHT;
        setPosition(targetX + 0.5, y, targetZ + 0.5);
        if (targetDim == world.provider.getDimension()) {
            beginDrop();
            return;
        }
        Entity moved = WorldUtil.transferEntityToDimension(this, targetDim, target, false, null);
        if (moved instanceof EntityMissile) {
            moved.setPosition(targetX + 0.5, y, targetZ + 0.5);
            ((EntityMissile) moved).beginDrop();
        } else {
            System.out.println("[2P2Rcompat] Ракета не змогла перейти у світ цілі " + targetDim);
            if (moved != null) moved.setDead();
            MissileChunks.release(target, targetX >> 4, targetZ >> 4, threatKey);
            lost();
        }
    }

    /** Gone without going off: nobody is in danger any more, and the chunks loaded for it are let go. */
    private void lost() {
        setDead();
        Threats.remove(world.getMinecraftServer(), threatKey);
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
        rotationPitch = 0.0F;
    }

    boolean dropping() {
        return launchPhase == EntitySpaceshipBase.EnumLaunchPhase.LANDING.ordinal();
    }

    /** Falling on its target and not yet hit: what laser turrets shoot at. */
    boolean falling() {
        return dropping() && !gone() && laserHit == 0;
    }

    boolean gone() {
        return exploded || isDead;
    }

    @Override
    public void onUpdate() {
        if (dropping()) {
            // no pad to steer to: straight down, faster and faster
            targetVec = null;
            rotationPitch = 0.0F;
            motionY = -Math.min(5.0, 2.0 + dropTicks * 0.1);
        }
        super.onUpdate();
        if (world.isRemote || !dropping() || isDead) return;
        dropTicks++;
        if (!defenceLoaded) {
            defenceLoaded = true;
            Defence.hold(world, threatKey, targetX, targetZ);
        }
        boolean landed = onGround || collidedVertically;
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
        if (!world.isRemote) detonate();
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
        setDead();
        MissileChunks.release(world, (int) Math.floor(posX) >> 4, (int) Math.floor(posZ) >> 4,
                threatKey);
        Threats.remove(world.getMinecraftServer(), threatKey);
        Defence.release(threatKey);
        return true;
    }

    /** Brought down by a laser: it bursts in the air, Minecraft style, breaking nothing; the warhead is lost. */
    private void intercepted() {
        double x = posX, y = posY, z = posZ;
        if (!end()) return;
        if (world instanceof WorldServer) {
            WorldServer ws = (WorldServer) world;
            ws.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, true, x, y + 1.0, z, 2, 1.5, 1.5, 1.5, 0.0);
            ws.spawnParticle(EnumParticleTypes.FLAME, true, x, y + 1.0, z, 40, 2.0, 2.0, 2.0, 0.05);
            ws.spawnParticle(EnumParticleTypes.SMOKE_LARGE, true, x, y + 1.0, z, 40, 2.5, 2.5, 2.5, 0.03);
        }
        SoundEvent boom = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode"));
        if (boom != null) world.playSound(null, x, y + 1.0, z, boom, SoundCategory.BLOCKS, 10.0F, 0.8F);
        Missiles.announce(world, "p2rcompat.missile.announce.intercepted", launcherName,
                Missiles.area(x), Missiles.area(z), Missiles.body(world));
        System.out.println("[2P2Rcompat] Ракету (" + warhead + ") гравця " + launcherName + " перехоплено в "
                + world.provider.getDimension() + ": " + (int) x + " " + (int) y + " " + (int) z);
    }

    /** The warhead goes off as its TNT would (without one, a crashing rocket's small blast); NUKE! leaves radiation. */
    private void detonate() {
        double x = posX, y = posY, z = posZ;
        if (!end()) return;
        float strength = Warheads.strength(warhead);
        world.newExplosion(this, x, y, z, strength > 0 ? strength : 5.0F, false, true);
        if (Warheads.nuclear(warhead)) {
            RadiationZones.add(world, x, y, z, Math.max(24.0F, 2.0F * p2rcompat.blast.BlastPlanner.lastRadius));
        }
        if (!launcherName.isEmpty()) {
            Missiles.announce(world, "p2rcompat.missile.announce.hit", launcherName, Missiles.warheadName(warhead),
                    Missiles.area(x), Missiles.area(z), Missiles.body(world));
        }
        System.out.println("[2P2Rcompat] Ракета (" + warhead + ") вибухнула в " + world.provider.getDimension()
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
        rocket.getTagCompound().setInteger("RocketFuel", fuelTank.getFluidAmount());
        list.add(rocket);
        return list;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("P2RTier", tier);
        nbt.setString("P2RWarhead", warhead);
        nbt.setBoolean("P2RHasTarget", hasTarget);
        nbt.setInteger("P2RDim", targetDim);
        nbt.setInteger("P2RX", targetX);
        nbt.setInteger("P2RZ", targetZ);
        nbt.setInteger("P2RDrop", dropTicks);
        nbt.setString("P2RLauncher", launcherName);
        nbt.setString("P2RLauncherId", launcherId);
        nbt.setString("P2RThreat", threatKey);
        nbt.setBoolean("P2RCreative", creative);
        nbt.setBoolean("P2RHoldLaunch", holdingLaunch);
        nbt.setInteger("P2RLaunchCX", launchCX);
        nbt.setInteger("P2RLaunchCZ", launchCZ);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        tier = Math.max(1, nbt.getInteger("P2RTier"));
        setWarhead(nbt.getString("P2RWarhead"));
        hasTarget = nbt.getBoolean("P2RHasTarget");
        targetDim = nbt.getInteger("P2RDim");
        targetX = nbt.getInteger("P2RX");
        targetZ = nbt.getInteger("P2RZ");
        dropTicks = nbt.getInteger("P2RDrop");
        launcherName = nbt.getString("P2RLauncher");
        launcherId = nbt.getString("P2RLauncherId");
        threatKey = nbt.getString("P2RThreat");
        creative = nbt.getBoolean("P2RCreative");
        holdingLaunch = nbt.getBoolean("P2RHoldLaunch");
        launchCX = nbt.getInteger("P2RLaunchCX");
        launchCZ = nbt.getInteger("P2RLaunchCZ");
        // back after a restart, or the copy made in the target's world: still in the air
        if (!threatKey.isEmpty() && world != null && !world.isRemote && hasTarget
                && launchPhase != EntitySpaceshipBase.EnumLaunchPhase.UNIGNITED.ordinal()) {
            Threats.add(world.getMinecraftServer(), threatKey, targetDim, targetX, targetZ);
        }
    }
}
