package p2rcompat.mixin;

import asmodeuscore.core.handler.ProviderFogHandler;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {ProviderFogHandler.class},
   remap = false
)
public abstract class ProviderFogHandlerMixin {
   @Unique
   private static Vec3d p2rcompat$color;

   @Inject(
      method = {"getFogBlendColour"},
      at = {@At("HEAD")}
   )
   private static void p2rcompat$resetColor(CallbackInfoReturnable<Vec3d> var0) {
      p2rcompat$color = null;
   }

   @Redirect(
      method = {"getFogBlendColour"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/WorldProvider;func_76562_b(FF)Lnet/minecraft/util/math/Vec3d;"
      )}
   )
   private static Vec3d p2rcompat$reuseColor(WorldProvider var0, float var1, float var2) {
      if (p2rcompat$color == null) {
         p2rcompat$color = var0.func_76562_b(var1, var2);
      }

      return p2rcompat$color;
   }
}
