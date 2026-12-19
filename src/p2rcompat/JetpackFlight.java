package p2rcompat;

import galaxyspace.api.item.IJetpackArmor;
import java.lang.reflect.Method;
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
 * Jetpack flight as a small physics model, in place of GalaxySpace's "lift straight up while jump is held".
 *
 * <p>What drives it: a gravity drive, a small cousin of GalaxySpace's Gravity Module (a block that makes Earth gravity
 * out of electricity). It throws out no air and no mass: it bends the field around the wearer, who then falls the way
 * the field points. The field holds on to the mass of the world below, so you push against the planet as when walking
 * (the planet takes the opposite push, too small to notice): it works on any world with gravity, air or not, and not
 * in the free fall of a space station.
 *
 * <p>Numbers (SI units, 1 block = 1 m, 1 tick = 0.05 s, 1 battery unit = 209 J, so the 100000 units are 5.8 kWh):
 * <ul>
 * <li>Mass 110 kg: Steve 80 kg (Minecraft gives his height, 1.875 m, but no weight; 80 kg is an average man of that
 * height) and the jetpack 30 kg.</li>
 * <li>Field force up to 1470 N (1.36 times the weight on Earth) for as long as the battery lasts, any way it is
 * pointed, down included. For a hard manoeuvre (stopping a fall, pulling out of a dive, braking, a sharp turn) up to
 * 2205 N and 60 kW for 3 s at most, then twice as long to cool.</li>
 * <li>Power, as in a first generation electric car: holding the field costs 19.3 W per newton held (GalaxySpace's own
 * jetpack drains 5 units a tick in flight, which here is hovering on Earth: 17 minutes on a full battery); the work
 * done on the body (force times velocity) is drawn at 85 % efficiency; work given back (sinking, braking) returns at
 * 30 %, at most 10 kW. Continuous power 40 kW: on Earth that is hovering plus a 15 m/s climb.</li>
 * <li>The field builds and fades by at most 20 % of full force a tick: a quarter second from nothing to full.</li>
 * <li>Drag 0.5 rho CdA v^2, rho 1.225 kg/m^3 times the world's atmosphere density (none on airless worlds), CdA 0.9 m^2
 * for a body moving sideways and 0.35 m^2 head or feet first.</li>
 * <li>Wings, used in flight (the body lies along the path): 2 m span, 1 m^2, aspect ratio 4, servo flaps up to
 * CL 1.3, induced drag CL^2 / (pi 0.8 AR). Lift needs air, so they do nothing on airless worlds and little in thin air.
 * At 40 m/s on Earth they carry the whole weight, so the field only pushes against the drag.</li>
 * <li>Gravity: real 9.81 m/s^2 on Earth while the drive runs; on Galacticraft worlds scaled by their gravity.</li>
 * </ul>
 *
 * <p>Controls: jump and keep holding jump: near the top of the jump the drive starts and holds you there; holding jump
 * then climbs, gently at first; sneak sinks, neither holds the height. That is all a bare jetpack's drive does: its
 * field only pulls along the line of gravity. Sideways it holds the body as water does (it is anchored on the ground
 * below, so moving across it is like moving through something thick): speed along the ground dies away within half a
 * second, and W/A/S/D swim through it with the wearer's own effort at 2.5 m/s, as in vanilla water; no battery. With the
 * orientation module (OrientationModule) W/A/S/D push along the ground, and past 6 m/s it becomes flight: the controller turns the jetpack, not the view, toward where you look, wings first and
 * the field for the rest; W or jump speeds up to 40 m/s, S or sneak brakes, neither keeps the speed. Holding the
 * look-around key (left Alt) keeps the last heading so you can look around freely. With the battery empty in the air
 * the wings glide on. Everything stops on landing or in water.
 *
 * <p>Crashes: a hard knock against a block (the speed lost in the collision) can break the drive's field open, and the
 * battery then lets go at once (JetpackNet: the chance and the blast grow with the speed and the charge).
 *
 * <p>Minecraft keeps adding its own gravity and air friction after this runs; they are undone at the start of the next
 * tick, so the velocity here is the model's own.
 */
