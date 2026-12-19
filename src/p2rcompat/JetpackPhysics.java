package p2rcompat;

/**
 * The jetpack as a small physics model: forces, power and the controller that turns the pilot's keys into a force. Only
 * numbers, nothing of Minecraft, so it can be run and tested outside the game; JetpackFlight feeds it and moves the player.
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
 * <li>Ceiling: the field weakens away from the ground, so the drive climbs to 328 blocks and no higher, as
 * GalaxySpace's own jetpack did.</li>
 * <li>Gravity: real 9.81 m/s^2 on Earth while the drive runs; on Galacticraft worlds scaled by their gravity.</li>
 * </ul>
 *
 * <p>One tick, see {@link #tick}: hover or flight gives the force of the air and the force wanted of the field; the
 * wanted force is cut to what the field can give (its strength, how fast it builds up, the power); both move the body.
 */
final class JetpackPhysics {

    static final double G_EARTH = 9.81;
    /** Air at sea level on Earth (kg/m^3). */
    static final double RHO = 1.225;
    private static final double DT = 0.05;

    private static final double MASS = 110.0;
    /** Force of the field (N): continuous, and overloaded for a hard manoeuvre. */
    private static final double THRUST_CONT = 1470.0;
    private static final double THRUST_PEAK = 2205.0;
    /** Field build-up rate: share of continuous force the force can change by in one tick. */
    private static final double SPOOL = 0.2;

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
    /** Halvings when looking for the sideways force the power allows: 12 find it to 1/4096. */
    private static final int POWER_STEPS = 12;
    /** Overload budget: ticks at full overload, and how much of it comes back each tick without overload. */
    private static final double HEAT_MAX = 60.0;
    private static final double COOL = 0.5;

    private static final double CDA_SIDE = 0.9;
    private static final double CDA_END = 0.35;
    private static final double WING_AREA = 1.0;
    private static final double WING_CD0 = 0.02;
    private static final double CL_MAX = 1.3;
    private static final double INDUCED = 1.0 / (Math.PI * 0.8 * 4.0);
    /** Less lift than this (N) is not worth steering with. */
    private static final double MIN_LIFT = 1.0;

    /** Autopilot limits: cruise speed, climb speed and sink speed (m/s); the climb speed asked for grows this fast (m/s^2). */
    private static final double CRUISE = 40.0;
    private static final double CLIMB = 15.0;
    private static final double SINK = 6.0;
    private static final double CLIMB_RAMP = 5.0;
    /**
     * The highest the drive climbs (block height, GalaxySpace's 1.28 of the world's 256) and how fast it may climb per
     * block left below that (1/s): full climb speed up to 300, then slower and slower.
     */
    private static final double CEILING = 328.0;
    private static final double CEILING_SLOW = CLIMB / (CEILING - 300.0);
    /** Flight also slows down when it rises this much faster than allowed (m/s); less is left to steering. */
    private static final double CLIMB_SLACK = 3.0;
    /** How firmly the autopilot holds a vertical speed (1/s). */
    private static final double HOLD = 3.0;
    /** Speed (m/s) at which hover turns into flight that follows the view (along the ground), and back (any way). */
    private static final double CRUISE_ON = 6.0;
    private static final double CRUISE_OFF = 3.0;
    /** How firmly flight steers the velocity onto the heading (1/s); past what wings and nozzles give, it saturates. */
    private static final double STEER = 2.5;
    /** Sideways acceleration asked for in hover (m/s^2): more than there is, so the limits decide. */
    private static final double PUSH = 1000.0;
    /** What counts as a hard manoeuvre: this far off the heading (radians), or off the wanted speed (m/s). */
    private static final double HARD_TURN = 0.45;
    private static final double HARD_SPEED = 3.0;
    /**
     * The controller knows the gravity. The numbers above are for Earth; elsewhere its gains (how fast it turns,
     * climbs, holds the height) grow with the spare acceleration the field leaves over the weight, up to 3 times
     * (Earth 3.6 m/s^2, the Moon ~11). The sink speed grows with the square root, so stopping a sink takes the same
     * distance. How fast it really climbs is set by the power: on Earth 15 m/s, on lighter worlds the 15 m/s limit.
     */
    private static final double EARTH_MARGIN = THRUST_CONT / MASS - G_EARTH;
    private static final double MIN_AGILITY = 0.5;
    private static final double MAX_AGILITY = 3.0;
    /**
     * Without the orientation module the field holds the body sideways as water does: speed along the ground relaxes
     * toward the swimming speed (or to rest) with this time constant (s); W/A/S/D swim at SWIM_SPEED (m/s), vanilla's
     * swimming speed, by the wearer's own effort, so it costs no battery.
     */
    private static final double SWIM_TAU = 0.35;
    private static final double SWIM_SPEED = 2.5;

