package p2rcompat.mixin;

import micdoodle8.mods.galacticraft.core.util.JavaUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.TimeCommand;

@Mixin(
   targets = {"asmodeuscore.core.astronomy.dimension.world.worldengine.WE_WorldProviderSpace"},
   remap = false
)
public abstract class WorldEngineTimeMixin {
   @Redirect(
      method = {"getWorldTime"},
      at = {@At(
         value = "INVOKE",
         target = "Lmicdoodle8/mods/galacticraft/core/util/JavaUtil;isCalledBy(Ljava/lang/Class;)Z"
      )}
   )
   private boolean p2rcompat$timeCommand(JavaUtil var1, Class<?> var2) {
      return TimeCommand.running();
   }
}
