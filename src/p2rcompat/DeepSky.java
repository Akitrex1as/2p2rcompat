package p2rcompat;

import java.util.HashMap;
import java.util.Map;

/**
 * Which planets of other stars a telescope can observe from where it stands. Galactic Research only shows the bodies of
 * the telescope's own star system, so other systems could never be researched and had to be unlocked from the start.
 * Now the edge of the Solar System looks out to Alpha Centauri, and Proxima b looks on to Tau Ceti.
 * DeepSkyMixin adds them to the telescope.
 */
public final class DeepSky {

    /** Dimension of the telescope -> the bodies it also sees. */
    private static final Map<Integer, String[]> VISIBLE = new HashMap<>();

    static {
        String[] alphaCentauri = {"proxima_b", "centauri_b"};
        VISIBLE.put(-1008, alphaCentauri);                  // Pluto
        VISIBLE.put(-1009, alphaCentauri);                  // Kuiper Belt
        VISIBLE.put(-1023, alphaCentauri);                  // Haumea
        VISIBLE.put(-1025, new String[]{"tauceti_f"});      // Proxima b
    }

    private DeepSky() {
    }

    /** Names of the bodies, or null when the dimension has none. */
    public static String[] visibleFrom(int dimension) {
        return VISIBLE.get(dimension);
    }
}