    /** What the pilot and the world give the model for one tick. */
    static final class Input {
        /** The drive runs; false when gliding on the wings with the battery empty. */
        boolean engine;
        /** The chest piece has the orientation module: the field may push sideways and the wings fly. */
        boolean oriented;
        boolean jump, sneak, forward, back, left, right;
        /** The heading, in Minecraft's degrees. */
        float yaw, pitch;
        /** Height of the feet (blocks). */
        double height;
        /** m/s^2 */
        double gravity;
        /** kg/m^3 */
        double airDensity;
    }

    /** Velocity of the player (m/s). The caller sets it before a tick and reads it after. */
    double vx, vy, vz;
    /** Flight along the path (true) or upright hover. */
    boolean cruise;

    /** Force of the field in the last tick (N): the spool limit works from it. */
    private double tx, ty, tz;
    /** Overload used up (ticks at full overload). */
    private double heat;
    /** Climb speed asked for while jump is held (m/s). */
    private double climb;

    // Worked out anew every tick:
    /** Force of the air on body and wings (N). */
    private double fx, fy, fz;
    /** Force wanted of the field (N). */
    private double wx, wy, wz;
    /** Climbing: height and moving share the force by direction. Otherwise the height comes first. */
    private boolean share;
    /** A hard manoeuvre may overload the drive: stopping a fall, pulling out of a dive, braking, turning hard. */
    private boolean hard;
    /** How much faster than on Earth the controller acts (EARTH_MARGIN). */
    private double agility;

    /** The jetpack is switched on or off. */
    void reset() {
        cruise = false;
        climb = 0.0;
        heat = 0.0;
        cutForce();
    }

    /** The battery ran out: the field is gone at once. */
    void cutForce() {
        tx = ty = tz = 0.0;
    }

    /** Moves the velocity on by one tick and returns the power the drive drew (W), negative when it recharged. */
    double tick(Input in) {
        agility = Math.max(MIN_AGILITY, Math.min(MAX_AGILITY, (THRUST_CONT / MASS - in.gravity) / EARTH_MARGIN));
        double speed = length(vx, vy, vz);
        chooseMode(in, speed);
        if (cruise) {
            fly(in, speed);
        } else {
            hover(in);
        }
        boolean overload = hard && heat < HEAT_MAX;
        limitForce(!in.engine ? 0.0 : overload ? THRUST_PEAK : THRUST_CONT);
        spool();
        double watts = limitPower(overload ? POWER_PEAK : POWER_CONT);
        trackHeat(watts);

        vx += (tx + fx) / MASS * DT;
        vz += (tz + fz) / MASS * DT;
        vy += ((ty + fy) / MASS - in.gravity) * DT;
        return watts;
    }

    /**
     * Flight starts from moving along the ground (a straight climb or an engine start while falling stays in hover,
     * which holds the height); a glide starts from any speed, so a fall turns into one. Without the module the field
     * only pulls along the line of gravity: no flight.
     */
    private void chooseMode(Input in, double speed) {
        double entry = in.engine ? Math.sqrt(vx * vx + vz * vz) : speed;
        if (!in.oriented) {
            cruise = false;
        } else if (!cruise && entry >= CRUISE_ON) {
            cruise = true;
        } else if (cruise && speed < CRUISE_OFF) {
            cruise = false;
        }
    }

    /**
     * Flight: the body lies along the path; the controller steers the velocity onto the heading, the wings giving what
     * they can across the path and the field the rest. Forward or jump speeds up to cruise, back or sneak brakes,
     * neither keeps the speed; gliding only turns.
     */
    private void fly(Input in, double speed) {
        double k = -drag(0.5 * in.airDensity * (CDA_END + WING_AREA * WING_CD0) * speed);
        fx = k * vx;
        fy = k * vy;
        fz = k * vz;
        steer(in, speed, targetSpeed(in, speed));
        useWings(0.5 * in.airDensity * speed * speed, vx / speed, vy / speed, vz / speed);
        share = false;
    }

    /** The fastest climb allowed at this height (m/s); above the ceiling it is negative: a gentle way back down. */
    private static double climbLimit(Input in) {
        return Math.max(-SINK, (CEILING - in.height) * CEILING_SLOW);
    }

    private double targetSpeed(Input in, double speed) {
        if (!in.engine) {
            return speed;
        }
        double target = in.back || in.sneak ? 0.0 : Math.max(speed, CRUISE_ON);
        if (in.forward || in.jump) {
            target = CRUISE;
        }
        // rising too fast under the ceiling: slow down, or a climb straight up would shoot far past it
        if (vy > 0.0) {
            target = Math.min(target, Math.max(0.0, climbLimit(in) + CLIMB_SLACK) / vy * speed);
        }
        return target;
    }

