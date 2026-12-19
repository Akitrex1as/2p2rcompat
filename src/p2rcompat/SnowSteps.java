package p2rcompat;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import snownee.snow.ModConfig;
import snownee.snow.ModSnowBlock;
import snownee.snow.SnowTile;

/**
 * Snow on stairs and slabs (user request, 2026-12-07). Snow Real Magic for 1.12 puts snow into grass, flowers,
 * fences and walls only: the block under the snow becomes snow_layer with a tile entity holding the old block. Here it
 * also takes bottom stairs and bottom slabs (top ones already carry snow on top of them like a full block).
 *
 * <p>What that needs besides SRM's own rule (SnowStepsMixin):
 * <ul>
 * <li>light: snow_layer lets light through, a stair or a slab does not. A snowy slab roof would let the sky into the
 * room, so a snow block holding something blocks light like the block it holds, and takes its brightness from its
 * neighbours like stairs do. SRM's melting near torches looks at the neighbours too;</li>
 * <li>stairs next to snowy stairs still join into corners (StairsUnderSnowMixin);</li>
 * <li>the snow is drawn on the steps instead of at the bottom of the block (SnowStepsRender).</li>
 * </ul>
 */
public final class SnowSteps {

    /** The block SRM is putting under snow right now: its tile entity is not filled yet while the block is set. */
    private static final ThreadLocal<Object[]> PENDING = new ThreadLocal<>();

    private SnowSteps() {
    }

    /** A bottom stair or a bottom single slab, without a tile entity of its own. */
    public static boolean isStep(IBlockState state) {
        Block block = state.getBlock();
        try {
            if (block instanceof BlockStairs) {
                return !block.hasTileEntity(state) && state.getPropertyKeys().contains(BlockStairs.HALF)
                        && state.getValue(BlockStairs.HALF) == BlockStairs.EnumHalf.BOTTOM;
            }
            if (block instanceof BlockSlab) {
                return !block.hasTileEntity(state) && !((BlockSlab) block).isDouble()
                        && state.getPropertyKeys().contains(BlockSlab.HALF)
                        && state.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.BOTTOM;
            }
        } catch (RuntimeException e) {
            return false;
        }
        return false;
    }

    /** SRM's snow that holds another block. */
    public static boolean holds(IBlockState state) {
        return state.getBlock() instanceof ModSnowBlock && state.getPropertyKeys().contains(ModSnowBlock.TILE)
                && state.getValue(ModSnowBlock.TILE);
    }

