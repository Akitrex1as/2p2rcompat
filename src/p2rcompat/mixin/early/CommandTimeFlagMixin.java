package p2rcompat.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.TimeCommand;

@Mixin(
   targets = {"net.minecraft.command.CommandTime"},
   remap = false
)
public abstract class CommandTimeFlagMixin {
   @Inject(
      method = {"func_184881_a"},
      at = {@At("HEAD")}
   )
   private void p2rcompat$start(CallbackInfo var1) {
      TimeCommand.set(true);
   }

   @Inject(
      method = {"func_184881_a"},
      at = {@At("RETURN")}
   )
   private void p2rcompat$end(CallbackInfo var1) {
      TimeCommand.set(false);
   }
}