public final class JetpackFlight {

    private static final double MASS = 110.0;
    private static final double THRUST_CONT = 1470.0;
    private static final double THRUST_PEAK = 2205.0;
    /** Holding the field (W per N): 5 battery units a tick (GalaxySpace's own flight drain) for the Earth weight. */
    private static final double UPKEEP = 5.0 * 1000.0 / JetpackNet.DRAIN_PER_KW / (110.0 * 9.81);
    /** First generation electric car: drive efficiency, share of returned work that recharges, most it recharges (W). */
    private static final double DRIVE_EFF = 0.85;
    private static final double REGEN_EFF = 0.3;
    private static final double REGEN_MAX = 10000.0;
    /**
     * The orientation module tilts the field off the line of gravity (OrientationModule); the sideways part costs
     * TILT_UPKEEP times more to hold on top of the usual upkeep, and its work is drawn at TILT_EFF. On Earth that holds
     * about 30 m/s in level flight on the continuous power, 9 minutes and 16 km on a battery (40 m/s and 23 km if it
     * were free).
     */
    private static final double TILT_UPKEEP = 2.0;
    private static final double TILT_EFF = 0.5;
    /** Power limits (W): continuous, Earth hover plus a 15 m/s climb; overload, as the force, 1.5 times. */
    private static final double POWER_CONT = 40000.0;
    private static final double POWER_PEAK = 60000.0;
    /** Overload budget: ticks at full overload, and how much of it comes back each tick without overload. */
    private static final double HEAT_MAX = 60.0;
    private static final double COOL = 0.5;
    private static final double CDA_SIDE = 0.9;
    private static final double CDA_END = 0.35;
    private static final double WING_AREA = 1.0;
    private static final double WING_CD0 = 0.02;
    private static final double CL_MAX = 1.3;
    private static final double INDUCED = 1.0 / (Math.PI * 0.8 * 4.0);
    private static final double RHO = 1.225;
    private static final double G_EARTH = 9.81;
    private static final double DT = 0.05;
    /** Field build-up rate: share of continuous force the force can change by in one tick. */
    private static final double SPOOL = 0.2;
    /** Autopilot limits: cruise speed, climb speed and sink speed (m/s); the climb speed asked for grows this fast (m/s^2). */
    private static final double CRUISE = 40.0;
    private static final double CLIMB = 15.0;
    private static final double SINK = 6.0;
    private static final double CLIMB_RAMP = 5.0;
    /** How firmly the autopilot holds a vertical speed (1/s). */
    private static final double HOLD = 3.0;
    /** Vanilla air friction on horizontal motion each tick, and its gravity (blocks/tick^2). */
    private static final double FRICTION = 0.91;
    private static final double VANILLA_G = 0.08;

    /** Speed (m/s) at which hover turns into flight that follows the view (along the ground), and back (any way). */
    private static final double CRUISE_ON = 6.0;
    private static final double CRUISE_OFF = 3.0;
    /** How firmly flight steers the velocity onto the heading (1/s); past what wings and nozzles give, it saturates. */
    private static final double STEER = 2.5;
    /**
     * The controller knows the gravity. The numbers above are for Earth; elsewhere its gains (how fast it turns,
     * climbs, holds the height) grow with the spare acceleration the field leaves over the weight, up to 3 times
     * (Earth 3.6 m/s^2, the Moon ~11). The sink speed grows with the square root, so stopping a sink takes the same
     * distance. How fast it really climbs is set by the power: on Earth 15 m/s, on lighter worlds the 15 m/s limit.
     */
    private static final double EARTH_MARGIN = THRUST_CONT / MASS - G_EARTH;
    private static final double MAX_AGILITY = 3.0;
    /**
     * Without the orientation module the field holds the body sideways as water does: speed along the ground relaxes
     * toward the swimming speed (or to rest) with this time constant (s); W/A/S/D swim at SWIM_SPEED (m/s), vanilla's
     * swimming speed, by the wearer's own effort, so it costs no battery.
     */
    private static final double SWIM_TAU = 0.35;
    private static final double SWIM_SPEED = 2.5;
    /** Speed lost in a collision (m/s) worth telling the server about (it decides the damage and the drive's fate). */
    private static final double CRASH_REPORT = 5.0;
    /** Ticks of battery drain gathered into one packet to the server (a change of state goes at once). */
    private static final int REPORT_TICKS = 10;

