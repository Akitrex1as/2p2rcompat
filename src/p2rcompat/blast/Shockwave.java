package p2rcompat.blast;

import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * A large blast's destruction spread over several ticks, from the centre outwards, instead of in one tick: what
 * Explosion.doExplosionB does to its blocks (drops with the same chance, onBlockExploded, fire), and for the largest
 * blasts what doExplosionA does to entities, each entity when the wave reaches its distance. The wave advances by a
 * block budget per tick, so the server never stalls on hundreds of thousands of blocks; clients get the changes as
 * ordinary block updates.
 */
final class Shockwave {

    final World world;
    final Explosion explosion;
    final double x, y, z;
    final float size;
    final boolean fire;
    private final long[] blocks;
    private final float dropChance;
    private int next;
    private final Entity[] entities;
    private final double[] entityDist;
    private int nextEntity;
    /** The crater's radius (its farthest block), and the id clients know this blast's effects by (0: none). */
    final float radius;
    int fxId;

    Shockwave(ExplosionAccess ex, List<BlockPos> list, List<Entity> hit, float dropNumerator) {
        this.explosion = (Explosion) ex;
        this.world = ex.p2rcompat$world();
        this.x = ex.p2rcompat$x();
        this.y = ex.p2rcompat$y();
        this.z = ex.p2rcompat$z();
        this.size = ex.p2rcompat$size();
        this.fire = ex.p2rcompat$causesFire();
        this.dropChance = dropNumerator / size;
        // nearest first: squared distance (a positive float keeps its order as int bits) over the index, one primitive sort
        int n = list.size();
        long[] keys = new long[n];
        for (int i = 0; i < n; i++) {
            BlockPos p = list.get(i);
            double dx = p.func_177958_n() + 0.5 - x, dy = p.func_177956_o() + 0.5 - y, dz = p.func_177952_p() + 0.5 - z;
            keys[i] = ((long) Float.floatToIntBits((float) (dx * dx + dy * dy + dz * dz)) << 32) | i;
        }
        Arrays.sort(keys);
        radius = n == 0 ? 0.0F : (float) Math.sqrt(Float.intBitsToFloat((int) (keys[n - 1] >>> 32)));
        blocks = new long[n];
        for (int i = 0; i < n; i++) blocks[i] = list.get((int) keys[i]).func_177986_g();
        if (hit != null) {
            int m = hit.size();
            Entity[] e = hit.toArray(new Entity[0]);
            double[] ed = new double[m];
            Integer[] eo = new Integer[m];
            for (int i = 0; i < m; i++) {
                ed[i] = e[i].func_70011_f(x, y, z);
                eo[i] = i;
            }
            Arrays.sort(eo, (a, b) -> Double.compare(ed[a], ed[b]));
            entities = new Entity[m];
            entityDist = new double[m];
            for (int i = 0; i < m; i++) {
                entities[i] = e[eo[i]];
                entityDist[i] = ed[eo[i]];
            }
        } else {
            entities = new Entity[0];
            entityDist = new double[0];
        }
    }

    boolean done() {
        return phase == DONE;
    }

    private static final int BREAK = 0, LIGHT = 1, SEND = 2, DONE = 3;
    private int phase = BREAK;

    /**
     * Works until maxBlocks blocks are broken or the deadline (System.nanoTime) passes. Phases: break the blocks from
     * the centre out, hitting entities as the wave reaches them; then light and neighbour updates for every block taken
     * out of storage directly; then the corrected sections to clients. Returns how many blocks it broke.
     */
    int step(int maxBlocks, long deadline) {
        int broke = 0;
        ticks++;
        long t = System.nanoTime();
        if (phase == BREAK) {
            broke = breakBlocks(maxBlocks, deadline);
            long t1 = System.nanoTime();
            hitEntities(deadline);
            long t2 = System.nanoTime();
            nsBreak += t1 - t; maxBreak = Math.max(maxBreak, t1 - t);
            nsHit += t2 - t1; maxHitStep = Math.max(maxHitStep, t2 - t1);
            t = t2;
            if (next >= blocks.length && nextEntity >= entities.length) phase = LIGHT;
        }
        if (phase == LIGHT && System.nanoTime() < deadline) {
            boolean fin = relight(deadline);
            long t1 = System.nanoTime();
            maxLightStep = Math.max(maxLightStep, t1 - t);
            t = t1;
            if (fin) phase = SEND;
        }
        if (phase == SEND && System.nanoTime() < deadline) {
            boolean fin = sendSections(deadline);
            long t1 = System.nanoTime();
            nsSend += t1 - t; maxSendStep = Math.max(maxSendStep, t1 - t);
            if (fin) {
                phase = DONE;
                report();
                if (fxId != 0) BlastFxNet.settled(world, fxId, x, y, z, size, radius);
            }
        }
        return broke;
    }

