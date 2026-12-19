package p2rcompat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.IInventoryChangedListener;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

/**
 * The NASA Workbench page that assembles the orientation module (OrientationSchematic). Six slots, one part each:
 * heavy aluminium wire, the GalaxySpace module blank and heavy wire again on top; Ganymede's T6 plates either side of
 * a Gravity Mechanism below. Taking the module uses up one of each. Parts left in the slots go back to the player
 * when the screen closes, as on Galacticraft's own pages.
 */
public final class OrientationContainer extends Container implements IInventoryChangedListener {

    /** Registry name and metadata of the part each input slot takes, in slot order. */
    private static final String[] PART = {
        "galacticraftcore:aluminum_wire", "galaxyspace:gs_basic", "galacticraftcore:aluminum_wire",
        "galaxyspace:hdp", "galaxyspace:gravitation_module", "galaxyspace:hdp"};
    private static final int[] META = {1, 11, 1, 2, 0, 2};

    /** Item-icon positions of the input slots (the texture's slot frames sit one pixel further out). */
    static final int[][] POS = {{54, 70}, {72, 70}, {90, 70}, {54, 88}, {72, 88}, {90, 88}};
    static final int RESULT_X = 142, RESULT_Y = 106;

    static final int INPUTS = 6, RESULT = 6, PLAYER_FIRST = 7, PLAYER_END = 43;

    private final InventoryBasic inputs = new InventoryBasic("p2r_orientation", false, INPUTS);
    private final InventoryBasic output = new InventoryBasic("p2r_orientation_result", false, 1);
    private final EntityPlayer player;
    private final BlockPos pos;

    public OrientationContainer(EntityPlayer player, BlockPos pos) {
        this.player = player;
        this.pos = pos;
        for (int i = 0; i < INPUTS; i++) {
            func_75146_a(new PartSlot(inputs, i, POS[i][0], POS[i][1]));
        }
        func_75146_a(new ResultSlot(output, 0, RESULT_X, RESULT_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                func_75146_a(new Slot(player.field_71071_by, col + row * 9 + 9, 8 + col * 18, 138 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            func_75146_a(new Slot(player.field_71071_by, col, 8 + col * 18, 196));
        }
        inputs.func_110134_a(this);
    }

    /** The part a slot takes, as a one-item stack; empty if its mod is missing. */
    static ItemStack part(int slot) {
        Item it = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new ResourceLocation(PART[slot]));
        return it == null ? ItemStack.field_190927_a : new ItemStack(it, 1, META[slot]);
    }

    static boolean fits(int slot, ItemStack stack) {
        if (stack == null || stack.func_190926_b()) {
            return false;
        }
        ItemStack want = part(slot);
        return !want.func_190926_b() && stack.func_77973_b() == want.func_77973_b()
                && stack.func_77960_j() == want.func_77960_j();
    }

    /** Recomputes the result whenever the inputs change. */
    public void func_76316_a(IInventory changed) {
        boolean full = OrientationModule.item != null;
        for (int i = 0; i < INPUTS && full; i++) {
            full = fits(i, inputs.func_70301_a(i));
        }
        output.func_70299_a(0, full ? new ItemStack(OrientationModule.item) : ItemStack.field_190927_a);
    }

    public boolean func_75145_c(EntityPlayer p) {
        double dx = p.field_70165_t - (pos.func_177958_n() + 0.5);
        double dy = p.field_70163_u - (pos.func_177956_o() + 0.5);
        double dz = p.field_70161_v - (pos.func_177952_p() + 0.5);
        return dx * dx + dy * dy + dz * dz <= 64.0;
    }

    public void func_75134_a(EntityPlayer p) {
        super.func_75134_a(p);
        if (p.field_70170_p.field_72995_K) {
            return;
        }
        for (int i = 0; i < INPUTS; i++) {
            ItemStack left = inputs.func_70304_b(i);
            if (!left.func_190926_b() && !p.field_71071_by.func_70441_a(left)) {
                p.func_71019_a(left, false);
            }
        }
    }

    public ItemStack func_82846_b(EntityPlayer p, int index) {
        Slot slot = field_75151_b.get(index);
        if (slot == null || !slot.func_75216_d()) {
            return ItemStack.field_190927_a;
        }
        ItemStack stack = slot.func_75211_c();
        ItemStack copy = stack.func_77946_l();
        if (index == RESULT) {
            if (!func_75135_a(stack, PLAYER_FIRST, PLAYER_END, true)) {
                return ItemStack.field_190927_a;
            }
        } else if (index < INPUTS) {
            if (!func_75135_a(stack, PLAYER_FIRST, PLAYER_END, false)) {
                return ItemStack.field_190927_a;
            }
        } else if (!func_75135_a(stack, 0, INPUTS, false)) {
            boolean main = index < PLAYER_END - 9;
            if (!func_75135_a(stack, main ? PLAYER_END - 9 : PLAYER_FIRST, main ? PLAYER_END : PLAYER_END - 9, false)) {
                return ItemStack.field_190927_a;
            }
        }
        if (stack.func_190926_b()) {
            slot.func_75215_d(ItemStack.field_190927_a);
        } else {
            slot.func_75218_e();
        }
        if (stack.func_190916_E() == copy.func_190916_E()) {
            return ItemStack.field_190927_a;
        }
        slot.func_190901_a(p, stack);
        return copy;
    }

    /** An input slot: one item, and only the part drawn for it. */
    private static final class PartSlot extends Slot {
        private final int index;

        PartSlot(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
            this.index = index;
        }

        public boolean func_75214_a(ItemStack stack) {
            return fits(index, stack);
        }

        public int func_75219_a() {
            return 1;
        }
    }

    /** The module; taking it uses up the parts. */
    private final class ResultSlot extends Slot {
        ResultSlot(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        public boolean func_75214_a(ItemStack stack) {
            return false;
        }

        public ItemStack func_190901_a(EntityPlayer p, ItemStack stack) {
            for (int i = 0; i < INPUTS; i++) {
                inputs.func_70298_a(i, 1);
            }
            func_76316_a(inputs);
            return stack;
        }
    }
}
