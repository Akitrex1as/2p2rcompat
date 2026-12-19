package p2rcompat.stage;

import mezz.jei.api.IJeiRuntime;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.IRecipeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.IIngredientRegistry;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeCategory;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.bookmarks.BookmarkList;
import mezz.jei.gui.ingredients.IIngredientListElement;
import mezz.jei.ingredients.Ingredients;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * JEI shows only what this player has come across: an item once they have held or seen it in a container,
 * a fluid once they have looked at it or held it, a recipe once every ingredient is known. What those
 * items can be crafted into counts for two steps, so a log also shows planks, sticks and a crafting table. Crafting itself is never blocked, so nobody can get stuck.
 * Creative players see everything. RecipeStages keeps control of its own recipes.
 */
@JEIPlugin
public class DiscoveryPlugin implements IModPlugin {
    private static final int WILDCARD = 32767;

    private static final double SIGHT = 24;
    private static final int CRAFT_STEPS = 2;
    private static final String CRAFTING = "minecraft.crafting";
    private static final int RECIPE_BUTTON = 10;
    private static final String HINT_OUTPUT = "minecraft:ender_eye:0";
    private static final String FAR_WORLD_BLOCK = "galaxyspace:tauceti_f_corals:";

    private final Map<String, List<ItemStack>> itemsByKey = new HashMap<>();
    private final Map<String, List<FluidStack>> fluidsByKey = new HashMap<>();
    private final Set<String> shownFluids = new HashSet<>();
    private final Set<String> shownKeys = new HashSet<>();
    private final List<Entry> entries = new ArrayList<>();
    private final Set<String> known = new HashSet<>();
    private final Set<String> knownNames = new HashSet<>();
    private final Set<String> reachable = new HashSet<>();
    private final Set<String> reachableNames = new HashSet<>();
    private final Set<String> hinted = new HashSet<>();
    private BookmarkList bookmarks;
    private File bookmarkFile;
    private List<String> savedBookmarks = new ArrayList<>();
    private IIngredientRegistry ingredients;
    private IRecipeRegistry recipes;
    private NetHandlerPlayClient connection;
    private File file;
    private boolean creative;
    private int timer;

    public DiscoveryPlugin() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void register(IModRegistry registry) {
        ingredients = registry.getIngredientRegistry();
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        recipes = runtime.getRecipeRegistry();
        connection = null;
        bookmarks = readBookmarkList(runtime);
        itemsByKey.clear();
        shownKeys.clear();
        entries.clear();
        for (ItemStack stack : new ArrayList<>(ingredients.getAllIngredients(VanillaTypes.ITEM))) {
            itemsByKey.computeIfAbsent(key(stack), k -> new ArrayList<>()).add(stack);
        }
        shownKeys.addAll(itemsByKey.keySet());
        fluidsByKey.clear();
        shownFluids.clear();
        for (FluidStack stack : new ArrayList<>(ingredients.getAllIngredients(VanillaTypes.FLUID))) {
            fluidsByKey.computeIfAbsent(fluidKey(stack.getFluid()), k -> new ArrayList<>()).add(stack);
        }
        shownFluids.addAll(fluidsByKey.keySet());
        for (Object category : recipes.getRecipeCategories()) {
            read((IRecipeCategory) category);
        }
        System.out.println("[2P2Rcompat] Discovery tracks " + itemsByKey.size() + " items and " + entries.size() + " recipes");
    }