    /**
     * The path turns toward the heading as a pilot turns: the course (left and right) and the climb angle apart, each
     * faster the further off it is, so turning back is a flat turn. The speed is held apart, so a turn does not bleed
     * speed. Sets the force wanted to do it, gravity and the drag included.
     */
    private void steer(Input in, double speed, double target) {
        double steer = STEER * agility;
        // the path: its direction, climb angle and course
        double ux = vx / speed, uy = vy / speed, uz = vz / speed;
        double gamma = Math.asin(Math.max(-1.0, Math.min(1.0, uy)));
        double heading = Math.toRadians(in.yaw);
        double course = Math.sqrt(ux * ux + uz * uz) > 1.0E-3 ? Math.atan2(-ux, uz) : heading;
        double sinG = Math.sin(gamma), cosG = Math.cos(gamma);
        double sinC = Math.sin(course), cosC = Math.cos(course);
        // how far off the heading it is
        double dCourse = Math.IEEEremainder(heading - course, 2.0 * Math.PI);
        double climbAngle = -Math.toRadians(in.pitch);
        if (in.engine) {
            climbAngle = Math.min(climbAngle, Math.asin(Math.max(-1.0, Math.min(1.0, climbLimit(in) / speed))));
        }
        double dGamma = climbAngle - gamma;
        hard = Math.abs(dCourse) * cosG + Math.abs(dGamma) > HARD_TURN || target < speed - HARD_SPEED;
        // acceleration across the path: sideways along the ground (course grows) and up (climb angle grows)
        double rCourse = steer * speed * dCourse * cosG;
        double rGamma = steer * speed * dGamma;
        double px = -cosC * rCourse + sinG * sinC * rGamma;
        double py = cosG * rGamma;
        double pz = -sinC * rCourse - sinG * cosC * rGamma;
        // and along it
        double accel = steer * (target - speed);
        wx = MASS * (px + accel * ux) - fx;
        wy = MASS * (py + accel * uy + in.gravity) - fy;
        wz = MASS * (pz + accel * uz) - fz;
    }

    /**
     * The wings take over as much as they can of the wanted force across the path (u, its direction); the field gives
     * what they do not, and pushes against their induced drag. q is the pressure of the oncoming air.
     */
    private void useWings(double q, double ux, double uy, double uz) {
        if (q <= 0.0) {
            return;
        }
        double along = wx * ux + wy * uy + wz * uz;
        double sx = wx - along * ux, sy = wy - along * uy, sz = wz - along * uz;
        double across = length(sx, sy, sz);
        double lift = Math.min(across, q * WING_AREA * CL_MAX);
        if (lift <= MIN_LIFT) {
            return;
        }
        double cl = lift / (q * WING_AREA);
        double induced = q * WING_AREA * INDUCED * cl * cl;
        double lx = sx / across * lift, ly = sy / across * lift, lz = sz / across * lift;
        fx += lx - induced * ux;
        fy += ly - induced * uy;
        fz += lz - induced * uz;
        wx += induced * ux - lx;
        wy += induced * uy - ly;
        wz += induced * uz - lz;
    }

    /**
     * Hover: upright body; jump climbs, gently at first, sneak sinks, neither holds the height. W/A/S/D push along the
     * ground by the heading, or swim without the orientation module.
     */
    private void hover(Input in) {
        double vh = Math.sqrt(vx * vx + vz * vz);
        double side = drag(0.5 * in.airDensity * CDA_SIDE * vh);
        fx = -side * vx;
        fz = -side * vz;
        fy = -drag(0.5 * in.airDensity * CDA_END * Math.abs(vy)) * vy;

        climb = in.jump ? Math.min(CLIMB, climb + CLIMB_RAMP * agility * DT) : 0.0;
        double sink = SINK * Math.sqrt(agility);
        double wanted = in.jump ? climb : in.sneak ? -sink : 0.0;
        double ey = Math.min(wanted, climbLimit(in)) - vy;
        hard = Math.abs(ey) > HARD_SPEED && ey * vy < 0.0;
        // force wanted: mass times (wanted acceleration + gravity) minus the drag it has to beat
        wy = MASS * (HOLD * agility * ey + in.gravity) - fy;
        wx = 0.0;
        wz = 0.0;
        share = in.jump;
        moveAlongGround(in);
    }

