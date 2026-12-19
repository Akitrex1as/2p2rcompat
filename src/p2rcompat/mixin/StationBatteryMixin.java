package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.missile.Rules;

/**
 * The mission control station guides combat missiles with its own energy (Rules.GUIDANCE): its battery is made big
 * enough for the heaviest warhead, and slow to charge, so launches in a row are limited by the base's power.
 */
@Mixin(targets = "igentuman.galacticresearch.common.tile.TileMissionControlStation", remap = false)
public abstract class StationBatteryMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void p2rcompat$battery(CallbackInfo ci) {
        TileBaseElectricBlock self = (TileBaseElectricBlock) (Object) this;
        self.storage.setCapacity(Rules.STATION_CAPACITY);
        self.storage.setMaxReceive(Rules.STATION_INPUT);
    }
}