    @SuppressWarnings("unchecked")
    private void read(IRecipeCategory category) {
        String uid = category.getUid();
        if (uid.startsWith("jeresources.")) {
            return;
        }
        for (Object wrapper : (List<Object>) recipes.getRecipeWrappers(category)) {
            if (wrapper.getClass().getName().contains("recipestages")) {
                continue;
            }
            try {
                Ingredients parts = new Ingredients();
                ((IRecipeWrapper) wrapper).getIngredients(parts);
                List<List<String>> slots = slots(parts.getInputs(VanillaTypes.ITEM));
                if (slots.isEmpty()) {
                    slots = slots(parts.getOutputs(VanillaTypes.ITEM));
                }
                if (!slots.isEmpty()) {
                    List<String> outputs = new ArrayList<>();
                    for (List<String> output : slots(parts.getOutputs(VanillaTypes.ITEM))) {
                        outputs.addAll(output);
                    }
                    // The eye's recipe tells a player where to go next, so it shows before they have been there.
                    // It stays out of what counts as reachable: the eye itself still has to be earned.
                    boolean hint = CRAFTING.equals(uid) && outputs.contains(HINT_OUTPUT);
                    if (hint) {
                        slots.removeIf(slot -> slot.stream().anyMatch(option -> option.startsWith(FAR_WORLD_BLOCK)));
                    }
                    entries.add(new Entry((IRecipeWrapper) wrapper, uid, slots, CRAFTING.equals(uid) && !hint ? outputs : new ArrayList<>(), hint ? outputs : new ArrayList<>()));
                }
            } catch (RuntimeException | LinkageError e) {
                System.out.println("[2P2Rcompat] Discovery skipped a recipe in " + uid + ": " + e);
            }
        }
    }

    private static List<List<String>> slots(List<List<ItemStack>> stacks) {
        List<List<String>> slots = new ArrayList<>();
        for (List<ItemStack> options : stacks) {
            List<String> keys = new ArrayList<>();
            if (options != null) {
                for (ItemStack option : options) {
                    if (option != null && !option.func_190926_b()) {
                        keys.add(key(option));
                    }
                }
            }
            if (!keys.isEmpty()) {
                slots.add(keys);
            }
        }
        return slots;
    }

    private static String key(ItemStack stack) {
        Item item = stack.func_77973_b();
        int meta = stack.func_77960_j();
        return item.getRegistryName() + (meta == WILDCARD ? ":*" : ":" + (item.func_77645_m() ? 0 : meta));
    }