    static final int OFF = 0;
    static final int ENGINE = 1;
    static final int GLIDE = 2;

    /** Held: the jetpack keeps its heading while the view looks around. */
    static KeyBinding lookAround;

    /** Flight mode (true) or hover. The jetpack's own controller keeps the body level, so the camera never rolls. */
    static boolean cruise;
    /** Power drawn since the last report: sum of kW over the ticks, and the ticks. */
    private double kwSum;
    private int kwTicks;

    /** Air density of the world last asked about, kept until the player changes world. */
    private static Object densityProvider;
    private static double densityValue;

    private boolean engine;
    /** Battery ran out in the air: no thrust, the wings still fly. */
    private boolean glide;
    /** The chest piece has the orientation module: the field may push sideways and the wings fly. */
    private boolean oriented;
    private float savedAirSpeed;
    /** Thrust vector of the last tick (N): the spool limit works from it. */
    private double tx, ty, tz;
    /** Overload used up (ticks at full overload). */
    private double heat;
    /** Climb speed asked for while jump is held (m/s). */
    private double climb;
    /** The heading the jetpack flies by: the view, or the last view while the look-around key is held. */
    private float aimYaw, aimPitch;
    /** Vertical speed the model set last tick (m/s): the landing speed when the next tick finds the player on the ground. */
    private double lastVy;
    /** Horizontal velocity the model set last tick (m/s): what a wall took away shows against it. */
    private double lastVx, lastVz;

    private static Method gcGravity;
    private static boolean gcGravityLooked;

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
        oriented = OrientationModule.installed(chest);
        boolean air = !player.func_70090_H() && !player.func_180799_ab() && !player.func_184218_aH()
                && !player.field_71075_bZ.field_75100_b && !player.func_184613_cA() && !zeroG(player);

        double g = gravity(player);
        // the velocity the model left, before Minecraft's own friction and gravity of the last tick
        double vx = player.field_70159_w / FRICTION * 20.0;
        double vz = player.field_70179_y / FRICTION * 20.0;
        double vy = (player.field_70181_x / 0.98 + g) * 20.0;

        // a crash: the speed the blocks took away since last tick (the model's velocity is restored each tick, so
        // a block on an axis shows as that axis' velocity gone)
        double crash = 0.0;
        if (flying) {
            double dx = player.field_70123_F ? lastVx - vx : 0.0;
            double dz = player.field_70123_F ? lastVz - vz : 0.0;
            double dy = (player.field_70124_G || player.field_70122_E) ? lastVy - vy : 0.0;
            crash = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (crash < CRASH_REPORT) {
                crash = 0.0;
            }
        }
        if (flying && (player.field_70122_E || !air || !worn)) {
            stop(player, player.field_70122_E ? -lastVy : 0.0, crash);
            return;
        }
        if (crash > 0.0) {
            report(engine ? ENGINE : GLIDE, 0.0, crash);
        }
        if (!flying) {
            // starts near the top of a jump (or while falling) with jump held
            if (!air || vy > 1.0) {
                return;
            }
            engine = true;
            kwSum = 0.0;
            kwTicks = 0;
            JetpackNet.send(ENGINE, 0.0F, 0, 0.0F, 0.0F);
            savedAirSpeed = ((PlayerAirSpeedAccessor) player).p2rcompat$getAirSpeed();
            // the movement keys go through the nozzles now, not through Minecraft's air control
            ((PlayerAirSpeedAccessor) player).p2rcompat$setAirSpeed(0.0F);
            tx = ty = tz = 0.0;
            heat = 0.0;
            climb = 0.0;
            aimYaw = player.field_70177_z;
            aimPitch = player.field_70125_A;
        } else if (engine && !charged) {
            // battery empty in the air: the fans stop, the wings carry on
            engine = false;
            glide = true;
            tx = ty = tz = 0.0;
            report(GLIDE, 0.0, 0.0);
        }
        if (lookAround == null || !lookAround.func_151470_d()) {
            aimYaw = player.field_70177_z;
            aimPitch = player.field_70125_A;
        }

