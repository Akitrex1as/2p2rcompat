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
            Block block = Block.func_149684_b(id);
            if (block instanceof BlockTNT) {
                Blocks.field_150480_ab.func_180686_a(block, 15, 100);
            }
        }
    }

    /** Runs after every mod's setup, so it replaces Quark's block placing for these items. */
    static void loadComplete() {
        int count = 0;
        for (String id : IDS) {
            Block block = Block.func_149684_b(id);
            if (block instanceof BlockTNT) {
                BlockDispenser.field_149943_a.func_82595_a(Item.func_150898_a(block), new Dispense((BlockTNT) block));
                count++;
            }
        }
        System.out.println("[2P2Rcompat] Fun TNT: dispenser and fire behaviour set for " + count + " blocks");
    }

    /** Lights a vanilla or modded TNT block that fire has just taken. */
    public static void ignite(World world, BlockPos pos, net.minecraft.block.state.IBlockState state) {
        ((BlockTNT) state.func_177230_c()).func_180692_a(world, pos, state.func_177226_a(BlockTNT.field_176246_a, Boolean.TRUE), null);
    }

    /** Modded TNT that vanilla code ignores: anything built on BlockTNT except the vanilla block itself. */
    public static boolean isModdedTnt(Block block) {
        return block instanceof BlockTNT && block != Blocks.field_150335_W;
    }

    private static final class Dispense extends BehaviorDefaultDispenseItem {
        private final BlockTNT block;

        Dispense(BlockTNT block) {
            this.block = block;
        }

        @Override
        protected ItemStack func_82487_b(IBlockSource source, ItemStack stack) {
            World world = source.func_82618_k();
            EnumFacing facing = source.func_189992_e().func_177229_b(BlockDispenser.field_176441_a);
            BlockPos pos = source.func_180699_d().func_177972_a(facing);
            block.func_180692_a(world, pos, block.func_176223_P().func_177226_a(BlockTNT.field_176246_a, Boolean.TRUE), null);
            stack.func_190918_g(1);
            return stack;
        }
    }
}
