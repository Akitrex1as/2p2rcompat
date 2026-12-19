package p2rcompat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * GalaxySpace's liquid extractor looks at one block of a flat layer under itself per cycle, in turn, so with expander
 * modules (up to 19x19) it idles for minutes over empty spots, and it never reaches lower than that one layer.
 * This pump runs instead (LiquidExtractorMixin): every cycle it takes one source block of the fluid body under the
 * machine. A "hose" goes straight down from each column of the machine's footprint through air or fluid until it meets
 * the fluid; from there the search follows connected blocks of that fluid (sources and flows) to any depth within a
 * horizontal radius. The highest source is taken first, so the surface drops layer by layer like a draining lake.
 * Footprint: 3x3, +2 radius per expander module (as the original); reach: 8 blocks, +8 per expander.
 * Cost: one search fills a list of all reachable sources, later cycles just re-check and take the next one; a new
 * search runs only when the list is used up (and, if it found nothing, not again for 15 s). A full tank costs nothing.
 */
public final class LiquidPump {
    private static final int MAX_VISIT = 16384;
    private static final int[][] SIDES = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}};

    private LiquidPump() {}

    /** Per machine: the sources found by the last search, in pumping order, and a back-off when there were none. */
    private static final class State { final ArrayDeque<BlockPos> targets = new ArrayDeque<>(); Fluid fluid; int idle; }
    private static final Map<TileEntity, State> STATES = new WeakHashMap<>();
    private static final int IDLE_CYCLES = 10;   // nothing to pump: search again after 10 cycles (15 s)

    /** @return true when a block was pumped or the machine waits on a full tank (the original code is then skipped) */
    public static boolean pump(TileEntity te, FluidTank tank) {
        World w = te.func_145831_w();
        if (w == null || w.field_72995_K || tank == null) return false;
        Fluid inTank = tank.getFluid() != null && tank.getFluidAmount() > 0 ? tank.getFluid().getFluid() : null;
        // full tank: wait without looking at the world
        if (inTank != null && tank.fill(new FluidStack(inTank, Fluid.BUCKET_VOLUME), false) < Fluid.BUCKET_VOLUME) return true;
        State st = STATES.computeIfAbsent(te, k -> new State());
        if (inTank != null && st.fluid != null && st.fluid != inTank) st.targets.clear();
        // the cached list first: each entry is checked again, the world may have changed since
        while (!st.targets.isEmpty()) {
            BlockPos p = st.targets.poll();
            if (w.func_175667_e(p) && fluidAt(w, p) == st.fluid && isSource(w, p)) { take(w, p, st.fluid, tank); return true; }
        }
        if (st.idle > 0) { st.idle--; return false; }
        search(w, te.func_174877_v(), expanders(te), inTank, st);
        if (st.targets.isEmpty()) { st.idle = IDLE_CYCLES; return false; }
        take(w, st.targets.poll(), st.fluid, tank);
        return true;
    }

    private static void take(World w, BlockPos p, Fluid f, FluidTank tank) {
        Block b = w.func_180495_p(p).func_177230_c();
        FluidStack got;
        if (b instanceof IFluidBlock) {
            got = ((IFluidBlock) b).drain(w, p, true);
        } else {
            w.func_175698_g(p);
            got = new FluidStack(f, Fluid.BUCKET_VOLUME);
        }
        if (got != null && got.amount > 0) tank.fill(new FluidStack(f, Math.min(got.amount, Fluid.BUCKET_VOLUME)), true);
    }

    /** Hoses down from the footprint, then the connected fluid body; fills st.targets highest first, then nearest. */
    private static void search(World w, BlockPos pos, int exp, Fluid want, State st) {
        int foot = 1 + 2 * exp, reach = 8 + 8 * exp;
        int px = pos.func_177958_n(), py = pos.func_177956_o(), pz = pos.func_177952_p();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        for (int dx = -foot; dx <= foot; dx++) for (int dz = -foot; dz <= foot; dz++) {
            BlockPos p = new BlockPos(px + dx, py - 1, pz + dz);
            while (p.func_177956_o() >= 0 && w.func_175667_e(p)) {
                Fluid f = fluidAt(w, p);
                if (f != null) {
                    if (want == null && !f.isGaseous()) want = f;
                    if (f == want && seen.add(p)) queue.add(p);
                    break;
                }
                if (!w.func_175623_d(p)) break;
                p = p.func_177977_b();
            }
        }
        st.fluid = want;
        if (want == null || want.isGaseous()) return;
        List<BlockPos> sources = new ArrayList<>();
        while (!queue.isEmpty() && seen.size() < MAX_VISIT) {
            BlockPos p = queue.poll();
            if (isSource(w, p)) sources.add(p);
            for (int[] s : SIDES) {
                int ny = p.func_177956_o() + s[1];
                if (ny < 0 || ny >= py) continue;
                int nx = p.func_177958_n() + s[0], nz = p.func_177952_p() + s[2];
                if (Math.abs(nx - px) > reach || Math.abs(nz - pz) > reach) continue;
                BlockPos n = new BlockPos(nx, ny, nz);
                if (seen.contains(n) || !w.func_175667_e(n)) continue;
                if (fluidAt(w, n) == want) { seen.add(n); queue.add(n); }
            }
        }
        sources.sort((a, b) -> a.func_177956_o() != b.func_177956_o() ? b.func_177956_o() - a.func_177956_o()
                : (Math.abs(a.func_177958_n() - px) + Math.abs(a.func_177952_p() - pz)) - (Math.abs(b.func_177958_n() - px) + Math.abs(b.func_177952_p() - pz)));
        st.targets.addAll(sources);
    }

    private static int expanders(TileEntity te) {
        if (!(te instanceof IInventory)) return 0;
        IInventory inv = (IInventory) te;
        int n = 0;
        for (int i = 3; i <= 6 && i < inv.func_70302_i_(); i++) {
            ItemStack s = inv.func_70301_a(i);
            if (s == null || s.func_190926_b() || s.func_77973_b().getRegistryName() == null) continue;
            if ("galaxyspace:upgrades".equals(s.func_77973_b().getRegistryName().toString()) && s.func_77960_j() == 0) n++;
        }
        return n;
    }

    private static Fluid fluidAt(World w, BlockPos p) {
        Block b = w.func_180495_p(p).func_177230_c();
        if (b instanceof IFluidBlock) return ((IFluidBlock) b).getFluid();
        if (b instanceof BlockLiquid) return FluidRegistry.lookupFluidForBlock(b);
        return null;
    }

    private static boolean isSource(World w, BlockPos p) {
        IBlockState st = w.func_180495_p(p);
        Block b = st.func_177230_c();
        if (b instanceof IFluidBlock) return ((IFluidBlock) b).canDrain(w, p);
        if (b instanceof BlockLiquid) return st.func_177229_b(BlockLiquid.field_176367_b) == 0;
        return false;
    }
}
