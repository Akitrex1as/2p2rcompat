package p2rcompat.mixin;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"galaxyspace.systems.TauCetiSystem.planets.tauceti_f.blocks.TauCeti_F_Corals"},
   remap = false
)
public abstract class TauCetiCoralMixin {
   @Inject(
      method = {"func_180660_a"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p2rcompat$dropSelf(IBlockState var1, Random var2, int var3, CallbackInfoReturnable<Item> var4) {
      var4.setReturnValue(Item.func_150898_a((Block)this));
   }

   @Inject(
      method = {"func_180651_a"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void p2rcompat$keepType(IBlockState var1, CallbackInfoReturnable<Integer> var2) {
      var2.setReturnValue(((Block)this).func_176201_c(var1));
   }
}