    private void moveAlongGround(Input in) {
        // the direction of the keys, by the heading
        double ix = 0.0, iz = 0.0;
        double forward = (in.forward ? 1 : 0) - (in.back ? 1 : 0);
        double left = (in.left ? 1 : 0) - (in.right ? 1 : 0);
        if (forward != 0 || left != 0) {
            double yaw = Math.toRadians(in.yaw);
            ix = left * Math.cos(yaw) - forward * Math.sin(yaw);
            iz = forward * Math.cos(yaw) + left * Math.sin(yaw);
            double il = Math.sqrt(ix * ix + iz * iz);
            ix /= il;
            iz /= il;
        }
        if (in.oriented) {
            boolean pushed = ix != 0.0 || iz != 0.0;
            if (pushed && vx * ix + vz * iz < CRUISE) {
                wx = MASS * (ix * PUSH) - fx;
                wz = MASS * (iz * PUSH) - fz;
            }
        } else if (in.engine) {
            // the bare field holds the body sideways like water: the speed along the ground relaxes toward the
            // swimming speed the keys ask for, or to rest; the wearer's own strokes, so no battery
            double k = drag(MASS / SWIM_TAU);
            fx += k * (ix * SWIM_SPEED - vx);
            fz += k * (iz * SWIM_SPEED - vz);
        }
    }

    /** Cuts the wanted force to the most the field can give now (N). */
    private void limitForce(double most) {
        double wanted = length(wx, wy, wz);
        if (wanted <= most) {
            return;
        }
        if (share || most <= 0.0) {
            double k = wanted > 0.0 ? most / wanted : 0.0;
            wx *= k;
            wy *= k;
            wz *= k;
            return;
        }
        // holding or sinking: the height comes first, the rest goes sideways
        wy = Math.max(-most, Math.min(wy, most));
        double side = Math.sqrt(wx * wx + wz * wz);
        double room = Math.sqrt(Math.max(0.0, most * most - wy * wy));
        if (side > room) {
            wx *= room / side;
            wz *= room / side;
        }
    }

    /** The field builds up: its force moves toward the wanted one by at most SPOOL of full force a tick. */
    private void spool() {
        double cx = wx - tx, cy = wy - ty, cz = wz - tz;
        double change = length(cx, cy, cz);
        double step = SPOOL * THRUST_CONT;
        if (change > step) {
            cx *= step / change;
            cy *= step / change;
            cz *= step / change;
        }
        tx += cx;
        ty += cy;
        tz += cz;
    }

    /** More force than the power allows at this speed is not there. Returns the power drawn (W). */
    private double limitPower(double most) {
        double watts = power();
        if (watts <= most) {
            return watts;
        }
        double fullX = tx, fullZ = tz;
        tx = 0.0;
        tz = 0.0;
        if (share || power() > most) {
            // climbing (or not even the height can be held): everything shares the power
            double k = most / watts;
            tx = fullX * k;
            ty *= k;
            tz = fullZ * k;
        } else {
            // the height comes first, as with the force limit: the sideways part gets what power is left
            double lo = 0.0, hi = 1.0;
            for (int i = 0; i < POWER_STEPS; i++) {
                double mid = 0.5 * (lo + hi);
                tx = fullX * mid;
                tz = fullZ * mid;
                if (power() > most) {
                    hi = mid;
                } else {
                    lo = mid;
                }
            }
            tx = fullX * lo;
            tz = fullZ * lo;
        }
        return Math.min(most, power());
    }

    /** Overload heats the drive up, by force or by power, whichever is further over; anything less lets it cool. */
    private void trackHeat(double watts) {
        double over = Math.max((length(tx, ty, tz) - THRUST_CONT) / (THRUST_PEAK - THRUST_CONT),
                (watts - POWER_CONT) / (POWER_PEAK - POWER_CONT));
        if (over > 0.0) {
            heat += over;
        } else {
            heat = Math.max(0.0, heat - COOL);
        }
    }

    /**
     * Power the drive draws now (W) for the force of this tick at this velocity: holding the field, UPKEEP per newton
     * (and TILT_UPKEEP times more for the sideways part), plus the work done on the body at DRIVE_EFF (sideways at
     * TILT_EFF); work the body gives back (the force against the motion: sinking, braking) recharges at REGEN_EFF, at
     * most REGEN_MAX. Negative when it recharges more than the field costs.
     */
    private double power() {
        double side = Math.sqrt(tx * tx + tz * tz);
        double workV = ty * vy;
        double workH = tx * vx + tz * vz;
        double drawn = Math.max(0.0, workV) / DRIVE_EFF + Math.max(0.0, workH) / TILT_EFF;
        double back = Math.max(0.0, -workV) + Math.max(0.0, -workH);
        return UPKEEP * (length(tx, ty, tz) + TILT_UPKEEP * side) + drawn - Math.min(REGEN_MAX, back * REGEN_EFF);
    }

    /**
     * Drag coefficient (N per m/s of speed) as used over one tick: c / (1 + c dt / m), the step of the exact solution,
     * so in thick air (Venus is 54 times Earth's) drag slows the body down to rest but never past it into reverse.
     * On Earth it differs from c by about 1 %.
     */
    private static double drag(double c) {
        return c / (1.0 + c * DT / MASS);
    }

    private static double length(double x, double y, double z) {
        return Math.sqrt(x * x + y * y + z * z);
    }
}
