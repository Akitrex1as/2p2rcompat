package p2rcompat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Sneak and break a log of a natural tree with an axe: the rest of the tree comes down by itself, a few logs per tick
 * instead of all at once, so the server never has to relight and update a whole tree in one tick. The logs go into the
 * inventory as a few stacks (what does not fit lands on the stump), not as dozens of loose items. Every log costs the
 * axe one durability and a little hunger; when the axe breaks or leaves the hand the felling stops. Leaves decay as usual.
 *
 * A tree is the logs of the same block connected to the broken one, not below it, that touch at least a few natural
 * (decaying) leaves, so log walls and cabins with placed leaves are left alone. The largest trees of the pack are the
 * Barnarda C jungle tree of GalaxySpace (up to ~271 logs), the big jungle tree of AsmodeusCore (219) and the vanilla
 * mega jungle (~170), so MAX_LOGS has room for all of them.
 */
public final class TreeFeller {
    static final int MAX_LOGS = 320;
    static final int MAX_RADIUS = 16, MAX_HEIGHT = 80;
    static final int MIN_LEAVES = 3;
    static final int PER_TREE_PER_TICK = 2, PER_SERVER_PER_TICK = 8;
    static final float EXHAUSTION = 0.025f;

    private static final class Job {
        final EntityPlayer player; final World world; final Block block; final BlockPos stump;
        final ArrayDeque<BlockPos> logs; final List<ItemStack> loot = new ArrayList<>();
        Job(EntityPlayer p, World w, Block b, BlockPos s, ArrayDeque<BlockPos> l) { player = p; world = w; block = b; stump = s; logs = l; }
    }
    private final List<Job> jobs = new ArrayList<>();

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        World world = event.getWorld();
        if (player == null || world == null || world.field_72995_K || player instanceof FakePlayer) return;
        IBlockState state = event.getState();
        Block block = state.func_177230_c();
        BlockPos origin = event.getPos();
        // Leaf decay asks canSustainLeaves, so every log that keeps leaves alive answers true, modded ones included
        boolean isLog = block instanceof BlockLog || block.canSustainLeaves(state, world, origin) || block.isWood(world, origin);
        if (DEBUG) LOG.info("TreeFeller: {} broke {} (log {}, sneaking {})", player.func_70005_c_(), block.getRegistryName(), isLog, player.func_70093_af());
        if (!isLog) return;
        if (!player.func_70093_af()) return;                         // normal break without sneaking
        ItemStack held = player.func_184614_ca();
        if (player.field_71075_bZ.field_75098_d || !isAxe(held)) {
            LOG.info("TreeFeller: {} sneak-broke {} with {} (tools {}), creative {}: not felling", player.func_70005_c_(),
                    block.getRegistryName(), held.func_77973_b().getRegistryName(),
                    held.func_190926_b() ? "-" : held.func_77973_b().getToolClasses(held), player.field_71075_bZ.field_75098_d);
            return;
        }
        for (Job j : jobs) if (j.player == player) return;          // one tree at a time per player
        ArrayDeque<BlockPos> logs = findTree(world, origin, block);
        if (logs != null && !logs.isEmpty()) jobs.add(new Job(player, world, block, origin, logs));
        LOG.info("TreeFeller: {} cut {} at {}: {}", player.func_70005_c_(), block.getRegistryName(), origin,
                logs == null ? "not a natural tree (" + lastReason + ")" : logs.size() + " more logs");
    }

    static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("2P2Rcompat");
    static String lastReason = "";
    static final boolean DEBUG = false;
    public TreeFeller() { LOG.info("TreeFeller: ready (sneak + axe fells a tree, up to {} logs)", MAX_LOGS); }

    static boolean isAxe(ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return false;
        return stack.func_77973_b() instanceof ItemAxe || stack.func_77973_b().getToolClasses(stack).contains("axe");
    }

    /** logs of the tree in breadth-first order (nearest to the cut first), without the cut log; null if not a tree */
    static ArrayDeque<BlockPos> findTree(World world, BlockPos origin, Block block) {
        ArrayDeque<BlockPos> open = new ArrayDeque<>(), found = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>(), leaves = new HashSet<>();
        open.add(origin); seen.add(origin);
        int ox = origin.func_177958_n(), oy = origin.func_177956_o(), oz = origin.func_177952_p();
        while (!open.isEmpty()) {
            BlockPos p = open.poll();
            if (p != origin) found.add(p);
            if (found.size() > MAX_LOGS) { lastReason = "over " + MAX_LOGS + " logs"; return null; }   // a build
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                BlockPos q = p.func_177982_a(dx, dy, dz);
                int qy = q.func_177956_o();
                if (qy < oy || qy - oy > MAX_HEIGHT || Math.abs(q.func_177958_n() - ox) > MAX_RADIUS
                        || Math.abs(q.func_177952_p() - oz) > MAX_RADIUS || seen.contains(q)) continue;
                IBlockState s = world.func_180495_p(q);
                if (s.func_177230_c() == block) { seen.add(q); open.add(q); }
                else if (leaves.size() < MIN_LEAVES && isNaturalLeaves(world, q, s)) leaves.add(q);
            }
        }
        lastReason = found.size() + " logs, natural leaves " + leaves.size() + "/" + MIN_LEAVES;
        return leaves.size() >= MIN_LEAVES ? found : null;
    }

    static boolean isNaturalLeaves(World world, BlockPos pos, IBlockState s) {
        if (!s.func_177230_c().isLeaves(s, world, pos)) return false;
        if (s.func_177230_c() instanceof BlockLeaves && s.func_177227_a().contains(BlockLeaves.field_176237_a))
            return s.func_177229_b(BlockLeaves.field_176237_a);    // placed by a player: not decayable
        return true;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || jobs.isEmpty()) return;
        int budget = PER_SERVER_PER_TICK;
        for (Iterator<Job> it = jobs.iterator(); it.hasNext() && budget > 0; ) {
            Job job = it.next();
            for (int n = 0; n < PER_TREE_PER_TICK && budget > 0 && !job.logs.isEmpty(); n++, budget--) {
                if (!step(job)) { job.logs.clear(); break; }
            }
            if (job.logs.isEmpty()) { finish(job); it.remove(); }
        }
    }

    /** cuts the next log; false when the felling has to stop */
    private static boolean step(Job job) {
        EntityPlayer player = job.player;
        ItemStack axe = player.func_184614_ca();
        if (player.field_70128_L || !isAxe(axe)) return false;
        BlockPos pos = job.logs.poll();
        IBlockState state = job.world.func_180495_p(pos);
        if (state.func_177230_c() != job.block) return true;          // already gone
        NonNullList<ItemStack> drops = NonNullList.func_191196_a();
        job.block.getDrops(drops, job.world, pos, state, 0);
        job.world.func_175655_b(pos, false);                          // particles and sound, no loose items
        for (ItemStack d : drops) merge(job.loot, d);
        player.func_71020_j(EXHAUSTION);
        axe.func_77972_a(1, player);
        return !axe.func_190926_b();
    }

    private static void merge(List<ItemStack> loot, ItemStack d) {
        if (d.func_190926_b()) return;
        for (ItemStack l : loot) {
            if (ItemStack.func_179545_c(l, d) && ItemStack.func_77970_a(l, d)) {
                int move = Math.min(d.func_190916_E(), l.func_77976_d() - l.func_190916_E());
                l.func_190917_f(move); d.func_190918_g(move);
                if (d.func_190926_b()) return;
            }
        }
        loot.add(d);
    }

    private static void finish(Job job) {
        boolean online = !job.player.field_70128_L;
        for (ItemStack s : job.loot) {
            if (online) job.player.field_71071_by.func_70441_a(s);
            if (!s.func_190926_b()) {
                EntityItem e = new EntityItem(job.world, job.stump.func_177958_n() + 0.5, job.stump.func_177956_o() + 0.5,
                        job.stump.func_177952_p() + 0.5, s);
                e.func_174869_p();
                job.world.func_72838_d(e);
            }
        }
    }
}
