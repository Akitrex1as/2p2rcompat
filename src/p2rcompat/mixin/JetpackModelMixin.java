package p2rcompat.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.JetpackFx;

/** Hands the jetpack's frame to JetpackFx right after AsmodeusCore's armor model has drawn the body part. */
@Mixin(targets = "asmodeuscore.core.client.render.ModelOBJArmor", remap = false)
public abstract class JetpackModelMixin {

    @Inject(method = "func_78088_a", at = @At(value = "INVOKE", target = "Lasmodeuscore/core/client/render/ModelOBJArmor;partBody()V", shift = At.Shift.AFTER))
    private void p2rcompat$jetpackFx(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
                                     float headPitch, float scale, CallbackInfo ci) {
        JetpackFx.afterBody(this, entity, age);
    }
}
