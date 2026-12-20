package p2rcompat.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import p2rcompat.shader.PlanetSky;

import java.nio.file.Path;

/**
 * Demonica (shaders, optional): load the pack with our programs for other planets and use them there, see
 * {@link PlanetSky}. Without Demonica this class is skipped.
 */
@Mixin(targets = "net.coderbot.iris.Iris", remap = false)
public abstract class ShaderPackMixin {

    @ModifyArg(method = "loadExternalShaderpack", index = 0, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/coderbot/iris/shaderpack/ShaderPack;<init>(Ljava/nio/file/Path;Ljava/util/Map;Ljava/lang/Iterable;)V"))
    private static Path p2rcompat$addPlanetSkies(Path pack) {
        return PlanetSky.prepare(pack);
    }

    @ModifyArg(method = "createPipeline", index = 0, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/coderbot/iris/shaderpack/ShaderPack;getProgramSet(Ljava/lang/String;)Lnet/coderbot/iris/shaderpack/ProgramSet;"))
    private static String p2rcompat$pickPrograms(String world) {
        return PlanetSky.programsFor(world);
    }
}
