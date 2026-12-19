package p2rcompat.blackstone;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSlab;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;
import thedarkcolour.futuremc.FutureMC;
import thedarkcolour.futuremc.registry.FBlocks;
import thedarkcolour.futuremc.registry.FItems;

/**
 * Blackstone as a dark building stone that does not need the Nether. Future-MC 0.2.21 builds the whole blackstone family
 * at startup but registers it only in its own debug mode; this registers the finished parts (full blocks, stairs, walls,
 * button; their item models Future-MC sets up itself) and adds working slabs in place of its unfinished ones.
 * Recipes are in scripts/blackstone.zs; nothing generates in the world.
 */
public final class Blackstone {

    /** slab id, model of the half slab, model of the double slab */
    static final String[][] SLABS = {
        {"blackstone_slab", "futuremc:blackstone_slab", "futuremc:blackstone"},
        {"polished_blackstone_slab", "futuremc:polished_blackstone_slab", "futuremc:polished_blackstone"},
        {"polished_blackstone_brick_slab", "futuremc:polished_blackstone_brick_slab", "futuremc:polished_blackstone_bricks"},
    };
    static final BlackstoneSlab.Half[] HALF = new BlackstoneSlab.Half[SLABS.length];
    static final BlackstoneSlab.Double[] DOUBLE = new BlackstoneSlab.Double[SLABS.length];
    public static final Item[] SLAB_ITEMS = new Item[SLABS.length];

    static boolean active() { return !FutureMC.DEBUG; }   // in debug mode Future-MC registers its own

    @SubscribeEvent
    public void blocks(RegistryEvent.Register<Block> event) {
        if (!active()) return;
        IForgeRegistry<Block> r = event.getRegistry();
        FBlocks f = FBlocks.INSTANCE;
        Block[] fromFuture = {
            f.getBLACKSTONE(), f.getBLACKSTONE_STAIRS(), f.getBLACKSTONE_WALL(),
            f.getPOLISHED_BLACKSTONE(), f.getPOLISHED_BLACKSTONE_STAIRS(), f.getPOLISHED_BLACKSTONE_WALL(),
            f.getPOLISHED_BLACKSTONE_BRICKS(), f.getPOLISHED_BLACKSTONE_BRICK_STAIRS(), f.getPOLISHED_BLACKSTONE_BRICK_WALL(),
            f.getCRACKED_POLISHED_BLACKSTONE_BRICKS(), f.getCHISELED_POLISHED_BLACKSTONE(), f.getGILDED_BLACKSTONE(),
            f.getPOLISHED_BLACKSTONE_BUTTON(),
        };
        for (Block b : fromFuture) r.register(b);
        for (int i = 0; i < SLABS.length; i++) {
            HALF[i] = new BlackstoneSlab.Half(SLABS[i][0]);
            DOUBLE[i] = new BlackstoneSlab.Double(SLABS[i][0], HALF[i]);
            r.register(HALF[i]);
            r.register(DOUBLE[i]);
        }
    }

    @SubscribeEvent
    public void items(RegistryEvent.Register<Item> event) {
        if (!active()) return;
        IForgeRegistry<Item> r = event.getRegistry();
        FItems f = FItems.INSTANCE;
        Item[] fromFuture = {
            f.getBLACKSTONE(), f.getBLACKSTONE_STAIRS(), f.getBLACKSTONE_WALL(),
            f.getPOLISHED_BLACKSTONE(), f.getPOLISHED_BLACKSTONE_STAIRS(), f.getPOLISHED_BLACKSTONE_WALL(),
            f.getPOLISHED_BLACKSTONE_BRICKS(), f.getPOLISHED_BLACKSTONE_BRICK_STAIRS(), f.getPOLISHED_BLACKSTONE_BRICK_WALL(),
            f.getCRACKED_POLISHED_BLACKSTONE_BRICKS(), f.getCHISELED_POLISHED_BLACKSTONE(), f.getGILDED_BLACKSTONE(),
            f.getPOLISHED_BLACKSTONE_BUTTON(),
        };
        for (Item it : fromFuture) r.register(it);
        for (int i = 0; i < SLABS.length; i++) {
            ItemSlab item = new ItemSlab(HALF[i], HALF[i], DOUBLE[i]);
            item.setRegistryName(HALF[i].getRegistryName());
            SLAB_ITEMS[i] = item;
            r.register(item);
        }
    }
}