    // ------------------------------------------------------------------ timing, for the log line at the end of a wave

    private int ticks, slowCount, fastCount, hitCount, lightCount, notifyCount, sentChunks;
    private long nsBreak, maxBreak, nsSlow, maxSlow, nsHit, maxHit, maxHitStep, nsLight, maxLight, nsNotify, maxNotify,
            maxLightStep, nsSend, maxSendStep, nsSky;
    private String slowName = "-", hitName = "-";
    private final long born = System.nanoTime();

    private static long ms(long ns) {
        return ns / 1_000_000L;
    }

    private void report() {
        if (p2rcompat.Profiling.on) System.out.println("[2P2Rcompat] Хвиля (сила " + size + ") завершена за " + ticks + " тіків ("
                + ms(System.nanoTime() - born) + " мс): блоків " + blocks.length + " (напряму " + fastCount
                + ", звичайним шляхом " + slowCount + "); мс, сума / найбільше за тік: руйнування " + ms(nsBreak) + " / "
                + ms(maxBreak) + " [з них звичайні блоки " + ms(nsSlow) + ", найдовший " + ms(maxSlow) + " " + slowName
                + "; небо по чанках " + ms(nsSky) + "], сутності " + hitCount + " шт. " + ms(nsHit) + " / " + ms(maxHitStep)
                + " [найдовша " + ms(maxHit) + " " + hitName + "], світло " + lightCount + " шт. " + ms(nsLight) + " / "
                + ms(maxLightStep) + " [найдовше " + ms(maxLight) + "], сусіди " + notifyCount + " шт. " + ms(nsNotify)
                + " [найдовше " + ms(maxNotify) + "], відправка " + sentChunks + " чанків " + ms(nsSend) + " / "
                + ms(maxSendStep));
    }

    private int breakBlocks(int maxBlocks, long deadline) {
        int start = next;
        int end = Math.min(blocks.length, next + maxBlocks);
        int i = start;
        for (; i < end; i++) {
            if ((i & 7) == 0 && i > start && System.nanoTime() > deadline) break;
            BlockPos pos = BlockPos.func_177969_a(blocks[i]);
            if (!world.func_175667_e(pos)) continue;
            IBlockState state = world.func_180495_p(pos);
            if (state.func_185904_a() == Material.field_151579_a) continue;
            Block block = state.func_177230_c();
            // the drop chance is rolled first: vanilla builds the drop list and posts HarvestDropsEvent for every block,
            // then keeps each drop with this chance (1/1024 for the nuke); rolling first skips that for the blocks that
            // drop nothing, with the same number of drops on average
            if (block.func_149659_a(explosion) && (dropChance >= 1.0F || world.field_73012_v.nextFloat() < dropChance)) {
                block.func_180653_a(world, pos, state, 1.0F, 0);
            }
            if (fastRemove(pos, state, block)) {
                fastCount++;
            } else {
                long s0 = System.nanoTime();
                block.onBlockExploded(world, pos, explosion);
                long d = System.nanoTime() - s0;
                slowCount++;
                nsSlow += d;
                if (d > maxSlow) {
                    maxSlow = d;
                    slowName = String.valueOf(block.getRegistryName());
                }
            }
        }
        if (fire) {
            for (int k = start; k < i; k++) {
                BlockPos pos = BlockPos.func_177969_a(blocks[k]);
                if (world.func_180495_p(pos).func_185904_a() == Material.field_151579_a
                        && world.func_180495_p(pos.func_177977_b()).func_185913_b() && world.field_73012_v.nextInt(3) == 0) {
                    world.func_175656_a(pos, Blocks.field_150480_ab.func_176223_P());
                }
            }
        }
        next = i;
        long s0 = System.nanoTime();
        skyLightTouched();
        nsSky += System.nanoTime() - s0;
        return i - start;
    }

