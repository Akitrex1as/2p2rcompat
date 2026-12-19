package p2rcompat.mixin;

import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.missile.Defence;

/** Remembers where space dishes stand (Defence): a radar needs its dish loaded when a missile falls near it. */
@Mixin(targets = "micdoodle8.mods.galacticraft.core.tile.TileEntityDish", remap = false)
public abstract class DefenceDishMixin {

    @Inject(method = "update", at = @At("HEAD"))
    private void p2rcompat$note(CallbackInfo ci) {
        TileEntity self = (TileEntity) (Object) this;
        Defence.noteTicking(self.getWorld(), self.getPos(), Defence.DISH);
    }
}
