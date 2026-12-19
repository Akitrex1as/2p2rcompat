package p2rcompat.mixin;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.SnowSteps;
import snownee.snow.SnowTile;

/**
 * Snow Real Magic keeps the block under the snow (stairs, a fence, a slab...) in a tile entity and draws it together
 * with the snow. When that tile entity's data reaches the client it only stores it and does not redraw the block, so a
 * section Nothirium rebuilt as soon as the snow appeared keeps showing bare snow until something else redraws it.
 * Redraw the block once the data is in.
 */
@Mixin(targets = "snownee.snow.SnowTile", remap = false)
public abstract class SnowTileRedrawMixin {

    @Inject(method = {"onDataPacket", "handleUpdateTag"}, at = @At("TAIL"))
    private void p2rcompat$redraw(CallbackInfo ci) {
        TileEntity tile = (TileEntity) (Object) this;
        World world = tile.func_145831_w();
        BlockPos pos = tile.func_174877_v();
        if (world != null && world.field_72995_K && pos != null) {
            world.func_175704_b(pos, pos);
        }
    }

    /** A block change already put the snow in, taken as opaque until now (SnowSteps): light it if it is not. */
    @Inject(method = "onDataPacket", at = @At("TAIL"))
    private void p2rcompat$relight(CallbackInfo ci) {
        TileEntity tile = (TileEntity) (Object) this;
        World world = tile.func_145831_w();
        if (world != null && world.field_72995_K) {
            SnowSteps.received(world, tile.func_174877_v(), ((SnowTile) (Object) this).getState());
        }
    }
}