    /** Entities the wave has reached: everything closer than the blocks broken so far, or all once they are done. */
    private void hitEntities(long deadline) {
        double front = next >= blocks.length ? Double.MAX_VALUE : Math.sqrt(distSq(blocks[next - 1 < 0 ? 0 : next - 1]));
        while (nextEntity < entities.length && entityDist[nextEntity] <= front) {
            if (System.nanoTime() > deadline) return;
            Entity e = entities[nextEntity++];
            long s0 = System.nanoTime();
            hit(e);
            long d = System.nanoTime() - s0;
            hitCount++;
            if (d > maxHit) {
                maxHit = d;
                hitName = e.getClass().getSimpleName();
            }
        }
    }

    // ------------------------------------------------------------------ fast removal

    /** Blocks taken out straight from the chunk's storage, for the light pass. */
    private final it.unimi.dsi.fastutil.longs.LongArrayList fast = new it.unimi.dsi.fastutil.longs.LongArrayList();
    private int lightNext;
    private final java.util.Set<Chunk> touched = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    /** Every chunk the wave took blocks out of directly, with the sections it changed (bit per section). */
    private final java.util.Map<Chunk, Integer> sections = new java.util.IdentityHashMap<>();
    private java.util.Iterator<java.util.Map.Entry<Chunk, Integer>> sending;

    private static final java.util.Map<Class<?>, Boolean> PLAIN = new java.util.IdentityHashMap<>();

    /**
     * A plain block (no tile entity, no light of its own, and blown up the default way; its own breakBlock and
     * onBlockDestroyedByExplosion are still called) is taken out of the chunk's storage directly: no light flood fill and no neighbour updates for every block
     * of the crater while the wave runs, which is what made a big blast take seconds. Its chunk's sky light from above
     * is redone once per tick (skyLightTouched) and clients get the changed sections; full light and neighbour updates
     * follow after the wave (relight). Anything else goes through onBlockExploded as vanilla does.
     */
    private boolean fastRemove(BlockPos pos, IBlockState state, Block block) {
        if (!(world instanceof WorldServer) || block.hasTileEntity(state) || state.func_185906_d() > 0 || !plain(block)) {
            return false;
        }
        Chunk chunk = world.func_175726_f(pos);
        ExtendedBlockStorage[] storage = chunk.func_76587_i();
        int y = pos.func_177956_o();
        ExtendedBlockStorage sec = y >= 0 && y < 256 ? storage[y >> 4] : null;
        if (sec == null) return false;
        sec.func_177484_a(pos.func_177958_n() & 15, y & 15, pos.func_177952_p() & 15, Blocks.field_150350_a.func_176223_P());
        touched.add(chunk);
        sections.merge(chunk, 1 << (y >> 4), (u, v) -> u | v);
        ((WorldServer) world).func_184164_w().func_180244_a(pos);
        BlastPlanner.onChange(world, pos, state, Blocks.field_150350_a.func_176223_P());
        fast.add(pos.func_177986_g());
        // what the default onBlockExploded does besides setting air: Chunk.setBlockState calls the old block's
        // breakBlock (leaves and logs wake nearby leaves for decay, doors take their other half), then
        // onBlockDestroyedByExplosion (TNT lights up)
        block.func_180663_b(world, pos, state);
        block.func_180652_a(world, pos, explosion);
        return true;
    }

    /** True if the block's class blows up the default way (set to air, breakBlock, onBlockDestroyedByExplosion). */
    private static boolean plain(Block block) {
        Class<?> c = block.getClass();
        Boolean known = PLAIN.get(c);
        if (known == null) {
            known = Boolean.FALSE;
            try {
                known = c.getMethod("onBlockExploded", World.class, BlockPos.class, Explosion.class).getDeclaringClass() == Block.class;
            } catch (Throwable t) {
                known = Boolean.FALSE;
            }
            PLAIN.put(c, known);
        }
        return known;
    }

    /** Sky light straight from above (and the height and rain maps) of the chunks changed this tick. */
    private void skyLightTouched() {
        if (touched.isEmpty()) return;
        // one shared queue for all waves (a chunk once, however many waves touch it), worked off in BlastPlanner's
        // time budget: Pulsar's generateSkylightMap costs about a millisecond a chunk
        BlastPlanner.skyLater(touched);
        touched.clear();
    }

    private java.util.Iterator<Chunk> skyFlush;

    /** Before the light pass: sky light and height map of this wave's chunks still waiting in the queue. */
    private boolean flushSky(long deadline) {
        if (skyFlush == null) skyFlush = sections.keySet().iterator();
        while (skyFlush.hasNext()) {
            if (System.nanoTime() > deadline) return false;
            BlastPlanner.skyNow(skyFlush.next());
        }
        return true;
    }

