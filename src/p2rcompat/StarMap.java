package p2rcompat;

import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;

import java.util.List;

/** What StarMapMixin adds to AsmodeusCore's star map for StarMapListMixin and StarMapStarsMixin. */
public interface StarMap {

    StarMapList p2rcompat$list();

    /** Counts anew which rows of the list are shown. */
    void p2rcompat$updateList();

    /** @return true if the wheel scrolled the list and must not zoom the map */
    boolean p2rcompat$wheel(int mouseX, int wheel);

    void p2rcompat$setStars(List<SolarSystem> stars);
}
