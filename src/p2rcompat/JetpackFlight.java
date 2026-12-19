package p2rcompat;

import galaxyspace.api.item.IJetpackArmor;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import p2rcompat.mixin.early.PlayerAirSpeedAccessor;

/**
 * Flies the player's own jetpack, in place of GalaxySpace's "lift straight up while jump is held": switches the drive on
 * and off, gives JetpackPhysics the keys and the world, and moves the player by its answer. The forces are there.
 *
 * <p>Controls: jump and keep holding jump: near the top of the jump the drive starts and holds you there; holding jump
 * then climbs, gently at first; sneak sinks, neither holds the height. That is all a bare jetpack's drive does: its
 * field only pulls along the line of gravity. Sideways it holds the body as water does (it is anchored on the ground
 * below, so moving across it is like moving through something thick): speed along the ground dies away within half a
 * second, and W/A/S/D swim through it with the wearer's own effort at 2.5 m/s, as in vanilla water; no battery. With the
 * orientation module (OrientationModule) W/A/S/D push along the ground, and past 6 m/s it becomes flight: the controller
 * turns the jetpack, not the view, toward where you look, wings first and the field for the rest; W or jump speeds up to
 * 40 m/s, S or sneak brakes, neither keeps the speed. Holding the look-around key (left Alt) keeps the last heading so
 * you can look around freely. With the battery empty in the air the wings glide on. Everything stops on landing or in
 * water.
 *
 * <p>Crashes: a hard knock against a block (the speed lost in the collision) can break the drive's field open, and the
 * battery then lets go at once (JetpackNet: the chance and the blast grow with the speed and the charge).
 *
 * <p>Minecraft keeps adding its own gravity and air friction after this runs; they are undone at the start of the next
 * tick, so the velocity here is the model's own.
 */
public final class JetpackFlight {

    /** States the server is told (JetpackNet). */
    static final int OFF = 0;
    static final int ENGINE = 1;
    static final int GLIDE = 2;

    private static final double TICKS_PER_SECOND = 20.0;
    /** Vanilla air friction each tick, on horizontal and on vertical motion. */
    private static final double FRICTION = 0.91;
    private static final double FRICTION_UP = 0.98;
    /** The drive starts once the jump rises slower than this (m/s): near its top, or while falling. */
    private static final double START_SPEED = 1.0;
    /** Speed lost in a collision (m/s) worth telling the server about (it decides the damage and the drive's fate). */
    private static final double CRASH_REPORT = 5.0;
    /** Ticks of battery drain gathered into one packet to the server (a change of state goes at once). */
    private static final int REPORT_TICKS = 10;

    /** Held: the jetpack keeps its heading while the view looks around. */
    static KeyBinding lookAround;
    /** Flight mode (true) or hover. The jetpack's own controller keeps the body level, so the camera never rolls. */
    static boolean cruise;

    private final JetpackPhysics physics = new JetpackPhysics();
    private final JetpackPhysics.Input input = new JetpackPhysics.Input();

    private boolean engine;
    /** Battery ran out in the air: no thrust, the wings still fly. */
    private boolean glide;
    private float savedAirSpeed;
    /** The player the drive was started for: the game makes a new one for every world and after death. */
    private WeakReference<EntityPlayer> pilot = new WeakReference<>(null);
    /** Velocity the model set last tick (m/s): what a block took away shows against it. */
    private double lastVx, lastVy, lastVz;
    /** Power drawn since the last report: sum of kW over the ticks, and the ticks. */
    private double kwSum;
    private int kwTicks;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayer player = event.player;
        if (player == null || player != mc.field_71439_g) {
            return;
        }
        if ((engine || glide) && player != pilot.get()) {
            leaveWorld();
        }
        GameSettings keys = mc.field_71474_y;
        boolean flying = engine || glide;
        // cheapest checks first: most ticks the engine is off and jump is not held mid-air
        if (!flying && (player.field_70122_E || !keys.field_74314_A.func_151470_d())) {
            return;
        }
        ItemStack chest = player.func_184582_a(EntityEquipmentSlot.CHEST);
        boolean worn = chest != null && !chest.func_190926_b() && chest.func_77973_b() instanceof IJetpackArmor;
        boolean charged = worn && ((IJetpackArmor) chest.func_77973_b()).canFly(chest, player);
        if (!flying && !charged) {
            return;
        }
        double gravity = JetpackWorld.gravity(player);
        readVelocity(player, gravity);
        boolean free = freeInAir(player);

