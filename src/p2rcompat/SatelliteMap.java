package p2rcompat;

import java.util.List;
import java.util.Map;
import igentuman.galacticresearch.client.capability.PlayerClientSpaceData;
import igentuman.galacticresearch.client.capability.SpaceClientCapabilityHandler;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.galaxies.Star;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ResourceLocation;

/**
 * What Galacticraft's display screen may show depends on what is in orbit (owner's design, 2026-11-25):
 *  - the map of the land around the screen is a satellite picture:
 *      on Earth (and worlds that are not celestial bodies) it needs a space station - any player's, on this server;
 *      on a space station it always works;
 *      on any other planet or moon it needs that body researched by a Galactic Research satellite mission
 *      (no station can orbit a moon; GR researches moons together with their planet);
 *  - the celestial screens draw only the stars, planets and moons the viewer has researched.
 * Galacticraft sends every client the list of all stations (WorldUtil.registeredSpaceStations) and Galactic Research
 * keeps the client's researched bodies in a player capability, so nothing needs a packet of its own.
 * Without a picture the screen shows animated static (NO_SIGNAL frames from tools/no_signal.py).
 */
public final class SatelliteMap {
    private static final int FRAMES = 6;
    private static final ResourceLocation[] NO_SIGNAL = new ResourceLocation[FRAMES];
    static {
        for (int i = 0; i < FRAMES; i++) NO_SIGNAL[i] = new ResourceLocation("p2rcompat", "textures/screen/no_signal_" + i + ".png");
    }

    private SatelliteMap() {}

    /** the static frame to show now: about 14 frames a second */
    public static ResourceLocation noSignal() {
        return NO_SIGNAL[(int) ((System.currentTimeMillis() / 70L) % FRAMES)];
    }

    public static boolean anyStation() {
        Map<Integer, Integer> stations = WorldUtil.registeredSpaceStations;
        return stations != null && !stations.isEmpty();
    }

    /** may the screen show the satellite map of the world with this dimension id? */
    public static boolean mapUnlocked(int dim) {
        CelestialBody body = dim == 0 ? null : GalaxyRegistry.getCelestialBodyFromDimensionID(dim);
        if (body == null) return anyStation();
        if (body instanceof Satellite) return true;
        return researched(body);
    }

    /** the body of a world other than Earth, for drawing its globe; null on Earth and non-body worlds */
    public static CelestialBody bodyOf(int dim) {
        return dim == 0 ? null : GalaxyRegistry.getCelestialBodyFromDimensionID(dim);
    }

    /** has the client player researched this body (stars and Earth count as known)? Unknown data fails open. */
    public static boolean researched(CelestialBody body) {
        if (body == null || body instanceof Star) return true;
        if (body instanceof Satellite) {
            // a station icon only where a station really orbits: values of the client's station list are the
            // orbit types, which are the dimension ids of Galacticraft's station bodies
            Map<Integer, Integer> stations = WorldUtil.registeredSpaceStations;
            return stations != null && stations.containsValue(body.getDimensionID());
        }
        List<String> missions = missions();
        if (missions == null) return true;
        String name = body.getName();
        if (name == null || "overworld".equals(name) || missions.contains(name)) return true;
        Planet parent = body instanceof Moon ? ((Moon) body).getParentPlanet()
                : body instanceof Satellite ? ((Satellite) body).getParentPlanet() : null;
        // the Moon needs its own mission even though Earth is known from the start
        return parent != null && !"overworld".equals(parent.getName()) && missions.contains(parent.getName());
    }

    /** researched by name, for screens that know bodies only by texture; a moon also counts through its planet */
    public static boolean researchedName(String name, String parent) {
        List<String> missions = missions();
        return missions == null || missions.contains(name) || (parent != null && missions.contains(parent));
    }

    private static List<String> missions() {
        EntityPlayerSP player = Minecraft.func_71410_x().field_71439_g;
        if (player == null || SpaceClientCapabilityHandler.PLAYER_SPACE_CLIENT_DATA == null) return null;
        PlayerClientSpaceData data = player.getCapability(SpaceClientCapabilityHandler.PLAYER_SPACE_CLIENT_DATA, null);
        return data == null ? null : data.getUnlockedMissions();
    }
}
