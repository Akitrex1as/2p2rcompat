package p2rcompat.mixin;

import org.orecruncher.dsurround.client.handlers.fog.BiomeFogRangeCalculator;
import org.orecruncher.dsurround.client.weather.Weather;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Dynamic Surroundings scales the view distance in a dust storm by 1 - 0.9 * rain, which leaves 44% of it even in the
 * heaviest storm. From the 0.5 intensity level up to the heaviest, 0.625, the fog now closes in to about what a storm on
 * Mars shows.
 */
@Mixin(value = BiomeFogRangeCalculator.class, remap = false)
public abstract class BiomeFogRangeCalculatorMixin {

    /** Intensity from which the fog gets thicker than before. */
    @Unique
    private static final float p2rcompat$STRONG_FROM = 0.5F;
    /** The heaviest intensity Dynamic Surroundings has. */
    @Unique
    private static final float p2rcompat$STRONGEST = 0.625F;
    /** Part of the view distance left in the heaviest storm. */
    @Unique
    private static final float p2rcompat$STORM_SCALE = 0.06F;

    /** Takes the mod's factor (0.9) and returns the one that gives the wanted scale in its own formula. */
    @ModifyConstant(method = "calculate", constant = @Constant(floatValue = 0.9F), require = 1)
    private float p2rcompat$thickenStrongStorm(float impact) {
        float rain = Weather.getIntensityLevel();
        if (rain <= p2rcompat$STRONG_FROM) {
            return impact;
        }
        float t = Math.min((rain - p2rcompat$STRONG_FROM) / (p2rcompat$STRONGEST - p2rcompat$STRONG_FROM), 1.0F);
        float scale = 1.0F - impact * rain;
        float target = scale + (p2rcompat$STORM_SCALE - scale) * t;
        return (1.0F - target) / rain;
    }
}
