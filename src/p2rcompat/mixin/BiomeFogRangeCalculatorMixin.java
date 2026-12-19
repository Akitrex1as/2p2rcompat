package p2rcompat.mixin;

import org.orecruncher.dsurround.client.handlers.fog.BiomeFogRangeCalculator;
import org.orecruncher.dsurround.client.weather.Weather;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(
   value = {BiomeFogRangeCalculator.class},
   remap = false
)
public abstract class BiomeFogRangeCalculatorMixin {
   @Unique
   private static final float p2rcompat$STRONG_FROM = 0.5F;
   @Unique
   private static final float p2rcompat$STRONGEST = 0.625F;
   @Unique
   private static final float p2rcompat$STORM_SCALE = 0.06F;

   @ModifyConstant(
      method = {"calculate"},
      constant = {@Constant(
         floatValue = 0.9F
      )},
      require = 1
   )
   private float p2rcompat$thickenStrongStorm(float var1) {
      float var2 = Weather.getIntensityLevel();
      if (var2 <= p2rcompat$STRONG_FROM) {
         return var1;
      } else {
         float var3 = Math.min((var2 - p2rcompat$STRONG_FROM) / (p2rcompat$STRONGEST - p2rcompat$STRONG_FROM), 1.0F);
         float var4 = 1.0F - var1 * var2;
         float var5 = var4 + (p2rcompat$STORM_SCALE - var4) * var3;
         return (1.0F - var5) / var2;
      }
   }
}