        double gReal = G_EARTH * g / VANILLA_G;
        double rho = RHO * airDensity(player);
        double agility = Math.max(0.5, Math.min(MAX_AGILITY, (THRUST_CONT / MASS - gReal) / EARTH_MARGIN));
        double steer = STEER * agility;
        double hold = HOLD * agility;
        double climbMax = CLIMB;
        double sink = SINK * Math.sqrt(agility);
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        // flight starts from moving along the ground (a straight climb or an engine start while falling stays in hover,
        // which holds the height); a glide starts from any speed, so a fall turns into one
        double entry = glide ? speed : Math.sqrt(vx * vx + vz * vz);
        if (!oriented) {
            // without the module the field only pulls along the line of gravity: no flight, no sideways push
            cruise = false;
        } else if (!cruise && entry >= CRUISE_ON) {
            cruise = true;
        } else if (cruise && speed < CRUISE_OFF) {
            cruise = false;
        }

        boolean up = keys.field_74314_A.func_151470_d();
        boolean down = keys.field_74311_E.func_151470_d();
        boolean ahead = keys.field_74351_w.func_151470_d();
        boolean back = keys.field_74368_y.func_151470_d();
        double fx, fy, fz;   // air forces on the body and wings (N)
        double wx, wy, wz;   // thrust wanted (N)
        boolean share;
        // a hard manoeuvre may overload the motors: stopping a fall, pulling out of a dive, braking, turning hard
        boolean hard;
        if (cruise) {
            // flight: the body lies along the path; the controller steers the velocity onto the heading, the wings
            // giving what they can across the path and the nozzles the rest. Forward or jump speeds up to cruise,
            // back or sneak brakes, neither keeps the speed; gliding only turns.
            double k = -drag(0.5 * rho * (CDA_END + WING_AREA * WING_CD0) * speed);
            fx = k * vx;
            fy = k * vy;
            fz = k * vz;
            double target = glide ? speed : (ahead || up) ? CRUISE : (back || down) ? 0.0 : Math.max(speed, CRUISE_ON);
            // the path turns toward the heading as a pilot turns: the course (left/right) and the climb angle apart,
            // each faster the further off it is, so turning back is a flat turn; the speed is held apart, so a turn
            // does not bleed speed
            double ux = vx / speed, uy = vy / speed, uz = vz / speed;
            double gamma = Math.asin(Math.max(-1.0, Math.min(1.0, uy)));
            double cosG = Math.cos(gamma);
            double aimYawR = Math.toRadians(aimYaw);
            double course = Math.sqrt(ux * ux + uz * uz) > 1.0E-3 ? Math.atan2(-ux, uz) : aimYawR;
            double dCourse = Math.IEEEremainder(aimYawR - course, 2.0 * Math.PI);
            double dGamma = -Math.toRadians(aimPitch) - gamma;
            double rCourse = steer * speed * dCourse * cosG;
            double rGamma = steer * speed * dGamma;
            double sinG = Math.sin(gamma), sinC = Math.sin(course), cosC = Math.cos(course);
            // sideways along the ground (course grows) and up across the path (climb angle grows)
            double px = -cosC * rCourse + sinG * sinC * rGamma;
            double py = cosG * rGamma;
            double pz = -sinC * rCourse - sinG * cosC * rGamma;
            double accel = steer * (target - speed);
            hard = Math.abs(dCourse) * cosG + Math.abs(dGamma) > 0.45 || target < speed - 3.0;
            // force wanted besides gravity
            double nx = MASS * (px + accel * ux) - fx;
            double ny = MASS * (py + accel * uy + gReal) - fy;
            double nz = MASS * (pz + accel * uz) - fz;
            double q = 0.5 * rho * speed * speed;
            if (q > 0.0) {
                double along = nx * ux + ny * uy + nz * uz;
                double sx = nx - along * ux, sy = ny - along * uy, sz = nz - along * uz;
                double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
                double lift = Math.min(sl, q * WING_AREA * CL_MAX);
                if (lift > 1.0) {
                    double cl = lift / (q * WING_AREA);
                    double induced = q * WING_AREA * INDUCED * cl * cl;
                    double lx = sx / sl * lift, ly = sy / sl * lift, lz = sz / sl * lift;
                    fx += lx - induced * ux;
                    fy += ly - induced * uy;
                    fz += lz - induced * uz;
                    // the field gives what the wings do not, and pushes against the wings' induced drag
                    nx += induced * ux - lx;
                    ny += induced * uy - ly;
                    nz += induced * uz - lz;
                }
            }
            wx = nx;
            wy = ny;
            wz = nz;
            share = false;
        } else {
            // hover: upright body; jump climbs, gently at first, sneak sinks, neither holds the height;
            // W/A/S/D push along the ground by the heading
            double vh = Math.sqrt(vx * vx + vz * vz);
            double side = drag(0.5 * rho * CDA_SIDE * vh);
            fx = -side * vx;
            fz = -side * vz;
            fy = -drag(0.5 * rho * CDA_END * Math.abs(vy)) * vy;
            climb = up ? Math.min(climbMax, climb + CLIMB_RAMP * agility * DT) : 0.0;
            double ey = (up ? climb : down ? -sink : 0.0) - vy;
            hard = Math.abs(ey) > 3.0 && ey * vy < 0.0;
            double fwd = (ahead ? 1 : 0) - (back ? 1 : 0);
            double str = (keys.field_74370_x.func_151470_d() ? 1 : 0) - (keys.field_74366_z.func_151470_d() ? 1 : 0);
            double hx = 0.0, hz = 0.0;
            double ix = 0.0, iz = 0.0;   // the W/A/S/D direction along the ground, by the heading
            if (fwd != 0 || str != 0) {
                double yaw = Math.toRadians(aimYaw);
                ix = str * Math.cos(yaw) - fwd * Math.sin(yaw);
                iz = fwd * Math.cos(yaw) + str * Math.sin(yaw);
                double il = Math.sqrt(ix * ix + iz * iz);
                ix /= il;
                iz /= il;
            }
            if (oriented && (ix != 0.0 || iz != 0.0)) {
                if (vx * ix + vz * iz < CRUISE) {
                    hx = ix * 1000.0;
                    hz = iz * 1000.0;
                }
            } else if (!oriented && engine) {
                // the bare field holds the body sideways like water: the speed along the ground relaxes toward the
                // swimming speed the keys ask for, or to rest; the wearer's own strokes, so no battery
                double k = drag(MASS / SWIM_TAU);
                fx += k * (ix * SWIM_SPEED - vx);
                fz += k * (iz * SWIM_SPEED - vz);
            }
            // force wanted: mass times (wanted acceleration + gravity) minus the drag it has to beat
            wy = MASS * (hold * ey + gReal) - fy;
            wx = (hx != 0.0 || hz != 0.0) ? MASS * hx - fx : 0.0;
            wz = (hx != 0.0 || hz != 0.0) ? MASS * hz - fz : 0.0;
            share = up;
        }

