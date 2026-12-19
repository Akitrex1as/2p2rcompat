package p2rcompat.mixin;

import igentuman.galacticresearch.sky.body.Researchable;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import p2rcompat.DeepSky;

@Mixin(
   targets = {"igentuman.galacticresearch.sky.SkyModel"},
   remap = false
)
public abstract class DeepSkyMixin {
   @Inject(
      method = {"getCurrentSystemBodies"},
      at = {@At("RETURN")}
   )
   private void p2rcompat$deepSky(int var1, CallbackInfoReturnable<List<Researchable>> var2) {
      String[] var3 = DeepSky.visibleFrom(var1);
      List var4 = (List)var2.getReturnValue();
      if (var3 != null && var4 != null) {
         for (String var8 : var3) {
            Researchable var9 = Researchable.get(var8);
            if (var9 != null && !var4.contains(var9)) {
               var4.add(var9);
            }
         }
      }
   }
}
