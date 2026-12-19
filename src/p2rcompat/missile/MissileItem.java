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
        setTranslationKey("p2rcompat.missile");
        setHasSubtypes(true);
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.COMBAT);
    }

    /** A missile of the tier with the warhead (a TNT block's registry name). */
    public static ItemStack create(int tier, String warhead) {
        ItemStack stack = new ItemStack(Missiles.missile, 1, Math.max(0, Math.min(TIERS, tier) - 1));
        MissileParts.tag(stack).setString("Warhead", warhead);
        return stack;
    }

    /** The creative missile: tier 3, a full tank once on the pad, no fuel or energy rules. */
    public static ItemStack creative(String warhead) {
        ItemStack stack = create(TIERS, warhead);
        stack.getTagCompound().setBoolean("Creative", true);
        return stack;
    }

    public static boolean isCreative(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().getBoolean("Creative");
    }

    /** Its own name ("item.p2rcompat.missile_creative.name"). */
    @Override
    public String getTranslationKey(ItemStack stack) {
        return isCreative(stack) ? "item.p2rcompat.missile_creative" : super.getTranslationKey(stack);
    }

    public static String warhead(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound().getString("Warhead") : "";
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (isInCreativeTab(tab)) {
            for (int i = 1; i <= TIERS; i++) items.add(create(i, "minecraft:tnt"));
            if (Warheads.block("funtnt:tnt_nuke") != null) items.add(create(TIERS, "funtnt:tnt_nuke"));
            items.add(creative("minecraft:tnt"));
            if (Warheads.block("funtnt:tnt_nuke") != null) items.add(creative("funtnt:tnt_nuke"));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(I18n.format("p2rcompat.missile.tier", stack.getMetadata() + 1));
        Block head = Warheads.block(warhead(stack));
        tooltip.add(I18n.format("p2rcompat.missile.warhead_item",
                head == null ? I18n.format("p2rcompat.missile.no_warhead") : new ItemStack(head).getDisplayName()));
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("RocketFuel")) {
            tooltip.add(I18n.format("p2rcompat.missile.fuel_item",
                    stack.getTagCompound().getInteger("RocketFuel")));
        }
        if (isCreative(stack)) tooltip.add(I18n.format("p2rcompat.missile.creative_tip"));
        tooltip.add(I18n.format("p2rcompat.missile.tip"));
    }

    @Override
    public EnumActionResult onItemUseFirst(EntityPlayer player, World world, BlockPos pos, EnumFacing side,
                                           float hitX, float hitY, float hitZ, EnumHand hand) {
        if (world.isRemote) return EnumActionResult.PASS;
        ItemStack stack = player.getHeldItem(hand);
        // the pad's centre block, as Galacticraft's rocket items find it
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos p = pos.add(i, 0, j);
                IBlockState state = world.getBlockState(p);
                Block block = state.getBlock();
                if (block != GCBlocks.landingPadFull || block.getMetaFromState(state) != 0) continue;
                TileEntity tile = world.getTileEntity(p);
                if (!(tile instanceof TileEntityLandingPad) || ((TileEntityLandingPad) tile).getDockedEntity() != null) {
                    return EnumActionResult.FAIL;
                }
                EntityMissile missile = new EntityMissile(world, p.getX() + 0.5, p.getY() + 0.4,
                        p.getZ() + 0.5, Math.min(TIERS, stack.getMetadata() + 1));
                missile.setPosition(missile.posX, missile.posY + missile.getOnPadYOffset(), missile.posZ);
                missile.setWarhead(warhead(stack));
                world.spawnEntity(missile);
                missile.creative = isCreative(stack);
                if (missile.creative) {
                    missile.fuelTank.fill(new FluidStack(GCFluids.fluidFuel, missile.fuelTank.getCapacity()), true);
                } else if (stack.hasTagCompound() && stack.getTagCompound().hasKey("RocketFuel")) {
                    missile.fuelTank.fill(new FluidStack(GCFluids.fluidFuel, stack.getTagCompound().getInteger("RocketFuel")), true);
                }
                if (!player.capabilities.isCreativeMode) stack.shrink(1);
                return EnumActionResult.SUCCESS;
            }
        }
        return EnumActionResult.PASS;
    }
}
