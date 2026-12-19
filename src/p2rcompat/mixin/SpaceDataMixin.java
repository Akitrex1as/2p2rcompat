package p2rcompat.mixin;

import asmodeuscore.core.astronomy.SpaceData;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {SpaceData.class},
   remap = false
)
public abstract class SpaceDataMixin {
   @Unique
   private static int p2rcompat$lastBodyCount = -1;

   @Inject(
      method = {"refreshGalaxies"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void p2rcompat$skipUnchangedRefresh(CallbackInfo var0) {
      int var1 = SpaceData.getRegisteredCelestialBodies().size()
         + GalaxyRegistry.getPlanets().size()
         + GalaxyRegistry.getMoons().size()
         + GalaxyRegistry.getSatellites().size();
      if (var1 == p2rcompat$lastBodyCount) {
         var0.cancel();
      } else {
         p2rcompat$lastBodyCount = var1;
      }
   }
}
