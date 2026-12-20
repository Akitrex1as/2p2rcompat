package p2rcompat.mixin.early;

import net.coderbot.iris.gl.state.FogMode;
import net.coderbot.iris.gl.uniform.DynamicUniformHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.shader.GameFog;

/** Demonica (shaders, optional): every shader program can ask for the game's fog, see {@link GameFog}. */
@Mixin(targets = "net.coderbot.iris.uniforms.FogUniforms", remap = false)
public abstract class ShaderFogMixin {

    @Inject(method = "addFogUniforms", at = @At("RETURN"), require = 0)
    private static void p2rcompat$addGameFog(DynamicUniformHolder uniforms, FogMode mode, CallbackInfo ci) {
        GameFog.addTo(uniforms);
    }
}