        if (!flying) {
            if (!free || physics.vy > START_SPEED) {
                return;
            }
            start(player);
        } else {
            double crash = crashSpeed(player);
            if (player.field_70122_E || !free || !worn) {
                stop(player, player.field_70122_E ? -lastVy : 0.0, crash);
                return;
            }
            if (crash > 0.0) {
                report(engine ? ENGINE : GLIDE, 0.0, crash);
            }
            if (engine && !charged) {
                runOut();
            }
        }
        readInput(player, keys, chest, gravity);
        double watts = physics.tick(input);
        cruise = physics.cruise;
        writeVelocity(player);
        if (engine) {
            countPower(watts);
        }
    }

    /** Whether the jetpack may move the player: not in water or lava, riding, flying otherwise or weightless. */
    private static boolean freeInAir(EntityPlayer player) {
        return !player.func_70090_H() && !player.func_180799_ab() && !player.func_184218_aH()
                && !player.field_71075_bZ.field_75100_b && !player.func_184613_cA() && !JetpackWorld.zeroG(player);
    }

    /** The velocity the model left, before Minecraft's own friction and gravity of the last tick. */
    private void readVelocity(EntityPlayer player, double gravity) {
        physics.vx = player.field_70159_w / FRICTION * TICKS_PER_SECOND;
        physics.vz = player.field_70179_y / FRICTION * TICKS_PER_SECOND;
        physics.vy = (player.field_70181_x / FRICTION_UP + gravity) * TICKS_PER_SECOND;
    }

    private void writeVelocity(EntityPlayer player) {
        player.field_70159_w = physics.vx / TICKS_PER_SECOND;
        player.field_70179_y = physics.vz / TICKS_PER_SECOND;
        player.field_70181_x = physics.vy / TICKS_PER_SECOND;
        player.field_70143_R = 0.0F;
        lastVx = physics.vx;
        lastVy = physics.vy;
        lastVz = physics.vz;
    }

    /**
     * A crash: the speed the blocks took away since last tick, or 0 if too little to matter. The model's velocity is
     * restored each tick, so a block on an axis shows as that axis' velocity gone.
     */
    private double crashSpeed(EntityPlayer player) {
        double dx = player.field_70123_F ? lastVx - physics.vx : 0.0;
        double dz = player.field_70123_F ? lastVz - physics.vz : 0.0;
        double dy = (player.field_70124_G || player.field_70122_E) ? lastVy - physics.vy : 0.0;
        double crash = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return crash < CRASH_REPORT ? 0.0 : crash;
    }

    private void start(EntityPlayer player) {
        engine = true;
        pilot = new WeakReference<>(player);
        kwSum = 0.0;
        kwTicks = 0;
        JetpackNet.send(ENGINE, 0.0F, 0, 0.0F, 0.0F);
        // the movement keys go through the field now, not through Minecraft's air control
        savedAirSpeed = ((PlayerAirSpeedAccessor) player).p2rcompat$getAirSpeed();
        ((PlayerAirSpeedAccessor) player).p2rcompat$setAirSpeed(0.0F);
        physics.reset();
        aim(player);
    }

    /** Battery empty in the air: the drive stops, the wings carry on. */
    private void runOut() {
        engine = false;
        glide = true;
        physics.cutForce();
        report(GLIDE, 0.0, 0.0);
    }

    private void stop(EntityPlayer player, double impact, double crash) {
        ((PlayerAirSpeedAccessor) player).p2rcompat$setAirSpeed(savedAirSpeed);
        switchOff();
        report(OFF, impact, crash);
    }

    /**
     * The player is in another world: the flight ends with the old one. Were the drive to go on holding the height,
     * Galacticraft's travelling screen would never close, as it waits for the player to start falling (TravelScreen).
     */
    private void leaveWorld() {
        switchOff();
        kwSum = 0.0;
        kwTicks = 0;
        report(OFF, 0.0, 0.0);
    }

    private void switchOff() {
        engine = false;
        glide = false;
        cruise = false;
        physics.reset();
    }

    private void readInput(EntityPlayer player, GameSettings keys, ItemStack chest, double gravity) {
        if (lookAround == null || !lookAround.func_151470_d()) {
            aim(player);
        }
        input.engine = engine;
        input.oriented = OrientationModule.installed(chest);
        input.jump = keys.field_74314_A.func_151470_d();
        input.sneak = keys.field_74311_E.func_151470_d();
        input.forward = keys.field_74351_w.func_151470_d();
        input.back = keys.field_74368_y.func_151470_d();
        input.left = keys.field_74370_x.func_151470_d();
        input.right = keys.field_74366_z.func_151470_d();
        input.height = player.field_70163_u;
        input.gravity = JetpackPhysics.G_EARTH * gravity / JetpackWorld.VANILLA_G;
        input.airDensity = JetpackPhysics.RHO * JetpackWorld.airDensity(player);
    }

    /** The jetpack flies where the player looks. */
    private void aim(EntityPlayer player) {
        input.yaw = player.field_70177_z;
        input.pitch = player.field_70125_A;
    }

    private void countPower(double watts) {
        kwSum += watts / 1000.0;
        if (++kwTicks >= REPORT_TICKS) {
            report(ENGINE, 0.0, 0.0);
        }
    }

    /** Sends the state with the average power of the ticks since the last report. */
    private void report(int state, double impact, double crash) {
        JetpackNet.send(state, kwTicks > 0 ? (float) (kwSum / kwTicks) : 0.0F, kwTicks, (float) Math.max(0.0, impact),
                (float) crash);
        kwSum = 0.0;
        kwTicks = 0;
    }
}