    /**
     * After the wave: every block taken out directly gets the light check vanilla would have given it (light reaching
     * in sideways, under overhangs and into tunnels), and those next to something solid tell their neighbours (sand
     * falls, water flows in). True when finished.
     */
    private boolean relight(long deadline) {
        long f0 = System.nanoTime();
        boolean flushed = flushSky(deadline);
        nsSky += System.nanoTime() - f0;
        if (!flushed) return false;
        while (lightNext < fast.size()) {
            long s0 = System.nanoTime();
            if (s0 > deadline) return false;
            BlockPos p = BlockPos.func_177969_a(fast.getLong(lightNext++));
            if (!world.func_175667_e(p)) continue;
            world.func_175664_x(p);
            long s1 = System.nanoTime();
            lightCount++;
            nsLight += s1 - s0;
            maxLight = Math.max(maxLight, s1 - s0);
            for (net.minecraft.util.EnumFacing f : net.minecraft.util.EnumFacing.values()) {
                if (world.func_180495_p(p.func_177972_a(f)).func_185904_a() != Material.field_151579_a) {
                    world.func_175685_c(p, Blocks.field_150350_a, false);
                    long s2 = System.nanoTime();
                    notifyCount++;
                    nsNotify += s2 - s1;
                    maxNotify = Math.max(maxNotify, s2 - s1);
                    break;
                }
            }
        }
        fast.clear();
        return true;
    }

    /** The changed sections once more, now with their light right, to everyone who sees the chunk. True when finished. */
    private boolean sendSections(long deadline) {
        if (!(world instanceof WorldServer)) return true;
        if (sending == null) sending = sections.entrySet().iterator();
        while (sending.hasNext()) {
            if (System.nanoTime() > deadline) return false;
            java.util.Map.Entry<Chunk, Integer> e = sending.next();
            Chunk chunk = e.getKey();
            net.minecraft.server.management.PlayerChunkMapEntry entry =
                    ((WorldServer) world).func_184164_w().func_187301_b(chunk.field_76635_g, chunk.field_76647_h);
            if (entry != null) {
                entry.func_187267_a(new net.minecraft.network.play.server.SPacketChunkData(chunk, e.getValue()));
                sentChunks++;
            }
        }
        sections.clear();
        return true;
    }

    private double distSq(long l) {
        BlockPos p = BlockPos.func_177969_a(l);
        double dx = p.func_177958_n() + 0.5 - x, dy = p.func_177956_o() + 0.5 - y, dz = p.func_177952_p() + 0.5 - z;
        return dx * dx + dy * dy + dz * dz;
    }

    /** One entity, as Explosion.doExplosionA's entity loop treats it. */
    private void hit(Entity entity) {
        if (entity.field_70128_L || entity.field_70170_p != world || entity.func_180427_aV()) return;
        float f3 = size * 2.0F;
        double d12 = entity.func_70011_f(x, y, z) / (double) f3;
        if (d12 > 1.0) return;
        double d5 = entity.field_70165_t - x;
        double d7 = entity.field_70163_u + (double) entity.func_70047_e() - y;
        double d9 = entity.field_70161_v - z;
        double d13 = Math.sqrt(d5 * d5 + d7 * d7 + d9 * d9);
        if (d13 == 0.0) return;
        d5 /= d13;
        d7 /= d13;
        d9 /= d13;
        double d14 = (double) world.func_72842_a(new Vec3d(x, y, z), entity.func_174813_aQ());
        double d10 = (1.0 - d12) * d14;
        entity.func_70097_a(DamageSource.func_94539_a(explosion), (float) ((int) ((d10 * d10 + d10) / 2.0 * 7.0 * (double) f3 + 1.0)));
        double d11 = d10;
        if (entity instanceof EntityLivingBase) {
            d11 = EnchantmentProtection.func_92092_a((EntityLivingBase) entity, d10);
        }
        entity.field_70159_w += d5 * d11;
        entity.field_70181_x += d7 * d11;
        entity.field_70179_y += d9 * d11;
        if (entity instanceof EntityPlayer) {
            // vanilla sends players their push inside the explosion packet; that has long gone, so send it now
            EntityPlayer player = (EntityPlayer) entity;
            if (!player.func_175149_v() && (!player.func_184812_l_() || !player.field_71075_bZ.field_75100_b)) {
                entity.field_70133_I = true;
            }
        }
    }
}
