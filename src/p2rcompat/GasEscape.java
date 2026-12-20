package p2rcompat;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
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
 *
 * <p>Titan has air, so its smoke stays, but AdPother stops it at height 127 in every biome, halfway up Titan's hills.
 * There it rises to just under the clouds instead ({@link #smokeFacing}).
 */
public final class GasEscape {

    private static final String EMISSION = "com.endertech.minecraft.mods.adpother.blocks.GasEmission";
    private static final String DUST = "com.endertech.minecraft.mods.adpother.blocks.Dust";
    /** Per AdPother block class: 0 not smoke, 1 smoke (carbon, sulfur, ...), 2 dust. */
    private static final Map<Class<?>, Integer> KIND = new IdentityHashMap<>();

    private static final String TITAN = "moon.titan";
    /** Titan's clouds are at 180. */
    private static final int TITAN_SMOKE_HEIGHT = 175;
    /** AdPother counts smoke this far above and below its height as pollution of the air (cloudHeight in its config). */
    private static final int SMOKE_LAYER = 16;

    private GasEscape() {
    }

    /** Whether this block is smoke that rises higher than AdPother's config says. */
    public static boolean risesHigher(Block block, World world) {
        return kind(block) == 1 && TITAN.equals(world.provider.getDimensionType().getName());
    }

    /** Where smoke on Titan moves next; empty when it is at its height. */
    public static Optional<EnumFacing> smokeFacing(BlockPos pos) {
        if (pos.getY() == TITAN_SMOKE_HEIGHT) {
            return Optional.empty();
        }
        return Optional.of(pos.getY() < TITAN_SMOKE_HEIGHT ? EnumFacing.UP : EnumFacing.DOWN);
    }

    public static boolean inSmokeLayer(BlockPos pos) {
        return Math.abs(pos.getY() - TITAN_SMOKE_HEIGHT) <= SMOKE_LAYER;
    }

    /** Smoke that came to rest at the old height gets no more scheduled ticks by itself. */
    public static void wakeSmoke(Block block, World world, BlockPos pos) {
        if (!world.isRemote && risesHigher(block, world) && smokeFacing(pos).isPresent()
                && !world.isUpdateScheduled(pos, block)) {
            world.scheduleUpdate(pos, block, 20);
        }
    }

    /** Called from the gas block's scheduled tick; true when the block was removed and the tick should stop. */
    public static boolean escape(World world, BlockPos pos, IBlockState state) {
        if (world.isRemote || !airless(world) || !isGas(state.getBlock()) || !openToSpace(world, pos)) {
            return false;
        }
        world.setBlockToAir(pos);
        return true;
    }

    /** Called from AdPother's pollutant ticks (scheduled and random); true when the block was removed. */
    public static boolean escapePollutant(Block block, World world, BlockPos pos) {
        if (world.isRemote) {
            return false;
        }
        int kind = kind(block);
        if (kind == 0 || !airless(world)) {
            return false;
        }
        if (kind == 2) {
            int x = pos.getX(), y = pos.getY(), z = pos.getZ();
            if (OxygenUtil.isAABBInBreathableAirBlock(world, new AxisAlignedBB(x, y, z, x + 1, y + 1, z + 1))) {
                return false;
            }
        } else if (!openToSpace(world, pos)) {
            return false;
        }
        world.setBlockToAir(pos);
        return true;
    }

    private static boolean airless(World world) {
        return world.provider instanceof IGalacticraftWorldProvider
                && ((IGalacticraftWorldProvider) world.provider).hasNoAtmosphere();
    }

    /** Nothing but air or more gas above, up to the top of the world. */
    private static boolean openToSpace(World world, BlockPos pos) {
        if (!world.canSeeSky(pos)) {
            return false;
        }
        // nothing but air above the chunk's highest filled 16-block section: no need to look further up
        int top = Math.min(world.getHeight(), world.getChunk(pos).getTopFilledSegment() + 16);
        for (BlockPos p = pos.up(); p.getY() < top; p = p.up()) {
            if (!world.isAirBlock(p) && !isGas(world.getBlockState(p).getBlock())) {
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
