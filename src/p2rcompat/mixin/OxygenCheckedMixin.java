package p2rcompat.mixin;

import java.util.HashSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.OxygenChecked;

@Mixin(
   targets = {"micdoodle8.mods.galacticraft.core.util.OxygenUtil"},
   remap = false
)
public abstract class OxygenCheckedMixin {
   private static final String CHECKED = "Lmicdoodle8/mods/galacticraft/core/util/OxygenUtil;checked:Ljava/util/HashSet;";

   @Redirect(
      method = {"isInOxygenBlock", "isInOxygenAndThermalBlock", "checkTorchHasOxygen", "testContactWithBreathableAir"},
      at = {@At(
         value = "FIELD",
         target = "Lmicdoodle8/mods/galacticraft/core/util/OxygenUtil;checked:Ljava/util/HashSet;",
         opcode = 178
      )},
      require = 1,
      allow = 64
   )
   private static HashSet<?> p2rcompat$get() {
      return OxygenChecked.get();
   }

   @Redirect(
      method = {"isInOxygenBlock", "isInOxygenAndThermalBlock", "checkTorchHasOxygen"},
      at = {@At(
         value = "FIELD",
         target = "Lmicdoodle8/mods/galacticraft/core/util/OxygenUtil;checked:Ljava/util/HashSet;",
         opcode = 179
      )},
      require = 1,
      allow = 64
   )
   private static void p2rcompat$set(HashSet<?> var0) {
      OxygenChecked.set(var0);
   }
}
