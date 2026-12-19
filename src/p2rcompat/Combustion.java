package p2rcompat;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.IFluidBlock;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Burning gases and liquids.
 * <ul>
 * <li>Gases (natural gas, ethane, helium-hydrogen) and Galacticraft fuel explode; the blast lights the gas around it,
 * so a whole cloud goes off in waves.</li>
 * <li>Oil and liquid ethane-methane carry fire over their surface and slowly burn away.</li>
 * <li>Lit by fire, lava, magma, torches, explosions, flint and steel and fire charges, only where there is oxygen
 * (Galacticraft: an atmosphere that allows combustion, or a sealed oxygen area).</li>
 * </ul>
 */
public final class Combustion {
    private static final Map<Block, Float> GASES = new IdentityHashMap<>();
    private static final Set<Block> LIQUIDS = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    /** Explosions started per world per tick; the rest of a cloud waits for the next ticks. */
    private static final int EXPLOSIONS_PER_TICK = 6;
    private static final int MAX_QUEUED = 2048;
    /** How far around an explosion gas is lit and liquid set on fire. */
    private static final int MAX_REACH = 10;

    private static final Map<World, ArrayDeque<BlockPos>> QUEUE = new WeakHashMap<>();
    private static final Map<World, Set<BlockPos>> QUEUED = new WeakHashMap<>();
    /** Ticks a fire on a liquid waits before lighting the neighbouring surface (base + random extra). */
    private static final Map<Block, int[]> SPREAD_DELAY = new IdentityHashMap<>();
    private static final int MAX_SPREADING = 4096;
    private static final Map<World, ArrayDeque<long[]>> SPREAD = new WeakHashMap<>();
    private static final Map<World, Set<BlockPos>> SPREADING = new WeakHashMap<>();
    private static final Map<World, long[]> CLOCK = new WeakHashMap<>();

    private static Method burnt;
    private static boolean burntLookedUp;
    private static Method noCombustion;
    private static Method sealedOxygen;
    private static boolean oxygenLookedUp;

    /** After every mod registered its fluids. */
    static void loadComplete() {
        gas("naturegas", 5.0F);
        gas("ethane", 4.0F);
        gas("heliumhydrogen", 3.0F);
        gas("methane", 4.0F);
        gas("fuel", 6.0F);
        gas("fuelgc", 6.0F);
        // encouragement: how eagerly fire spreads over it; flammability: how fast the liquid burns away
        // and the delay before fire on it jumps to the next surface block: oil slowly, ethane-methane fast
        liquid("oil", 30, 8, 20, 30);
        liquid("oilgc", 30, 8, 20, 30);
        liquid("liquidethanemethane", 60, 25, 4, 8);
        liquid("liquidmethane", 60, 25, 4, 8);
        StringBuilder names = new StringBuilder();
        for (Block block : GASES.keySet()) {
            names.append(' ').append(block.getRegistryName());
        }
        names.append(" |");
        for (Block block : LIQUIDS) {
            names.append(' ').append(block.getRegistryName());
        }
        System.out.println("[2P2Rcompat] Combustion: explosive / burning:" + names);
    }

    /** Every block of the named fluid: the fluid's own block and any fluid block registered for it. */
    private static Set<Block> fluidBlocks(String name) {
        Set<Block> blocks = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        Fluid fluid = FluidRegistry.getFluid(name);
        if (fluid != null && fluid.getBlock() != null) {
            blocks.add(fluid.getBlock());
        }
        for (Block block : ForgeRegistries.BLOCKS.getValuesCollection()) {
            if (block instanceof IFluidBlock) {
                Fluid own = ((IFluidBlock) block).getFluid();
                if (own != null && name.equals(own.getName())) {
                    blocks.add(block);
                }
            }
        }
        return blocks;
    }

    private static void gas(String name, float power) {
        for (Block block : fluidBlocks(name)) {
            if (!LIQUIDS.contains(block)) {
                GASES.put(block, power);
            }
        }
    }

    private static void liquid(String name, int encouragement, int flammability, int delay, int extraDelay) {
        for (Block block : fluidBlocks(name)) {
            if (!GASES.containsKey(block)) {
                LIQUIDS.add(block);
                SPREAD_DELAY.put(block, new int[] {delay, extraDelay});
                keepFire(block);
                Blocks.field_150480_ab.func_180686_a(block, encouragement, flammability);
            }
        }
    }

