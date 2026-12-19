package p2rcompat.mixin;

import jeresources.entry.VillagerEntry;
import jeresources.registry.VillagerRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.AlienTrades;

// JER only reads Forge's villager professions, and Galacticraft's alien keeps its trades to itself.
@Mixin(targets = "jeresources.util.VillagersHelper", remap = false)
public abstract class VillagersHelperMixin {

    @Inject(method = "initRegistry", at = @At("RETURN"))
    private static void p2rcompat$addAlien(VillagerRegistry registry, CallbackInfo ci) {
        registry.addVillagerEntry(new VillagerEntry(AlienTrades.NAME, 0, 0, AlienTrades.levels()));
    }
}
