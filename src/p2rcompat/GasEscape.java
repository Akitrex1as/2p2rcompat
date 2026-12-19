package p2rcompat;

import java.util.IdentityHashMap;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;

/**
 * On worlds without an atmosphere (Galacticraft's hasNoAtmosphere: the Moon, Mercury, asteroids, ...) nothing holds a
 * gas down, so a gas block that rises into the open is lost to space. Gas still stays in caves, pockets and under any
 * roof, glass included: only a block with nothing but air (or more gas) above it up to the top of the world escapes.
 *
 * <p>The same goes for AdPother's smoke (carbon and sulfur clouds), which otherwise rises to its cloud height and
 * stays there. Its dust is not a gas: in a vacuum it has nothing to float in, so it is gone on its next tick anywhere
 * outside breathable air (a sealed, oxygen-filled base keeps it, as on Earth). User request, 2026-12-07.
 */
public final class GasEscape {

    private static final String EMISSION = "com.endertech.minecraft.mods.adpother.blocks.GasEmission";
    private static final String DUST = "com.endertech.minecraft.mods.adpother.blocks.Dust";
    /** Per AdPother block class: 0 not smoke, 1 smoke (carbon, sulfur, ...), 2 dust. */
    private static final Map<Class<?>, Integer> KIND = new IdentityHashMap<>();

    private GasEscape() {
    }

    /** Called from the gas block's scheduled tick; true when the block was removed and the tick should stop. */
    public static boolean escape(World world, BlockPos pos, IBlockState state) {
        if (world.field_72995_K || !airless(world) || !isGas(state.func_177230_c()) || !openToSpace(world, pos)) {
            return false;
        }
        world.func_175698_g(pos);
        return true;
    }

    /** Called from AdPother's pollutant ticks (scheduled and random); true when the block was removed. */
    public static boolean escapePollutant(Block block, World world, BlockPos pos) {
        if (world.field_72995_K) {
            return false;
        }
        int kind = kind(block);
        if (kind == 0 || !airless(world)) {
            return false;
        }
        if (kind == 2) {
            int x = pos.func_177958_n(), y = pos.func_177956_o(), z = pos.func_177952_p();
            if (OxygenUtil.isAABBInBreathableAirBlock(world, new AxisAlignedBB(x, y, z, x + 1, y + 1, z + 1))) {
                return false;
            }
        } else if (!openToSpace(world, pos)) {
            return false;
        }
        world.func_175698_g(pos);
        return true;
    }

    private static boolean airless(World world) {
        return world.field_73011_w instanceof IGalacticraftWorldProvider
                && ((IGalacticraftWorldProvider) world.field_73011_w).hasNoAtmosphere();
    }

    /** Nothing but air or more gas above, up to the top of the world. */
    private static boolean openToSpace(World world, BlockPos pos) {
        if (!world.func_175678_i(pos)) {
            return false;
        }
        // nothing but air above the chunk's highest filled 16-block section: no need to look further up
        int top = Math.min(world.func_72800_K(), world.func_175726_f(pos).func_76625_h() + 16);
        for (BlockPos p = pos.func_177984_a(); p.func_177956_o() < top; p = p.func_177984_a()) {
            if (!world.func_175623_d(p) && !isGas(world.func_180495_p(p).func_177230_c())) {
                return false;
            }
        }
        return true;
    }

    private static boolean isGas(Block block) {
        if (kind(block) != 0) {
            return true;
        }
        if (!(block instanceof IFluidBlock)) {
            return false;
        }
        Fluid fluid = ((IFluidBlock) block).getFluid();
        return fluid != null && fluid.isGaseous();
    }

    private static int kind(Block block) {
        Class<?> cls = block.getClass();
        Integer known = KIND.get(cls);
        if (known == null) {
            int k = 0;
            for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
                String name = c.getName();
                if (DUST.equals(name)) {
                    k = 2;
                    break;
                }
                if (EMISSION.equals(name)) {
                    k = 1;
                    break;
                }
            }
            synchronized (KIND) {
                KIND.put(cls, k);
            }
            known = k;
        }
        return known;
    }
}
