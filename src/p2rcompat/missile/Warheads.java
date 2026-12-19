package p2rcompat.missile;

import java.lang.reflect.Field;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTNT;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/**
 * What a missile can carry: any TNT block, vanilla or modded (built on BlockTNT). It goes off with the strength its own
 * primed TNT would have: 4 for vanilla, and Fun TNT's own value (the number in its name times four: Tier 2 is 8, NUKE!
 * is 1024). Only NUKE! leaves a radiation zone.
 */
public final class Warheads {

    public static final String NUKE = "funtnt:tnt_nuke";

    private Warheads() {
    }

    /** The block a stack would arm the missile with, or null if it is no TNT. */
    public static Block of(ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return null;
        Block block = Block.func_149634_a(stack.func_77973_b());
        return block instanceof BlockTNT ? block : null;
    }

    public static Block block(String id) {
        if (id == null || id.isEmpty()) return null;
        Block block = Block.func_149684_b(id);
        return block instanceof BlockTNT ? block : null;
    }

    /** Explosion size of a warhead; 0 if there is none. */
    public static float strength(String id) {
        Block block = block(id);
        if (block == null) return 0.0F;
        if (block == Blocks.field_150335_W) return 4.0F;
        // Fun TNT keeps it in TNTBase.strength (already times four); other modded TNT counts as vanilla
        for (Class<?> c = block.getClass(); c != null && c != Block.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField("strength");
                if (f.getType() == float.class) {
                    f.setAccessible(true);
                    float s = f.getFloat(block);
                    if (s > 0) return s;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
        return 4.0F;
    }

    /**
     * The warhead's level, 0..5: vanilla TNT (and other modded TNT), Fun TNT Tier 2, Tier 8, Tier 64, Tier 128, NUKE!.
     * What a launch costs goes by it (Rules).
     */
    public static int level(String id) {
        if (nuclear(id)) return 5;
        float s = strength(id);
        if (s >= 512.0F) return 4;
        if (s >= 256.0F) return 3;
        if (s >= 32.0F) return 2;
        if (s >= 8.0F) return 1;
        return 0;
    }

    public static boolean nuclear(String id) {
        return NUKE.equals(id);
    }
}