        boolean overload = hard && heat < HEAT_MAX;
        double cap = !engine ? 0.0 : overload ? THRUST_PEAK : THRUST_CONT;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (wl > cap) {
            if (share || cap <= 0.0) {
                // climbing and moving share the force by direction
                double k = wl > 0.0 ? cap / wl : 0.0;
                wx *= k;
                wy *= k;
                wz *= k;
            } else {
                // holding or sinking: the height comes first, the rest goes sideways
                wy = Math.max(-cap, Math.min(wy, cap));
                double side = Math.sqrt(wx * wx + wz * wz);
                double room = Math.sqrt(Math.max(0.0, cap * cap - wy * wy));
                if (side > room) {
                    wx *= room / side;
                    wz *= room / side;
                }
            }
        }
        // the field builds up: the force moves toward the wanted one by at most SPOOL of full force a tick
        double cx = wx - tx, cy = wy - ty, cz = wz - tz;
        double cl = Math.sqrt(cx * cx + cy * cy + cz * cz);
        double step = SPOOL * THRUST_CONT;
        if (cl > step) {
            cx *= step / cl;
            cy *= step / cl;
            cz *= step / cl;
        }
        tx += cx;
        ty += cy;
        tz += cz;
        // the power limit: more force than the power allows at this speed is not there
        double watts = power(vx, vy, vz);
        double pcap = overload ? POWER_PEAK : POWER_CONT;
        if (watts > pcap) {
            double fullX = tx, fullZ = tz;
            tx = 0.0;
            tz = 0.0;
            if (share || power(vx, vy, vz) > pcap) {
                // climbing (or not even the height can be held): everything shares the power
                double k = pcap / watts;
                tx = fullX * k;
                ty *= k;
                tz = fullZ * k;
            } else {
                // the height comes first, as with the force limit: the sideways part gets what power is left
                double lo = 0.0, hi = 1.0;
                for (int i = 0; i < 12; i++) {
                    double mid = 0.5 * (lo + hi);
                    tx = fullX * mid;
                    tz = fullZ * mid;
                    if (power(vx, vy, vz) > pcap) {
                        hi = mid;
                    } else {
                        lo = mid;
                    }
                }
                tx = fullX * lo;
                tz = fullZ * lo;
            }
            watts = Math.min(pcap, power(vx, vy, vz));
        }
        double t = Math.sqrt(tx * tx + ty * ty + tz * tz);
        double over = Math.max((t - THRUST_CONT) / (THRUST_PEAK - THRUST_CONT),
                (watts - POWER_CONT) / (POWER_PEAK - POWER_CONT));
        if (over > 0.0) {
            heat += over;
        } else {
            heat = Math.max(0.0, heat - COOL);
        }

