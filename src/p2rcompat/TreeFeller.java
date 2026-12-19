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
        if (player == null || world == null || world.isRemote || player instanceof FakePlayer) return;
        IBlockState state = event.getState();
        Block block = state.getBlock();
        BlockPos origin = event.getPos();
        // Leaf decay asks canSustainLeaves, so every log that keeps leaves alive answers true, modded ones included
        boolean isLog = block instanceof BlockLog || block.canSustainLeaves(state, world, origin) || block.isWood(world, origin);
        if (DEBUG) LOG.info("TreeFeller: {} broke {} (log {}, sneaking {})", player.getName(), block.getRegistryName(), isLog, player.isSneaking());
        if (!isLog) return;
        if (!player.isSneaking()) return;                         // normal break without sneaking
        ItemStack held = player.getHeldItemMainhand();
        if (player.capabilities.isCreativeMode || !isAxe(held)) {
            LOG.info("TreeFeller: {} sneak-broke {} with {} (tools {}), creative {}: not felling", player.getName(),
                    block.getRegistryName(), held.getItem().getRegistryName(),
                    held.isEmpty() ? "-" : held.getItem().getToolClasses(held), player.capabilities.isCreativeMode);
            return;
        }
        for (Job j : jobs) if (j.player == player) return;          // one tree at a time per player
        ArrayDeque<BlockPos> logs = findTree(world, origin, block);
        if (logs != null && !logs.isEmpty()) jobs.add(new Job(player, world, block, origin, logs));
        LOG.info("TreeFeller: {} cut {} at {}: {}", player.getName(), block.getRegistryName(), origin,
                logs == null ? "not a natural tree (" + lastReason + ")" : logs.size() + " more logs");
    }

    static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("2P2Rcompat");
    static String lastReason = "";
    static final boolean DEBUG = false;
    public TreeFeller() { LOG.info("TreeFeller: ready (sneak + axe fells a tree, up to {} logs)", MAX_LOGS); }

    static boolean isAxe(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.getItem() instanceof ItemAxe || stack.getItem().getToolClasses(stack).contains("axe");
    }

    /** logs of the tree in breadth-first order (nearest to the cut first), without the cut log; null if not a tree */
    static ArrayDeque<BlockPos> findTree(World world, BlockPos origin, Block block) {
        ArrayDeque<BlockPos> open = new ArrayDeque<>(), found = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>(), leaves = new HashSet<>();
        open.add(origin); seen.add(origin);
        int ox = origin.getX(), oy = origin.getY(), oz = origin.getZ();
        while (!open.isEmpty()) {
            BlockPos p = open.poll();
            if (p != origin) found.add(p);
            if (found.size() > MAX_LOGS) { lastReason = "over " + MAX_LOGS + " logs"; return null; }   // a build
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                BlockPos q = p.add(dx, dy, dz);
                int qy = q.getY();
                if (qy < oy || qy - oy > MAX_HEIGHT || Math.abs(q.getX() - ox) > MAX_RADIUS
                        || Math.abs(q.getZ() - oz) > MAX_RADIUS || seen.contains(q)) continue;
                IBlockState s = world.getBlockState(q);
                if (s.getBlock() == block) { seen.add(q); open.add(q); }
                else if (leaves.size() < MIN_LEAVES && isNaturalLeaves(world, q, s)) leaves.add(q);
            }
        }
        lastReason = found.size() + " logs, natural leaves " + leaves.size() + "/" + MIN_LEAVES;
        return leaves.size() >= MIN_LEAVES ? found : null;
    }

    static boolean isNaturalLeaves(World world, BlockPos pos, IBlockState s) {
        if (!s.getBlock().isLeaves(s, world, pos)) return false;
        if (s.getBlock() instanceof BlockLeaves && s.getPropertyKeys().contains(BlockLeaves.DECAYABLE))
            return s.getValue(BlockLeaves.DECAYABLE);    // placed by a player: not decayable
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
        ItemStack axe = player.getHeldItemMainhand();
        if (player.isDead || !isAxe(axe)) return false;
        BlockPos pos = job.logs.poll();
        IBlockState state = job.world.getBlockState(pos);
        if (state.getBlock() != job.block) return true;          // already gone
        NonNullList<ItemStack> drops = NonNullList.create();
        job.block.getDrops(drops, job.world, pos, state, 0);
        job.world.destroyBlock(pos, false);                          // particles and sound, no loose items
        for (ItemStack d : drops) merge(job.loot, d);
        player.addExhaustion(EXHAUSTION);
        axe.damageItem(1, player);
        return !axe.isEmpty();
    }

    private static void merge(List<ItemStack> loot, ItemStack d) {
        if (d.isEmpty()) return;
        for (ItemStack l : loot) {
            if (ItemStack.areItemsEqual(l, d) && ItemStack.areItemStackTagsEqual(l, d)) {
                int move = Math.min(d.getCount(), l.getMaxStackSize() - l.getCount());
                l.grow(move); d.shrink(move);
                if (d.isEmpty()) return;
            }
        }
        loot.add(d);
    }

    private static void finish(Job job) {
        boolean online = !job.player.isDead;
        for (ItemStack s : job.loot) {
            if (online) job.player.inventory.addItemStackToInventory(s);
            if (!s.isEmpty()) {
                EntityItem e = new EntityItem(job.world, job.stump.getX() + 0.5, job.stump.getY() + 0.5,
                        job.stump.getZ() + 0.5, s);
                e.setDefaultPickupDelay();
                job.world.spawnEntity(e);
            }
        }
    }
}
