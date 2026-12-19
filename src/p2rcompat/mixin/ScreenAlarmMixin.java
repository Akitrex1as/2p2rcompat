package p2rcompat.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import p2rcompat.missile.Alarm;

/**
 * Galacticraft's display screen as an air-raid alarm: a screen on the map with a space dish nearby gives a full
 * redstone signal while a missile is headed for its area (Alarm decides which screens).
 */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.blocks.BlockScreen", remap = false)
public abstract class ScreenAlarmMixin extends Block {

    protected ScreenAlarmMixin() {
        super(null);
    }

    @Override
    public boolean canProvidePower(IBlockState state) {
        return true;
    }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return Alarm.signal(world, pos) ? 15 : 0;
    }

    @Override
    public boolean shouldCheckWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return false;
    }
}