        vx += (tx + fx) / MASS * DT;
        vz += (tz + fz) / MASS * DT;
        vy += ((ty + fy) / MASS - gReal) * DT;
        player.field_70159_w = vx / 20.0;
        player.field_70179_y = vz / 20.0;
        player.field_70181_x = vy / 20.0;
        player.field_70143_R = 0.0F;
        lastVy = vy;
        lastVx = vx;
        lastVz = vz;
        if (engine) {
            kwSum += watts / 1000.0;
            if (++kwTicks >= REPORT_TICKS) {
                report(ENGINE, 0.0, 0.0);
            }
        }
    }

    /** The jetpack's tooltip says whether it has the orientation module; a suit's chestplate says so once it has. */
    @SubscribeEvent
    public void onTooltip(net.minecraftforge.event.entity.player.ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack != null && OrientationSchematic.item != null && stack.func_77973_b() == OrientationSchematic.item) {
            event.getToolTip().add(net.minecraft.client.resources.I18n.func_135052_a("p2rcompat.schematic.orientation.tip1"));
            event.getToolTip().add(net.minecraft.client.resources.I18n.func_135052_a("p2rcompat.schematic.orientation.tip2"));
            return;
        }
        if (stack == null || stack.func_190926_b() || !(stack.func_77973_b() instanceof IJetpackArmor)) {
            return;
        }
        if (OrientationModule.installed(stack)) {
            event.getToolTip().add(net.minecraft.client.resources.I18n.func_135052_a("p2rcompat.jetpack.oriented"));
        } else if (stack.func_77973_b().getClass().getSimpleName().equals("ItemJetpack")) {
            event.getToolTip().add(net.minecraft.client.resources.I18n.func_135052_a("p2rcompat.jetpack.vertical"));
        }
    }

    /**
     * Drag coefficient (N per m/s of speed) as used over one tick: c / (1 + c dt / m), the step of the exact solution,
     * so in thick air (Venus is 54 times Earth's) drag slows the body down to rest but never past it into reverse.
     * On Earth it differs from c by about 1 %.
     */
    private static double drag(double c) {
        return c / (1.0 + c * DT / MASS);
    }

    /** Sends the state with the average power of the ticks since the last report. */
    private void report(int state, double impact, double crash) {
        JetpackNet.send(state, kwTicks > 0 ? (float) (kwSum / kwTicks) : 0.0F, kwTicks, (float) Math.max(0.0, impact),
                (float) crash);
        kwSum = 0.0;
        kwTicks = 0;
    }

    private void stop(EntityPlayer player, double impact, double crash) {
        engine = false;
        glide = false;
        cruise = false;
        ((PlayerAirSpeedAccessor) player).p2rcompat$setAirSpeed(savedAirSpeed);
        tx = ty = tz = 0.0;
        report(OFF, impact, crash);
    }

    /**
     * Power the drive draws now (W) for the force of this tick at this velocity: holding the field, UPKEEP per newton
     * (and TILT_UPKEEP times more for the sideways part), plus the work done on the body at DRIVE_EFF (sideways at
     * TILT_EFF); work the body gives back (the force against the motion: sinking,
     * braking) recharges at REGEN_EFF, at most REGEN_MAX. Negative when it recharges more than the field costs.
     */
    private double power(double vx, double vy, double vz) {
        double t = Math.sqrt(tx * tx + ty * ty + tz * tz);
        double side = Math.sqrt(tx * tx + tz * tz);
        double workV = ty * vy;
        double workH = tx * vx + tz * vz;
        double drawn = Math.max(0.0, workV) / DRIVE_EFF + Math.max(0.0, workH) / TILT_EFF;
        double back = Math.max(0.0, -workV) + Math.max(0.0, -workH);
        return UPKEEP * (t + TILT_UPKEEP * side) + drawn - Math.min(REGEN_MAX, back * REGEN_EFF);
    }

    /** Gravity on the player in blocks/tick^2: Galacticraft's, with its gravity armor, or vanilla's. */
    private static double gravity(EntityPlayer player) {
        if (!gcGravityLooked) {
            gcGravityLooked = true;
            try {
                gcGravity = Class.forName("micdoodle8.mods.galacticraft.core.TransformerHooks")
                        .getMethod("getGravityForEntity", net.minecraft.entity.Entity.class);
            } catch (Throwable t) {
                gcGravity = null;
            }
        }
        if (gcGravity != null) {
            try {
                return ((Number) gcGravity.invoke(null, player)).doubleValue();
            } catch (Throwable ignored) {
                // vanilla below
            }
        }
        return VANILLA_G;
    }

    private static Class<?> zeroGType;
    private static boolean zeroGLooked;

    /** Space stations: Galacticraft runs its own free fall there, the jetpack does nothing. */
    private static boolean zeroG(EntityPlayer player) {
        if (!zeroGLooked) {
            zeroGLooked = true;
            try {
                zeroGType = Class.forName("micdoodle8.mods.galacticraft.api.world.IZeroGDimension");
            } catch (Throwable t) {
                zeroGType = null;
            }
        }
        return zeroGType != null && zeroGType.isInstance(player.field_70170_p.field_73011_w);
    }

    /** Air density relative to Earth's: Galacticraft's atmosphere density, none on airless worlds, 1 elsewhere. */
    private static double airDensity(EntityPlayer player) {
        Object provider = player.field_70170_p.field_73011_w;
        if (provider != densityProvider) {
            densityValue = lookUpDensity(provider);
            densityProvider = provider;
        }
        return densityValue;
    }

    private static double lookUpDensity(Object provider) {
        if (!(provider instanceof micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider)) {
            return 1.0;
        }
        micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider gc =
                (micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider) provider;
        if (gc.hasNoAtmosphere()) {
            return 0.0;
        }
        try {
            Object body = provider.getClass().getMethod("getCelestialBody").invoke(provider);
            Object atmosphere = body.getClass().getField("atmosphere").get(body);
            float density = ((Number) atmosphere.getClass().getMethod("relativeDensity").invoke(atmosphere)).floatValue();
            return Math.max(0.0, Math.min(100.0, density));
        } catch (Throwable t) {
            return 1.0;
        }
    }
}
