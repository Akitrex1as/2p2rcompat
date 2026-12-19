package p2rcompat;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

/**
 * The orientation module's NASA Workbench page, laid out like Galacticraft's buggy page (same size, back and next
 * buttons, player inventory below). Empty input slots show their part greyed out, since the page has no JEI category.
 */
public final class OrientationGui extends GuiContainer implements ISchematicResultPage {

    private static final ResourceLocation TEXTURE = new ResourceLocation("2p2rcompat", "textures/gui/orientation_bench.png");

    private final OrientationContainer container;
    private int pageIndex;

    public OrientationGui(EntityPlayer player, BlockPos pos) {
        this(new OrientationContainer(player, pos));
    }

    private OrientationGui(OrientationContainer container) {
        super(container);
        this.container = container;
        this.field_146999_f = 176;
        this.field_147000_g = 221;
    }

    public void setPageIndex(int index) {
        this.pageIndex = index;
    }

    public void func_73866_w_() {
        super.func_73866_w_();
        this.field_146292_n.clear();
        int x = this.field_146294_l / 2 - 130;
        int y = this.field_146295_m / 2 - 110;
        this.field_146292_n.add(new GuiButton(0, x, y, 40, 20, I18n.func_135052_a("gui.button.back.name")));
        this.field_146292_n.add(new GuiButton(1, x, y + 25, 40, 20, I18n.func_135052_a("gui.button.next.name")));
    }

    protected void func_146284_a(GuiButton button) {
        if (!button.field_146124_l) {
            return;
        }
        if (button.field_146127_k == 0) {
            SchematicRegistry.flipToLastPage(this, this.pageIndex);
        } else if (button.field_146127_k == 1) {
            SchematicRegistry.flipToNextPage(this, this.pageIndex);
        }
    }

    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        this.func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
        this.func_191948_b(mouseX, mouseY);
    }

    protected void func_146979_b(int mouseX, int mouseY) {
        this.field_146289_q.func_78276_b(I18n.func_135052_a("schematic.p2r_orientation.name"), 7, 7, 4210752);
        this.field_146289_q.func_78279_b(I18n.func_135052_a("p2rcompat.schematic.orientation.info"), 7, 20, 162, 0x5A5A5A);
        this.field_146289_q.func_78276_b(I18n.func_135052_a("container.inventory"), 8, 127, 4210752);
    }

    protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_146297_k.func_110434_K().func_110577_a(TEXTURE);
        int left = (this.field_146294_l - this.field_146999_f) / 2;
        int top = (this.field_146295_m - this.field_147000_g) / 2;
        this.func_73729_b(left, top, 0, 0, this.field_146999_f, this.field_147000_g);
        // the part each empty slot takes, faded
        RenderHelper.func_74520_c();
        for (int i = 0; i < OrientationContainer.INPUTS; i++) {
            ItemStack in = this.container.field_75151_b.get(i).func_75211_c();
            ItemStack ghost = OrientationContainer.part(i);
            if ((in == null || in.func_190926_b()) && !ghost.func_190926_b()) {
                this.field_146296_j.func_180450_b(ghost, left + OrientationContainer.POS[i][0], top + OrientationContainer.POS[i][1]);
            }
        }
        RenderHelper.func_74518_a();
        GlStateManager.func_179097_i();
        for (int i = 0; i < OrientationContainer.INPUTS; i++) {
            ItemStack in = this.container.field_75151_b.get(i).func_75211_c();
            if (in == null || in.func_190926_b()) {
                int x = left + OrientationContainer.POS[i][0];
                int y = top + OrientationContainer.POS[i][1];
                net.minecraft.client.gui.Gui.func_73734_a(x, y, x + 16, y + 16, 0xA08B8B8B);
            }
        }
        GlStateManager.func_179126_j();
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
