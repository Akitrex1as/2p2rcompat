package p2rcompat.missile;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/**
 * The missile in GalaxySpace's rocket assembler. Its slots (matrix indices): 2 nose cone; 3, 4 plating; 5 engine;
 * 6, 7 boosters; 8, 9 fins; 10 the key (the missile schematic, which stays in the slot); 11 the warhead (any TNT
 * block, in the first cargo slot); 12, 13 empty. The tier is the lowest tier of the two platings.
 */
public final class MissileParts {

    private static final Object[][] NOSE = {{"galacticraftcore:nose_cone", 0, 1}, {"galacticraftplanets:heavy_nose_cone", 0, 1}};
    private static final Object[][] PLATE = {
        {"galacticraftcore:heavy_plating", 0, 1}, {"galacticraftplanets:item_basic_mars", 3, 2},
        {"galacticraftplanets:item_basic_asteroids", 5, 3}};
    private static final Object[][] ENGINE = {{"galacticraftcore:engine", 0, 1}, {"galacticraftplanets:item_basic_asteroids", 1, 1}};
    private static final Object[][] BOOSTER = {{"galacticraftcore:engine", 1, 1}};
    private static final Object[][] FIN = {{"galacticraftcore:rocket_fins", 0, 1}, {"galacticraftplanets:item_basic_asteroids", 2, 1}};

    public static final int KEY = 10, WARHEAD = 11;

    private MissileParts() {
    }

    private static Object[][] kind(int index) {
        switch (index) {
            case 2: return NOSE;
            case 3: case 4: return PLATE;
            case 5: return ENGINE;
            case 6: case 7: return BOOSTER;
            case 8: case 9: return FIN;
            default: return null;
        }
    }

    static ItemStack stack(Object[] part) {
        Item it = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new ResourceLocation((String) part[0]));
        return it == null ? ItemStack.field_190927_a : new ItemStack(it, 1, (Integer) part[1]);
    }

    /** The tier the item gives in that slot; 0 if it is not a missile part for that slot. */
    private static int tier(int index, ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return 0;
        if (index == KEY) return Missiles.schematic != null && stack.func_77973_b() == Missiles.schematic ? 1 : 0;
        if (index == WARHEAD) return Warheads.of(stack) != null ? 1 : 0;
        Object[][] kind = kind(index);
        if (kind == null) return 0;
        for (Object[] part : kind) {
            ItemStack want = stack(part);
            if (!want.func_190926_b() && stack.func_77973_b() == want.func_77973_b() && stack.func_77960_j() == want.func_77960_j()) {
                return (Integer) part[2];
            }
        }
        return 0;
    }

    /** Whether the assembler slot takes the item as a missile part (on top of the rocket parts it takes anyway). */
    public static boolean accepts(int index, ItemStack stack) {
        return tier(index, stack) > 0;
    }

    /** The missile the assembler's matrix makes; empty if it is not a missile. */
    public static ItemStack match(IInventory matrix) {
        if (Missiles.missile == null || matrix.func_70302_i_() < 14) return ItemStack.field_190927_a;
        int tier = MissileItem.TIERS;
        for (int i = 2; i <= WARHEAD; i++) {
            int t = tier(i, matrix.func_70301_a(i));
            if (t == 0) return ItemStack.field_190927_a;
            if (kind(i) == PLATE) tier = Math.min(tier, t);
        }
        for (int i = WARHEAD + 1; i < matrix.func_70302_i_(); i++) {
            if (!matrix.func_70301_a(i).func_190926_b()) return ItemStack.field_190927_a;
        }
        for (int i = 0; i < 2; i++) {
            if (!matrix.func_70301_a(i).func_190926_b()) return ItemStack.field_190927_a;
        }
        Block tnt = Warheads.of(matrix.func_70301_a(WARHEAD));
        return MissileItem.create(tier, String.valueOf(tnt.getRegistryName()));
    }

    /** Recipes for JEI (and GalaxySpace's own list), in GalaxySpace's slot order. The real check is match(). */
    static void registerDisplayRecipes() {
        if (!net.minecraftforge.fml.common.Loader.isModLoaded("galaxyspace")) return;
        for (int tier = 1; tier <= MissileItem.TIERS; tier++) {
            ItemStack plate = stack(PLATE[tier - 1]);
            galaxyspace.systems.SolarSystem.planets.overworld.recipes.RocketAssemblyRecipes.addShapelessRecipe(
                    MissileItem.create(tier, "minecraft:tnt"),
                    stack(NOSE[0]), plate, plate.func_77946_l(), stack(ENGINE[0]), stack(BOOSTER[0]), stack(BOOSTER[0]),
                    stack(FIN[0]), stack(FIN[0]), new ItemStack(Missiles.schematic), new ItemStack(Block.func_149684_b("minecraft:tnt")));
        }
    }

    /** The stack's tag, created if missing. */
    static NBTTagCompound tag(ItemStack stack) {
        if (!stack.func_77942_o()) stack.func_77982_d(new NBTTagCompound());
        return stack.func_77978_p();
    }
}