    private static String fluidKey(Fluid fluid) {
        return "fluid:" + fluid.getName();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || recipes == null) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        EntityPlayerSP player = mc.field_71439_g;
        NetHandlerPlayClient current = mc.func_147114_u();
        if (player == null || current == null) {
            connection = null;
            return;
        }
        boolean joined = connection != current;
        if (!joined && ++timer < 10) {
            return;
        }
        timer = 0;
        if (joined) {
            connection = current;
            load(mc, player);
            restoreBookmarks();
        }
        trackBookmarks();
        boolean creativeNow = player.field_71075_bZ.field_75098_d;
        boolean changed = joined || creativeNow != creative;
        creative = creativeNow;
        if (!creative) {
            List<String> found = new ArrayList<>();
            scan(player.field_71071_by.field_70462_a, found);
            scan(player.field_71071_by.field_70460_b, found);
            scan(player.field_71071_by.field_184439_c, found);
            scan(player.field_71070_bA.func_75138_a(), found);
            see(player, found);
            if (!found.isEmpty()) {
                save(found);
                changed = true;
            }
        }
        if (changed) {
            apply();
        }
    }

    private void scan(Collection<ItemStack> stacks, List<String> found) {
        for (ItemStack stack : stacks) {
            if (!stack.func_190926_b()) {
                String key = key(stack);
                if (remember(key)) {
                    found.add(key);
                }
                FluidStack fluid = FluidUtil.getFluidContained(stack);
                if (fluid != null && remember(fluidKey(fluid.getFluid()))) {
                    found.add(fluidKey(fluid.getFluid()));
                }
            }
        }
    }

    private void see(EntityPlayerSP player, List<String> found) {
        Vec3d eyes = player.func_174824_e(1.0F);
        Vec3d look = player.func_70676_i(1.0F);
        Vec3d end = eyes.func_72441_c(look.field_72450_a * SIGHT, look.field_72448_b * SIGHT, look.field_72449_c * SIGHT);
        RayTraceResult hit = player.field_70170_p.func_147447_a(eyes, end, true, false, false);
        BlockPos pos = hit == null ? null : hit.func_178782_a();
        if (pos == null) {
            return;
        }
        Fluid fluid = FluidRegistry.lookupFluidForBlock(player.field_70170_p.func_180495_p(pos).func_177230_c());
        if (fluid != null && remember(fluidKey(fluid))) {
            found.add(fluidKey(fluid));
        }
    }

    private boolean remember(String key) {
        knownNames.add(key.substring(0, key.lastIndexOf(':')));
        return known.add(key);
    }

    private void infer() {
        reachable.clear();
        reachableNames.clear();
        reachable.addAll(known);
        reachableNames.addAll(knownNames);
        for (int step = 0; step < CRAFT_STEPS; step++) {
            List<String> next = new ArrayList<>();
            for (Entry entry : entries) {
                if (!entry.outputs.isEmpty() && entry.isKnown(reachable, reachableNames)) {
                    next.addAll(entry.outputs);
                }
            }
            for (String key : next) {
                if (reachable.add(key)) {
                    reachableNames.add(key.substring(0, key.lastIndexOf(':')));
                }
            }
        }
        hinted.clear();
        for (Entry entry : entries) {
            if (!entry.hintOutputs.isEmpty() && entry.isKnown(reachable, reachableNames)) {
                hinted.addAll(entry.hintOutputs);
            }
        }
    }

    private void apply() {
        infer();
        List<ItemStack> add = new ArrayList<>();
        List<ItemStack> remove = new ArrayList<>();
        for (Map.Entry<String, List<ItemStack>> item : itemsByKey.entrySet()) {
            boolean show = creative || reachable.contains(item.getKey()) || hinted.contains(item.getKey());
            if (show && shownKeys.add(item.getKey())) {
                add.addAll(item.getValue());
            } else if (!show && shownKeys.remove(item.getKey())) {
                remove.addAll(item.getValue());
            }
        }
        if (!remove.isEmpty()) {
            ingredients.removeIngredientsAtRuntime(VanillaTypes.ITEM, remove);
        }
        List<FluidStack> addFluids = new ArrayList<>();
        List<FluidStack> removeFluids = new ArrayList<>();
        for (Map.Entry<String, List<FluidStack>> fluid : fluidsByKey.entrySet()) {
            boolean show = creative || known.contains(fluid.getKey());
            if (show && shownFluids.add(fluid.getKey())) {
                addFluids.addAll(fluid.getValue());
            } else if (!show && shownFluids.remove(fluid.getKey())) {
                removeFluids.addAll(fluid.getValue());
            }
        }
        if (!removeFluids.isEmpty()) {
            ingredients.removeIngredientsAtRuntime(VanillaTypes.FLUID, removeFluids);
        }
        if (!addFluids.isEmpty()) {
            ingredients.addIngredientsAtRuntime(VanillaTypes.FLUID, addFluids);
        }
        if (!add.isEmpty()) {
            ingredients.addIngredientsAtRuntime(VanillaTypes.ITEM, add);
        }
        for (Entry entry : entries) {
            boolean show = creative || entry.isKnown(reachable, reachableNames);
            if (show != entry.shown) {
                entry.shown = show;
                if (show) {
                    recipes.unhideRecipe(entry.wrapper, entry.category);
                } else {
                    recipes.hideRecipe(entry.wrapper, entry.category);
                }
            }
        }
    }

    // Worlds and servers are told apart by name, so a tunnel with a new address keeps the same knowledge
    private void load(Minecraft mc, EntityPlayerSP player) {
        known.clear();
        knownNames.clear();
        String world = mc.func_71401_C() != null ? mc.func_71401_C().func_71270_I()
                : mc.func_147104_D() != null ? mc.func_147104_D().field_78847_a : "server";
        file = new File(new File(mc.field_71412_D, "p2r_discovery"), world.replaceAll("[^\\p{L}\\p{N}._-]", "_") + "-" + player.func_110124_au() + ".txt");
        bookmarkFile = new File(file.getPath() + ".bookmarks");
        if (file.isFile()) {
            try {
                for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                    if (line.contains(":")) {
                        remember(line.trim());
                    }
                }
            } catch (IOException e) {
                System.out.println("[2P2Rcompat] Discovery could not read " + file + ": " + e);
            }
        }
    }

    // JEI keeps one bookmark file for every world, which would show a new world what was found in an old one
    private static BookmarkList readBookmarkList(IJeiRuntime runtime) {
        try {
            Object overlay = runtime.getBookmarkOverlay();
            java.lang.reflect.Field field = overlay.getClass().getDeclaredField("bookmarkList");
            field.setAccessible(true);
            return (BookmarkList) field.get(overlay);
        } catch (ReflectiveOperationException | RuntimeException e) {
            System.out.println("[2P2Rcompat] Discovery cannot reach JEI bookmarks: " + e);
            return null;
        }
    }

    private void restoreBookmarks() {
        if (bookmarks == null) {
            return;
        }
        for (Object ingredient : currentBookmarks()) {
            bookmarks.remove(ingredient);
        }
        savedBookmarks = new ArrayList<>();
        if (bookmarkFile.isFile()) {
            try {
                for (String key : Files.readAllLines(bookmarkFile.toPath(), StandardCharsets.UTF_8)) {
                    List<ItemStack> items = itemsByKey.get(key);
                    List<FluidStack> fluids = fluidsByKey.get(key);
                    if (items != null) {
                        bookmarks.add(items.get(0));
                    } else if (fluids != null) {
                        bookmarks.add(fluids.get(0));
                    }
                }
            } catch (IOException e) {
                System.out.println("[2P2Rcompat] Discovery could not read " + bookmarkFile + ": " + e);
            }
        }
        savedBookmarks = bookmarkKeys();
    }

    private void trackBookmarks() {
        if (bookmarks == null) {
            return;
        }
        List<String> keys = bookmarkKeys();
        if (!keys.equals(savedBookmarks)) {
            savedBookmarks = keys;
            try {
                bookmarkFile.getParentFile().mkdirs();
                Files.write(bookmarkFile.toPath(), keys, StandardCharsets.UTF_8);
            } catch (IOException e) {
                System.out.println("[2P2Rcompat] Discovery could not save " + bookmarkFile + ": " + e);
            }
        }
    }

    private List<Object> currentBookmarks() {
        List<Object> list = new ArrayList<>();
        for (Object element : bookmarks.getIngredientList()) {
            list.add(((IIngredientListElement) element).getIngredient());
        }
        return list;
    }

    private List<String> bookmarkKeys() {
        List<String> keys = new ArrayList<>();
        for (Object ingredient : currentBookmarks()) {
            if (ingredient instanceof ItemStack) {
                keys.add(key((ItemStack) ingredient));
            } else if (ingredient instanceof FluidStack) {
                keys.add(fluidKey(((FluidStack) ingredient).getFluid()));
            }
        }
        return keys;
    }

    // JEI replaces the recipe book. Redstone++ has its own crafting screen, out of reach of the mods that remove the book
    @SubscribeEvent
    public void onScreenOpening(GuiScreenEvent.InitGuiEvent.Pre event) {
        EntityPlayerSP player = Minecraft.func_71410_x().field_71439_g;
        if (player != null && player.func_192035_E().func_192812_b()) {
            player.func_192035_E().func_192813_a(false);
        }
    }

    @SubscribeEvent
    public void onScreenOpened(GuiScreenEvent.InitGuiEvent.Post event) {
        GuiScreen screen = event.getGui();
        if (!(screen instanceof GuiInventory) && screen.getClass().getName().contains("GuiCrafting")) {
            List<GuiButton> buttons = event.getButtonList();
            buttons.removeIf(button -> button.field_146127_k == RECIPE_BUTTON);
        }
    }

    private void save(List<String> found) {
        try {
            file.getParentFile().mkdirs();
            Files.write(file.toPath(), found, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("[2P2Rcompat] Discovery could not save " + file + ": " + e);
        }
    }

    private static final class Entry {
        final IRecipeWrapper wrapper;
        final String category;
        final List<List<String>> slots;
        final List<String> outputs;
        final List<String> hintOutputs;
        boolean shown = true;

        Entry(IRecipeWrapper wrapper, String category, List<List<String>> slots, List<String> outputs, List<String> hintOutputs) {
            this.wrapper = wrapper;
            this.category = category;
            this.slots = slots;
            this.outputs = outputs;
            this.hintOutputs = hintOutputs;
        }

        boolean isKnown(Set<String> known, Set<String> names) {
            for (List<String> slot : slots) {
                boolean any = false;
                for (String option : slot) {
                    if (option.endsWith(":*") ? names.contains(option.substring(0, option.length() - 2)) : known.contains(option)) {
                        any = true;
                        break;
                    }
                }
                if (!any) {
                    return false;
                }
            }
            return true;
        }
    }
}
