package p2rcompat.mixin;

import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.missile.Defence;

/** Remembers where display screens stand (Defence): a radar's chunk is loaded when a missile falls near it. */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.tile.TileEntityScreen", remap = false)
public abstract class DefenceScreenMixin {

    @Inject(method = "onLoad", at = @At("TAIL"))
    private void p2rcompat$note(CallbackInfo ci) {
        TileEntity self = (TileEntity) (Object) this;
        Defence.note(self.func_145831_w(), self.func_174877_v(), Defence.SCREEN);
    }
}