    /** The block under the snow at pos, or null when not known (yet). Never creates a tile entity. */
    public static IBlockState contained(IBlockAccess world, BlockPos pos) {
        Object[] pending = PENDING.get();
        if (pending != null && pos.equals(pending[0])) {
            return (IBlockState) pending[1];
        }
        TileEntity tile;
        if (world instanceof World) {
            Chunk chunk = ((World) world).getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
            tile = chunk == null ? null : chunk.getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK);
        } else if (world instanceof ChunkCache) {
            tile = ((ChunkCache) world).getTileEntity(pos, Chunk.EnumCreateEntityType.CHECK);
        } else {
            tile = world.getTileEntity(pos);
        }
        if (tile instanceof SnowTile) {
            IBlockState state = ((SnowTile) tile).getState();
            return state == null || state.getBlock() == Blocks.AIR ? null : state;
        }
        return null;
    }

    /** SRM's placeLayersOn starts: the block at pos is what goes under the snow. */
    public static void placing(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        PENDING.set(state.getBlock() instanceof ModSnowBlock || !ModSnowBlock.canContainState(state) ? null
                : new Object[] {pos.toImmutable(), state});
    }

    public static void placed() {
        PENDING.remove();
    }

    /** Light opacity of SRM's snow: the held block's, opaque while the client has not got the tile entity yet. */
    public static int opacity(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (!holds(state) || world == null || pos == null) {
            return state.getLightOpacity();
        }
        IBlockState inside = contained(world, pos);
        return inside == null ? 255 : inside.getLightOpacity(world, pos);
    }

    /** SRM melts snow when the block light at it is above 11; inside a block that stops light, ask the neighbours. */
    public static int meltLight(World world, EnumSkyBlock type, BlockPos pos) {
        int light = world.getLightFor(type, pos);
        if (holds(world.getBlockState(pos))) {
            for (EnumFacing f : EnumFacing.values()) {
                light = Math.max(light, world.getLightFor(type, pos.offset(f)) - 1);
            }
        }
        return light;
    }

    /** For the stairs' corner check: a neighbour under snow counts as the block it holds. */
    public static IBlockState unwrap(IBlockAccess world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (holds(state)) {
            IBlockState inside = contained(world, pos);
            if (inside != null) {
                return inside;
            }
        }
        return state;
    }

    /** The client got the held block: light again if it lets light through (it was taken as opaque meanwhile). */
    public static void received(World world, BlockPos pos, IBlockState inside) {
        if (world != null && pos != null && inside != null && inside.getBlock() != Blocks.AIR
                && inside.getLightOpacity(world, pos) < 255) {
            world.checkLight(pos);
        }
    }
    private static final EnumFacing[] AROUND = {EnumFacing.NORTH, EnumFacing.EAST, EnumFacing.SOUTH, EnumFacing.WEST};

    /**
     * Snow lying in the cold slowly covers the plants next to it (user request, 2026-12-07). SRM only fills them while
     * it snows, so grass that grew or was planted after the snow stood in a bare hole until the next snowfall. From a
     * random tick of the snow, one in four: a plant on one side, under the open sky, where it is cold enough to snow and
     * no lamp would melt it.
     *
     * <p>While it snows, the snow also drifts into pits next to it (drift).
     */
    public static void spread(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.getBlockState(pos) != state) {
            return;
        }
        BlockPos side = pos.offset(AROUND[random.nextInt(4)]);
        if (!world.isBlockLoaded(side)) {
            return;
        }
        if (world.isRaining() && drift(world, side)) {
            return;
        }
        if (!ModConfig.placeSnowInBlock || random.nextInt(4) != 0) {
            return;
        }
        IBlockState plant = world.getBlockState(side);
        if (!(plant.getBlock() instanceof BlockBush) || !ModSnowBlock.canContainState(plant) || !snowy(world, side)) {
            return;
        }
        ModSnowBlock.placeLayersOn(world, side, 1, false, false, 2);
    }

    /**
     * Snow drifting into a pit (user request, 2026-12-07): vanilla snowfall puts one layer at the bottom of a hole dug
     * in the snow, SRM's snow then grows a layer in many minutes and never spills over from the sides, so a dug hole
     * stayed open. While it snows, snow next to a pit adds a layer at its bottom, until the pit is full. A pit is a
     * column of air beside the snow, at most 16 deep, with blocks on at least three sides at its bottom: holes and the
     * ends of narrow trenches fill, the foot of a slope or a cliff does not.
     */
    private static boolean drift(World world, BlockPos side) {
        if (!world.isAirBlock(side) || !snowy(world, side)) {
            return false;
        }
        BlockPos floor = side.down();
        for (int i = 0; i < 16 && world.isAirBlock(floor); i++) {
            floor = floor.down();
        }
        IBlockState under = world.getBlockState(floor);
        if (under.getBlock().isAir(under, world, floor)) {
            return false;
        }
        BlockPos target = under.getBlock() == Blocks.SNOW_LAYER
                && under.getValue(BlockSnow.LAYERS) < 8 ? floor : floor.up();
        if (target.getY() >= side.getY() || !snowy(world, target)) {
            return false;
        }
        int walls = 0;
        for (EnumFacing f : AROUND) {
            if (!world.isAirBlock(target.offset(f))) {
                walls++;
            }
        }
        return walls >= 3 && ModSnowBlock.placeLayersOn(world, target, 1, false, false, 2);
    }

    /** Snow lies here: cold enough to snow, open to the sky, no lamp near. */
    private static boolean snowy(World world, BlockPos pos) {
        return world.getBiome(pos).getTemperature(pos) < 0.15F && world.canSeeSky(pos)
                && world.getLightFor(EnumSkyBlock.BLOCK, pos) < 10;
    }

    /**
     * Vanilla snowfall puts a snow layer on top of a block only (WorldServerSnowfallMixin). The top of a bottom stair
     * or slab is not a full face, so the snow never started on a roof of stairs. Where snowfall found no place, a step
     * just under it takes the snow, as SRM's snow in a block.
     */
    public static void snowfall(World world, BlockPos pos) {
        if (!ModConfig.placeSnowInBlock) {
            return;
        }
        BlockPos below = pos.down();
        if (!world.isBlockLoaded(below) || !isStep(world.getBlockState(below)) || !snowy(world, below)) {
            return;
        }
        ModSnowBlock.placeLayersOn(world, below, 1, false, false, 3);
    }
}
