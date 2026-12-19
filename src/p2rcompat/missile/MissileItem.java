package p2rcompat.missile;

import java.util.List;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPad;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The missile as an item, tiers 1-3 as metadata 0-2; used on a launch pad it stands there like a rocket. */
public final class MissileItem extends Item {

    public static final int TIERS = 3;

    MissileItem() {
        setRegistryName("2p2rcompat", "missile");
        func_77655_b("p2rcompat.missile");
        func_77627_a(true);
        func_77625_d(1);
        func_77637_a(CreativeTabs.field_78037_j);
    }

    /** A missile of the tier with the warhead (a TNT block's registry name). */
    public static ItemStack create(int tier, String warhead) {
        ItemStack stack = new ItemStack(Missiles.missile, 1, Math.max(0, Math.min(TIERS, tier) - 1));
        MissileParts.tag(stack).func_74778_a("Warhead", warhead);
        return stack;
    }

    /** The creative missile: tier 3, a full tank once on the pad, no fuel or energy rules. */
    public static ItemStack creative(String warhead) {
        ItemStack stack = create(TIERS, warhead);
        stack.func_77978_p().func_74757_a("Creative", true);
        return stack;
    }

    public static boolean isCreative(ItemStack stack) {
        return stack.func_77942_o() && stack.func_77978_p().func_74767_n("Creative");
    }

    /** Its own name ("item.p2rcompat.missile_creative.name"). */
    @Override
    public String func_77667_c(ItemStack stack) {
        return isCreative(stack) ? "item.p2rcompat.missile_creative" : super.func_77667_c(stack);
    }

    public static String warhead(ItemStack stack) {
        return stack.func_77942_o() ? stack.func_77978_p().func_74779_i("Warhead") : "";
    }

    @Override
    public void func_150895_a(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (func_194125_a(tab)) {
            for (int i = 1; i <= TIERS; i++) items.add(create(i, "minecraft:tnt"));
            if (Warheads.block("funtnt:tnt_nuke") != null) items.add(create(TIERS, "funtnt:tnt_nuke"));
            items.add(creative("minecraft:tnt"));
            if (Warheads.block("funtnt:tnt_nuke") != null) items.add(creative("funtnt:tnt_nuke"));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void func_77624_a(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.func_135052_a("p2rcompat.missile.tier", stack.func_77960_j() + 1));
        Block head = Warheads.block(warhead(stack));
        tooltip.add(I18n.func_135052_a("p2rcompat.missile.warhead_item",
                head == null ? I18n.func_135052_a("p2rcompat.missile.no_warhead") : new ItemStack(head).func_82833_r()));
        if (stack.func_77942_o() && stack.func_77978_p().func_74764_b("RocketFuel")) {
            tooltip.add(I18n.func_135052_a("p2rcompat.missile.fuel_item",
                    stack.func_77978_p().func_74762_e("RocketFuel")));
        }
        if (isCreative(stack)) tooltip.add(I18n.func_135052_a("p2rcompat.missile.creative_tip"));
        tooltip.add(I18n.func_135052_a("p2rcompat.missile.tip"));
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        if (world.field_72995_K) return EnumActionResult.PASS;
        ItemStack stack = player.func_184586_b(hand);
        // the pad's centre block, as Galacticraft's rocket items find it
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos p = pos.func_177982_a(i, 0, j);
                IBlockState state = world.func_180495_p(p);
                Block block = state.func_177230_c();
                if (block != GCBlocks.landingPadFull || block.func_176201_c(state) != 0) continue;
                TileEntity tile = world.func_175625_s(p);
                if (!(tile instanceof TileEntityLandingPad) || ((TileEntityLandingPad) tile).getDockedEntity() != null) {
                    return EnumActionResult.FAIL;
                }
                EntityMissile missile = new EntityMissile(world, p.func_177958_n() + 0.5, p.func_177956_o() + 0.4,
                        p.func_177952_p() + 0.5, Math.min(TIERS, stack.func_77960_j() + 1));
                missile.func_70107_b(missile.field_70165_t, missile.field_70163_u + missile.getOnPadYOffset(), missile.field_70161_v);
                missile.setWarhead(warhead(stack));
                world.func_72838_d(missile);
                missile.creative = isCreative(stack);
                if (missile.creative) {
                    missile.fuelTank.fill(new FluidStack(GCFluids.fluidFuel, missile.fuelTank.getCapacity()), true);
                } else if (stack.func_77942_o() && stack.func_77978_p().func_74764_b("RocketFuel")) {
                    missile.fuelTank.fill(new FluidStack(GCFluids.fluidFuel, stack.func_77978_p().func_74762_e("RocketFuel")), true);
                }
                if (!player.field_71075_bZ.field_75098_d) stack.func_190918_g(1);
                return EnumActionResult.SUCCESS;
            }
        }
        return EnumActionResult.PASS;
    }
}