    /**
     * Forge fluids flow into fire as into air. On a slope the burning liquid washed away the fire that had just jumped
     * to the next level, so fire stayed on the level it started on. The liquid now treats fire as a wall.
     */
    @SuppressWarnings("unchecked")
    private static void keepFire(Block block) {
        for (Class<?> c = block.getClass(); c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field field = c.getDeclaredField("displacements");
                field.setAccessible(true);
                ((Map<Block, Boolean>) field.get(block)).put(Blocks.field_150480_ab, Boolean.FALSE);
                return;
            } catch (NoSuchFieldException e) {
                // keep looking in the superclass
            } catch (ReflectiveOperationException | RuntimeException e) {
                System.out.println("[2P2Rcompat] Combustion: cannot stop " + block.getRegistryName() + " flowing into fire: " + e);
                return;
            }
        }
    }

    /**
     * What fire sees when it tries to burn the block at pos. Flowing (non-source) burning liquid shows as air: it is
     * refilled from its source at once, so burning it only made the fire and the liquid take turns forever. Fire burns
     * the source blocks; the flowing liquid dries up by itself when they are gone.
     */
    public static IBlockState asFuel(World world, BlockPos pos, IBlockState state) {
        Block block = state.func_177230_c();
        if (LIQUIDS.contains(block) && block instanceof IFluidBlock && !((IFluidBlock) block).canDrain(world, pos)) {
            return Blocks.field_150350_a.func_176223_P();
        }
        return state;
    }

    private static boolean flammable(Block block) {
        return GASES.containsKey(block) || LIQUIDS.contains(block);
    }

    /** Open flame or heat: fire, lava, magma, torches (not redstone torches or burnt-out ones). */
    private static boolean ignites(IBlockState state) {
        Material material = state.func_185904_a();
        if (material == Material.field_151581_o || material == Material.field_151587_i) {
            return true;
        }
        Block block = state.func_177230_c();
        if (block == Blocks.field_189877_df || block == Blocks.field_150478_aa) {
            return true;
        }
        ResourceLocation id = block.getRegistryName();
        if (id == null) {
            return false;
        }
        String path = id.func_110623_a();
        return path.contains("torch") && !path.contains("redstone") && !path.contains("unlit") && !path.contains("burnt");
    }

    /** Galacticraft's own rule for torches: an atmosphere that burns, or a sealed oxygen area. */
    private static boolean hasOxygen(World world, BlockPos pos) {
        if (!oxygenLookedUp) {
            oxygenLookedUp = true;
            try {
                Class<?> util = Class.forName("micdoodle8.mods.galacticraft.core.util.OxygenUtil");
                noCombustion = util.getMethod("noAtmosphericCombustion", World.class);
                sealedOxygen = util.getMethod("checkTorchHasOxygen", World.class, BlockPos.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                System.out.println("[2P2Rcompat] Combustion: Galacticraft oxygen check unavailable, burning everywhere");
            }
        }
        if (noCombustion == null) {
            return true;
        }
        try {
            return !(Boolean) noCombustion.invoke(null, world) || (Boolean) sealedOxygen.invoke(null, world, pos);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    /**
     * AdPother's emissions for a block that burned (its Fuels configs: carbon dioxide, sulfur...). Fire calls this
     * itself for liquids; gas goes up in an explosion instead, so it is called here.
     */
    private static void pollute(World world, BlockPos pos, IBlockState state) {
        if (!burntLookedUp) {
            burntLookedUp = true;
            try {
                burnt = Class.forName("com.endertech.minecraft.mods.adpother.pollution.WorldData$BlockCaughtFire")
                        .getMethod("onBlockBurnt", World.class, BlockPos.class, IBlockState.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                System.out.println("[2P2Rcompat] Combustion: AdPother not found, burning gas leaves no pollution");
            }
        }
        if (burnt != null) {
            try {
                burnt.invoke(null, world, pos, state);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // pollution is a side effect; never stop the explosion for it
            }
        }
    }

    /** Lights the fluid block at pos: gas and fuel explode (next ticks), liquids catch fire on their surface. */
    private static void ignite(World world, BlockPos pos, Block block) {
        if (!hasOxygen(world, pos)) {
            return;
        }
        if (GASES.containsKey(block)) {
            enqueue(world, pos);
        } else if (LIQUIDS.contains(block)) {
            setFireOn(world, pos);
        }
    }

    private static void setFireOn(World world, BlockPos pos) {
        BlockPos up = pos.func_177984_a();
        if (world.func_175623_d(up)) {
            world.func_175656_a(up, Blocks.field_150480_ab.func_176223_P());
            return;
        }
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos side = pos.func_177972_a(facing);
            if (facing != EnumFacing.DOWN && world.func_175623_d(side)) {
                world.func_175656_a(side, Blocks.field_150480_ab.func_176223_P());
                return;
            }
        }
    }

    private static void enqueue(World world, BlockPos pos) {
        Set<BlockPos> queued = QUEUED.computeIfAbsent(world, w -> new HashSet<>());
        if (queued.size() < MAX_QUEUED && queued.add(pos)) {
            QUEUE.computeIfAbsent(world, w -> new ArrayDeque<>()).add(pos);
        }
    }

    private static boolean isFire(IBlockState state) {
        return state.func_185904_a() == Material.field_151581_o;
    }

    /**
     * A block changed: a flame appeared next to gas or a liquid, or gas or a liquid flowed next to a flame. Fire next
     * to a liquid is left to vanilla fire spread (the liquid's fire values), so a lake burns over time, not at once.
     */
    @SubscribeEvent
    public void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
        World world = event.getWorld();
        if (world.field_72995_K || GASES.isEmpty() && LIQUIDS.isEmpty()) {
            return;
        }
        BlockPos pos = event.getPos();
        IBlockState state = event.getState();
        Block block = state.func_177230_c();
        boolean gas = GASES.containsKey(block);
        if (gas || LIQUIDS.contains(block)) {
            for (EnumFacing facing : EnumFacing.values()) {
                IBlockState near = world.func_180495_p(pos.func_177972_a(facing));
                if (ignites(near) && (gas || !isFire(near))) {
                    ignite(world, pos, block);
                    return;
                }
            }
        } else if (ignites(state)) {
            boolean fire = isFire(state);
            if (fire) {
                scheduleSpread(world, pos);
            }
            for (EnumFacing facing : EnumFacing.values()) {
                BlockPos side = pos.func_177972_a(facing);
                Block near = world.func_180495_p(side).func_177230_c();
                if (GASES.containsKey(near) || !fire && LIQUIDS.contains(near)) {
                    ignite(world, side, near);
                }
            }
        }
    }

    /** Any explosion lights the gas and liquids around it; gas inside the blast is used up by it. */
    @SubscribeEvent
    public void onDetonate(ExplosionEvent.Detonate event) {
        World world = event.getWorld();
        if (world.field_72995_K || GASES.isEmpty() && LIQUIDS.isEmpty()) {
            return;
        }
        Vec3d c = event.getExplosion().getPosition();
        double reach = 0;
        for (BlockPos p : event.getAffectedBlocks()) {
            double dx = p.func_177958_n() + 0.5 - c.field_72450_a;
            double dy = p.func_177956_o() + 0.5 - c.field_72448_b;
            double dz = p.func_177952_p() + 0.5 - c.field_72449_c;
            reach = Math.max(reach, dx * dx + dy * dy + dz * dz);
        }
        int r = (int) Math.min(MAX_REACH, Math.max(2, Math.ceil(Math.sqrt(reach) + 1.5)));
        int cx = (int) Math.floor(c.field_72450_a), cy = (int) Math.floor(c.field_72448_b), cz = (int) Math.floor(c.field_72449_c);
        if (!hasOxygen(world, new BlockPos(cx, cy, cz))) {
            return;
        }
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x * x + y * y + z * z > r * r) {
                        continue;
                    }
                    BlockPos p = new BlockPos(cx + x, cy + y, cz + z);
                    Block block = world.func_180495_p(p).func_177230_c();
                    if (GASES.containsKey(block)) {
                        enqueue(world, p);
                    } else if (LIQUIDS.contains(block) && world.func_175623_d(p.func_177984_a())) {
                        world.func_175656_a(p.func_177984_a(), Blocks.field_150480_ab.func_176223_P());
                    }
                }
            }
        }
    }

    /** Fire standing on a burning liquid: in a moment it lights the surface next to it. */
    private static void scheduleSpread(World world, BlockPos pos) {
        Block below = world.func_180495_p(pos.func_177972_a(EnumFacing.DOWN)).func_177230_c();
        int[] delay = SPREAD_DELAY.get(below);
        if (delay == null) {
            return;
        }
        Set<BlockPos> spreading = SPREADING.computeIfAbsent(world, w -> new HashSet<>());
        if (spreading.size() >= MAX_SPREADING || !spreading.add(pos)) {
            return;
        }
        long now = CLOCK.computeIfAbsent(world, w -> new long[1])[0];
        long due = now + delay[0] + world.field_73012_v.nextInt(delay[1] + 1);
        SPREAD.computeIfAbsent(world, w -> new ArrayDeque<>()).add(new long[] {due, pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()});
    }

    /** The fire at pos (if still burning) lights the liquid surface around it: same level, one up and one down. */
    private static void spread(World world, BlockPos pos) {
        if (!isFire(world.func_180495_p(pos)) || !hasOxygen(world, pos)) {
            return;
        }
        for (EnumFacing facing : EnumFacing.values()) {
            if (facing == EnumFacing.UP || facing == EnumFacing.DOWN) {
                continue;
            }
            BlockPos side = pos.func_177972_a(facing);
            BlockPos[] surfaces = {side.func_177972_a(EnumFacing.DOWN), side, side.func_177972_a(EnumFacing.DOWN).func_177972_a(EnumFacing.DOWN)};
            for (BlockPos liquid : surfaces) {
                BlockPos above = liquid.func_177984_a();
                if (LIQUIDS.contains(world.func_180495_p(liquid).func_177230_c()) && world.func_175623_d(above)) {
                    if (world.field_73012_v.nextInt(4) != 0) {
                        world.func_175656_a(above, Blocks.field_150480_ab.func_176223_P());
                    }
                    break;
                }
            }
        }
    }

    /** Sets off queued gas a few blocks per tick, so a large cloud burns as a wave instead of one lag spike. */
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.field_72995_K) {
            return;
        }
        World world = event.world;
        long now = ++CLOCK.computeIfAbsent(world, w -> new long[1])[0];
        ArrayDeque<long[]> spread = SPREAD.get(world);
        if (spread != null && !spread.isEmpty()) {
            Set<BlockPos> spreading = SPREADING.get(world);
            int n = spread.size();
            while (n-- > 0) {
                long[] e = spread.poll();
                if (e[0] > now) {
                    spread.add(e);
                    continue;
                }
                BlockPos pos = new BlockPos((int) e[1], (int) e[2], (int) e[3]);
                spreading.remove(pos);
                spread(world, pos);
            }
        }
        ArrayDeque<BlockPos> queue = QUEUE.get(world);
        if (queue == null || queue.isEmpty()) {
            return;
        }
        Set<BlockPos> queued = QUEUED.get(world);
        int started = 0;
        int batch = queue.size();
        while (started < EXPLOSIONS_PER_TICK && batch-- > 0 && !queue.isEmpty()) {
            BlockPos pos = queue.poll();
            queued.remove(pos);
            Float power = GASES.get(world.func_180495_p(pos).func_177230_c());
            if (power == null || !hasOxygen(world, pos)) {
                continue;
            }
            IBlockState gas = world.func_180495_p(pos);
            world.func_175698_g(pos);
            world.func_72885_a(null, pos.func_177958_n() + 0.5, pos.func_177956_o() + 0.5, pos.func_177952_p() + 0.5, power, true, true);
            // after the blast, or it would blow the fresh smoke away at once
            pollute(world, pos, gas);
            started++;
        }
    }

    /** Flint and steel or a fire charge aimed at a gas or liquid surface lights it (fluids are not clickable blocks). */
    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        lighter(event);
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        lighter(event);
    }

    private static void lighter(PlayerInteractEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.func_77973_b();
        boolean flint = item == Items.field_151033_d;
        if (!flint && item != Items.field_151059_bz || GASES.isEmpty() && LIQUIDS.isEmpty()) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        World world = event.getWorld();
        Vec3d eye = player.func_174824_e(1.0F);
        RayTraceResult hit = world.func_72901_a(eye, eye.func_178787_e(player.func_70676_i(1.0F).func_186678_a(5.0)), true);
        if (hit == null || hit.field_72313_a != RayTraceResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = hit.func_178782_a();
        Block block = world.func_180495_p(pos).func_177230_c();
        if (!flammable(block)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
        if (world.field_72995_K) {
            return;
        }
        world.func_184133_a(null, pos, flint ? SoundEvents.field_187649_bu : SoundEvents.field_187616_bj, SoundCategory.BLOCKS,
                1.0F, world.field_73012_v.nextFloat() * 0.4F + 0.8F);
        if (flint) {
            stack.func_77972_a(1, player);
        } else if (!player.field_71075_bZ.field_75098_d) {
            stack.func_190918_g(1);
        }
        ignite(world, pos, block);
    }

    private Combustion() {
    }

    static Combustion handler() {
        return new Combustion();
    }
}
