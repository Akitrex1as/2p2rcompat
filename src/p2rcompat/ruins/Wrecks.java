package p2rcompat.ruins;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * The two big ruins: a crashed ship and an abandoned satellite dish. Own designs after the idea of More Planets'
 * crashed alien ship and abandoned satellite, built from cheap blocks: the world's cheapest metal decoration,
 * Quark iron plates, Galacticraft grating, GalaxySpace future glass in the world's colour, iron bars; a single aluminium block on the dish.
 * Both stay within 24x16 blocks of their corner, inside the chunks loaded during population.
 */
final class Wrecks {

    private Wrecks() {}

    static final IBlockState AIR = Blocks.field_150350_a.func_176223_P();
    static IBlockState bars() { return Blocks.field_150411_aY.func_176223_P(); }

    static void set(World w, int x, int y, int z, IBlockState s) { SpaceRuins.set(w, x, y, z, s); }

    /** hull radius along the ship: a tapered nose, a straight body */
    static int radius(int i) { return i < 2 ? 1 : i < 5 ? 2 : 3; }

    /**
     * A crashed ship lying along +x, 23 long plus its nozzles, its belly a block into the ground. The whole hull is one
     * material (the world's cheapest metal decoration); the cockpit canopy is future glass in the world's colour, the nozzles iron bars,
     * the walkway grating. Holes in the plating, a gap where it broke, debris ahead, two chests in the hold.
     */
    static void ship(World w, Random r, int x0, int y, int z0, IBlockState hull, IBlockState grating, IBlockState glass, IBlockState light) {
        int cz = z0 + 4, len = 23, cy = y + 2;
        int breakAt = 13 + r.nextInt(3);
        for (int i = 0; i < len; i++) {
            int x = x0 + i, rad = radius(i);
            boolean broken = i == breakAt || i == breakAt + 1;
            for (int dy = -rad; dy <= rad; dy++) for (int dz = -rad; dz <= rad; dz++) {
                int ady = Math.abs(dy), adz = Math.abs(dz);
                if (ady + adz > rad + rad / 2) continue;                  // octagon
                boolean shell = ady == rad || adz == rad || ady + adz == rad + rad / 2;
                int yy = cy + dy, zz = cz + dz;
                if (i == 0 || i == len - 1) { set(w, x, yy, zz, hull); continue; }   // closed nose and stern
                if (!shell) { set(w, x, yy, zz, AIR); continue; }
                if (broken && (dy > -rad || r.nextInt(3) == 0)) { set(w, x, yy, zz, AIR); continue; }
                if (r.nextInt(100) < 12 && dy > -rad) { set(w, x, yy, zz, AIR); continue; }      // torn plating
                set(w, x, yy, zz, i < 6 && dy >= 1 ? glass : hull);
            }
            if (!broken && i > 0 && i < len - 1) set(w, x, cy - rad + 1, cz, grating);          // walkway
        }
        for (int dy = -1; dy <= 1; dy += 2) for (int dz = -1; dz <= 1; dz += 2) set(w, x0 + len, cy + dy, cz + dz, bars());
        for (int n = 0; n < 6 + r.nextInt(5); n++) set(w, x0 - 1 - r.nextInt(4), y, cz + r.nextInt(9) - 4, hull);
        SpaceRuins.chest(w, r, x0 + 9, y, cz - 1);
        SpaceRuins.chest(w, r, x0 + 11, y, cz + 1);
        if (light != null) set(w, x0 + 7, y + 1, cz, light);
    }

    /**
     * An abandoned satellite dish: a round base of iron plates with a grating rim, an iron-plate mast, a dish of the
     * world's metal panels (a paraboloid of radius 6, tilted 40 degrees towards +x, some panels missing), a feed horn
     * of iron bars and one aluminium block at the focus. A chest at the mast.
     */
    static void satellite(World w, Random r, int x0, int y, int z0, IBlockState plate, IBlockState grating, IBlockState panel,
                          IBlockState aluminium, IBlockState light) {
        int cx = x0 + 7, cz = z0 + 7;
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
            int d2 = dx * dx + dz * dz;
            if (d2 > 37) continue;
            set(w, cx + dx, y - 1, cz + dz, d2 > 26 ? grating : plate);
            for (int dy = 0; dy < 14; dy++) set(w, cx + dx, y + dy, cz + dz, AIR);
        }
        int mast = 5;
        for (int dy = 0; dy < mast; dy++) set(w, cx, y + dy, cz, plate);
        for (int dy = 0; dy < 2; dy++) for (int[] o : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) set(w, cx + o[0], y + dy, cz + o[1], bars());

        double tilt = Math.toRadians(40), ct = Math.cos(tilt), st = Math.sin(tilt), f = 3.0;
        double ox = cx, oy = y + mast + 0.5, oz = cz;
        for (double a = -6; a <= 6; a += 0.5) for (double b = -6; b <= 6; b += 0.5) {
            double rr = a * a + b * b;
            if (rr > 36 || r.nextInt(100) < 8) continue;
            double h = rr / (4 * f), px = a * ct - h * st, py = a * st + h * ct;
            set(w, (int) Math.round(ox + px), (int) Math.round(oy + py), (int) Math.round(oz + b), panel);
        }
        for (int k = 1; k <= 3; k++) set(w, (int) Math.round(ox - k * st), (int) Math.round(oy + k * ct), cz, bars());
        set(w, (int) Math.round(ox - 4 * st), (int) Math.round(oy + 4 * ct), cz, aluminium);   // the only aluminium block
        SpaceRuins.chest(w, r, cx + 2, y, cz - 2);
        if (light != null) set(w, cx - 2, y, cz + 2, light);
    }
}
