package p2rcompat.ruins;

import antiqueatlasautomarker.api.StructureMarkersAPI;
import net.minecraft.world.World;

/**
 * Atlas markers for the ruins on empty worlds (user request, 2026-12-07): Antique Atlas AutoMarker puts the marker
 * on a player's atlas once they come near, like its other structures. Icons from 2P2Rcompat (tools/atlas_markers.py),
 * registered in config/antiqueatlas/markers.json. Only loaded when AutoMarker is installed.
 */
final class RuinMarkers {

    private static final String[] TYPES = {"ruin", "probe", "bunker", "wreck", "satellite"};
    private static final String[] LABELS = {"Зруйнована станція", "Місце падіння зонда", "Бункер", "Розбитий корабель",
            "Покинутий супутник"};

    private RuinMarkers() {
    }

    static void mark(World world, int kind, int x, int z) {
        StructureMarkersAPI.markStructure(world, x, z, "2p2rcompat:" + TYPES[kind], LABELS[kind],
                "p2r_ruin_" + SpaceRuins.KINDS[kind]);
    }
}
