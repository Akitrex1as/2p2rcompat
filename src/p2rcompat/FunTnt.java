package p2rcompat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockTNT;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Fun TNT only overrides the moment its block explodes. Vanilla wires dispensers and fire to the vanilla TNT block alone,
 * so these hooks give Fun TNT the same treatment: it burns like TNT and a dispenser lights it like TNT.
 */
public final class FunTnt {
    private static final String[] IDS = {"funtnt:tnt_2", "funtnt:tnt_8", "funtnt:tnt_64", "funtnt:tnt_128", "funtnt:tnt_nuke"};

    private FunTnt() {
    }

    /** Same fire values vanilla gives TNT; without them fire never takes the block at all. */
    static void init() {
        for (String id : IDS) {
            Block block = Block.getBlockFromName(id);
            if (block instanceof BlockTNT) {
                Blocks.FIRE.setFireInfo(block, 15, 100);
            }
        }
    }

    /** Runs after every mod's setup, so it replaces Quark's block placing for these items. */
    static void loadComplete() {
        int count = 0;
        for (String id : IDS) {
            Block block = Block.getBlockFromName(id);
            if (block instanceof BlockTNT) {
                BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(Item.getItemFromBlock(block), new Dispense((BlockTNT) block));
                count++;
            }
        }
        System.out.println("[2P2Rcompat] Fun TNT: dispenser and fire behaviour set for " + count + " blocks");
    }

    /** Lights a vanilla or modded TNT block that fire has just taken. */
    public static void ignite(World world, BlockPos pos, net.minecraft.block.state.IBlockState state) {
        ((BlockTNT) state.getBlock()).explode(world, pos, state.withProperty(BlockTNT.EXPLODE, Boolean.TRUE), null);
    }

    /** Modded TNT that vanilla code ignores: anything built on BlockTNT except the vanilla block itself. */
    public static boolean isModdedTnt(Block block) {
        return block instanceof BlockTNT && block != Blocks.TNT;
    }

    private static final class Dispense extends BehaviorDefaultDispenseItem {
        private final BlockTNT block;

        Dispense(BlockTNT block) {
            this.block = block;
        }

        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            World world = source.getWorld();
            EnumFacing facing = source.getBlockState().getValue(BlockDispenser.FACING);
            BlockPos pos = source.getBlockPos().offset(facing);
            block.explode(world, pos, block.getDefaultState().withProperty(BlockTNT.EXPLODE, Boolean.TRUE), null);
            stack.shrink(1);
            return stack;
        }
    }
}
