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
            addSlotToContainer(new PartSlot(inputs, i, POS[i][0], POS[i][1]));
        }
        addSlotToContainer(new ResultSlot(output, 0, RESULT_X, RESULT_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9, 8 + col * 18, 138 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 196));
        }
        inputs.addInventoryChangeListener(this);
    }

    /** The part a slot takes, as a one-item stack; empty if its mod is missing. */
    static ItemStack part(int slot) {
        Item it = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new ResourceLocation(PART[slot]));
        return it == null ? ItemStack.EMPTY : new ItemStack(it, 1, META[slot]);
    }

    static boolean fits(int slot, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ItemStack want = part(slot);
        return !want.isEmpty() && stack.getItem() == want.getItem()
                && stack.getMetadata() == want.getMetadata();
    }

    /** Recomputes the result whenever the inputs change. */
    public void onInventoryChanged(IInventory changed) {
        boolean full = OrientationModule.item != null;
        for (int i = 0; i < INPUTS && full; i++) {
            full = fits(i, inputs.getStackInSlot(i));
        }
        output.setInventorySlotContents(0, full ? new ItemStack(OrientationModule.item) : ItemStack.EMPTY);
    }

    public boolean canInteractWith(EntityPlayer p) {
        double dx = p.posX - (pos.getX() + 0.5);
        double dy = p.posY - (pos.getY() + 0.5);
        double dz = p.posZ - (pos.getZ() + 0.5);
        return dx * dx + dy * dy + dz * dz <= 64.0;
    }

    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (p.world.isRemote) {
            return;
        }
        for (int i = 0; i < INPUTS; i++) {
            ItemStack left = inputs.removeStackFromSlot(i);
            if (!left.isEmpty() && !p.inventory.addItemStackToInventory(left)) {
                p.dropItem(left, false);
            }
        }
    }

    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index == RESULT) {
            if (!mergeItemStack(stack, PLAYER_FIRST, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < INPUTS) {
            if (!mergeItemStack(stack, PLAYER_FIRST, PLAYER_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!mergeItemStack(stack, 0, INPUTS, false)) {
            boolean main = index < PLAYER_END - 9;
            if (!mergeItemStack(stack, main ? PLAYER_END - 9 : PLAYER_FIRST, main ? PLAYER_END : PLAYER_END - 9, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(p, stack);
        return copy;
    }

    /** An input slot: one item, and only the part drawn for it. */
    private static final class PartSlot extends Slot {
        private final int index;

        PartSlot(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
            this.index = index;
        }

        public boolean isItemValid(ItemStack stack) {
            return fits(index, stack);
        }

        public int getSlotStackLimit() {
            return 1;
        }
    }

    /** The module; taking it uses up the parts. */
    private final class ResultSlot extends Slot {
        ResultSlot(IInventory inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        public boolean isItemValid(ItemStack stack) {
            return false;
        }

        public ItemStack onTake(EntityPlayer p, ItemStack stack) {
            for (int i = 0; i < INPUTS; i++) {
                inputs.decrStackSize(i, 1);
            }
            onInventoryChanged(inputs);
            return stack;
        }
    }
}
