package p2rcompat.mixin;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// In this pack a light spacesuit only protects from vacuum, so solar radiation still matters until the heavy suit.
@Mixin(targets = "asmodeuscore.core.event.AsmodeusEvent", remap = false)
public abstract class RadiationArmorMixin {

    // The longest Apollo moonwalk lasted about 7.6 hours of a 709 hour lunar day. The Moon's day here is 192000 ticks,
    // so that is about 2060 ticks to reach the danger line at 54: one step every 38 ticks instead of every 20.
    @ModifyConstant(method = "doRadiatoinForEntity", constant = @Constant(intValue = 20, ordinal = 0))
    private int p2rcompat$slowerRadiation(int ticksPerStep) {
        return 38;
    }

    @Inject(method = "getRadiationArmor", at = @At("HEAD"), cancellable = true)
    private static void p2rcompat$lightSuitIsNotEnough(EntityPlayerMP player, float level, CallbackInfoReturnable<Boolean> cir) {
        for (ItemStack armor : player.field_71071_by.field_70460_b) {
            if (!armor.func_190926_b() && armor.func_77973_b().getClass().getName().endsWith("ItemSpaceSuitLight")) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
