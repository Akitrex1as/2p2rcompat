package p2rcompat.mixin;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"galaxyspace.core.prefab.world.gen.WorldGenNaturalGas"},
   remap = false
)
public abstract class GasPocketSealMixin {
   @Redirect(
      method = {"generateOre"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;func_180501_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"
      )}
   )
   private boolean p2rcompat$sealed(World var1, BlockPos var2, IBlockState var3, int var4) {
      for (EnumFacing var8 : EnumFacing.values()) {
         BlockPos var9 = var2.func_177972_a(var8);
         if (var1.func_175667_e(var9) && var1.func_180495_p(var9).func_185904_a().func_76224_d()) {
            return false;
         }
      }

      return var1.func_180501_a(var2, var3, var4);
   }
}
