package p2rcompat.blast;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * The block part of one explosion that has not happened yet, worked out ray by ray while the fuse burns.
 *
 * <p>The rays are vanilla's (Explosion.doExplosionA): 1352 directions from the centre, each with its own random power
 * (drawn now instead of at the blast), stepping 0.3 blocks and losing power to every block's resistance. Each ray keeps
 * the blocks it would destroy (air is left out: breaking air does nothing) and how far it got. A block that changes
 * on a ray's path (water poured in, a wall built or blown away) sends that ray back to be worked out again; when many
 * change at once the whole plan starts over. At the blast the union of all rays is the list vanilla would have built.
 *
 * <p>A ray stops at a chunk nobody has loaded instead of loading or generating it (vanilla would). Only very large
 * blasts reach that far; if the chunk is loaded by the time of the blast, that ray is worked out again.
 */
final class BlastPlan {

    /** The vanilla ray directions, in vanilla's order: the surface of a 16 x 16 x 16 grid, normalised. */
    static final double[] DIR;
    static final int RAYS;

    static {
        double[] d = new double[1352 * 3];
        int n = 0;
        for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
                for (int l = 0; l < 16; l++) {
                    if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
                        double d0 = (double) ((float) j / 15.0F * 2.0F - 1.0F);
                        double d1 = (double) ((float) k / 15.0F * 2.0F - 1.0F);
                        double d2 = (double) ((float) l / 15.0F * 2.0F - 1.0F);
                        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
                        d[n * 3] = d0 / d3;
                        d[n * 3 + 1] = d1 / d3;
                        d[n * 3 + 2] = d2 / d3;
                        n++;
                    }
                }
            }
        }
        DIR = d;
        RAYS = n;
    }

    /** Above this many pending changes, starting over costs less than testing every change against every ray. */
    private static final int RESTART_CHANGES = 48;

    final World world;
    final Entity exploder;
    final float size;
    double x, y, z;
    /** Farthest any ray can reach (blocks): power at most 1.3 x size, at least 0.225 lost per 0.3 block step. */
    final double maxReach;
    /** Stands in for the real explosion when blocks are asked for their resistance. */
    Explosion probe;

    private final float[] power = new float[RAYS];
    /** Blocks each ray destroys, as BlockPos longs; null: the ray still has to be worked out. */
    private final long[][] hits = new long[RAYS][];
    /** Distance of each ray's last step from the centre. */
    private final float[] reach = new float[RAYS];
    /** Where a ray stopped at an unloaded chunk (BlockPos long), or Long.MIN_VALUE. */
    private final long[] stoppedAt = new long[RAYS];
    private int done;
    private int cursor;
    private final LongArrayList changes = new LongArrayList();
    /** Chunk columns this plan is filed under in BlastPlanner's index, as ChunkPos longs. */
    long[] columns = new long[0];

    BlastPlan(World world, Entity exploder, float size, double x, double y, double z) {
        this.world = world;
        this.exploder = exploder;
        this.size = size;
        this.maxReach = size * 1.3F / 0.22500001F * 0.3F + 1.0;
        for (int r = 0; r < RAYS; r++) {
            power[r] = 0.7F + world.field_73012_v.nextFloat() * 0.6F;
        }
        moveTo(x, y, z);
    }

    /** New centre: every ray has to be worked out again. */
    void moveTo(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.probe = new Explosion(world, exploder, x, y, z, size, false, true);
        java.util.Arrays.fill(hits, null);
        done = 0;
        cursor = 0;
        changes.clear();
    }

    boolean complete() {
        return done == RAYS && changes.isEmpty();
    }

    int remaining() {
        return RAYS - done + (changes.isEmpty() ? 0 : 1);
    }

    boolean contains(BlockPos pos) {
        double dx = pos.func_177958_n() + 0.5 - x, dy = pos.func_177956_o() + 0.5 - y, dz = pos.func_177952_p() + 0.5 - z;
        return dx * dx + dy * dy + dz * dz <= maxReach * maxReach;
    }

    void changed(BlockPos pos) {
        changes.add(pos.func_177986_g());
    }

    /** Sends the rays the pending changes touch back to be worked out. */
    private void applyChanges() {
        if (changes.isEmpty()) return;
        if (changes.size() > RESTART_CHANGES) {
            java.util.Arrays.fill(hits, null);
            done = 0;
            cursor = 0;
            changes.clear();
            return;
        }
        for (int c = 0; c < changes.size(); c++) {
            BlockPos p = BlockPos.func_177969_a(changes.getLong(c));
            double vx = p.func_177958_n() + 0.5 - x, vy = p.func_177956_o() + 0.5 - y, vz = p.func_177952_p() + 0.5 - z;
            double v2 = vx * vx + vy * vy + vz * vz;
            for (int r = 0; r < RAYS; r++) {
                if (hits[r] == null) continue;
                double t = vx * DIR[r * 3] + vy * DIR[r * 3 + 1] + vz * DIR[r * 3 + 2];
                // a step point inside the block lies within half a block diagonal (0.866) of its centre
                if (t < -0.9 || t > reach[r] + 0.9) continue;
                if (v2 - t * t > 0.78) continue;
                hits[r] = null;
                done--;
            }
        }
        changes.clear();
        if (cursor > 0) cursor = 0;
    }

    /** Works out up to n rays; returns how many were done. */
    int work(int n) {
        applyChanges();
        int did = 0;
        while (did < n && done < RAYS) {
            while (hits[cursor] != null) cursor = (cursor + 1) % RAYS;
            trace(cursor);
            done++;
            did++;
        }
        return did;
    }

    /** Finishes the plan now: rays still open, rays a change touched, and rays cut short by a chunk loaded since. */
    void finish() {
        applyChanges();
        for (int r = 0; r < RAYS; r++) {
            if (hits[r] != null && stoppedAt[r] != Long.MIN_VALUE) {
                BlockPos p = BlockPos.func_177969_a(stoppedAt[r]);
                if (loadedChunk(p.func_177958_n() >> 4, p.func_177952_p() >> 4) != null) {
                    hits[r] = null;
                    done--;
                }
            }
        }
        work(RAYS);
    }

    /** The blocks the blast destroys: every ray's, once each. */
    LongOpenHashSet blocks() {
        LongOpenHashSet set = new LongOpenHashSet();
        for (long[] h : hits) {
            if (h != null) for (long l : h) set.add(l);
        }
        return set;
    }

    private Chunk loadedChunk(int cx, int cz) {
        return world.func_72863_F().func_186026_b(cx, cz);
    }

    /**
     * One ray exactly as Explosion.doExplosionA steps it. Blocks are read straight from the chunk's sections, and a
     * section with nothing in it (open air, a crater) is crossed without reading anything: there a step only costs its
     * 0.225 of power, as in vanilla. A big blast's rays run hundreds of blocks through air.
     */
    private void trace(int r) {
        double d0 = DIR[r * 3], d1 = DIR[r * 3 + 1], d2 = DIR[r * 3 + 2];
        float f = size * power[r];
        double d4 = x, d6 = y, d8 = z;
        LongArrayList out = new LongArrayList();
        int steps = 0;
        long stop = Long.MIN_VALUE;
        int lastCx = Integer.MIN_VALUE, lastCz = Integer.MIN_VALUE, lastSy = -1;
        Chunk chunk = null;
        net.minecraft.world.chunk.storage.ExtendedBlockStorage sec = null;
        for (; f > 0.0F; f -= 0.22500001F) {
            int bx = (int) Math.floor(d4), by = (int) Math.floor(d6), bz = (int) Math.floor(d8);
            if (by >= 0 && by < 256) {
                int cx = bx >> 4, cz = bz >> 4;
                if (cx != lastCx || cz != lastCz) {
                    lastCx = cx;
                    lastCz = cz;
                    chunk = loadedChunk(cx, cz);
                    lastSy = -1;
                }
                if (chunk == null) {
                    stop = new BlockPos(bx, by, bz).func_177986_g();
                    break;
                }
                if (by >> 4 != lastSy) {
                    lastSy = by >> 4;
                    sec = chunk.func_76587_i()[lastSy];
                    if (sec != null && sec.func_76663_a()) sec = null;
                }
                if (sec == null) {
                    // empty section: air
                    d4 += d0 * 0.3F;
                    d6 += d1 * 0.3F;
                    d8 += d2 * 0.3F;
                    steps++;
                    continue;
                }
                IBlockState state = sec.func_177485_a(bx & 15, by & 15, bz & 15);
                if (state.func_185904_a() != Material.field_151579_a) {
                    BlockPos pos = new BlockPos(bx, by, bz);
                    float f2 = exploder != null
                            ? exploder.func_180428_a(probe, world, pos, state)
                            : state.func_177230_c().getExplosionResistance(world, pos, null, probe);
                    f -= (f2 + 0.3F) * 0.3F;
                    if (f > 0.0F && (exploder == null || exploder.func_174816_a(probe, world, pos, state, f))) {
                        out.add(pos.func_177986_g());
                    }
                }
            }
            d4 += d0 * 0.3F;
            d6 += d1 * 0.3F;
            d8 += d2 * 0.3F;
            steps++;
        }
        hits[r] = out.toLongArray();
        reach[r] = steps * 0.3F;
        stoppedAt[r] = stop;
    }
}
