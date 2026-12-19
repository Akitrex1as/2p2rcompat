package p2rcompat.mixin;

import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import p2rcompat.FrostPixels;

/** Window frost in pixels: OreLib reads DS' shader source from DS' jar, ours instead (FrostPixels). */
@Mixin(targets = "org.orecruncher.lib.gfx.shaders.ShaderProgram", remap = false)
public abstract class DSFrostShaderMixin {

    @Redirect(method = "initialize(Lnet/minecraft/util/ResourceLocation;Lnet/minecraft/util/ResourceLocation;)V",
            at = @At(value = "INVOKE",
                    target = "Lorg/orecruncher/lib/io/Streams;readResourceAsString(Lnet/minecraft/util/ResourceLocation;)Ljava/lang/String;"),
            require = 0)
    private String p2rcompat$frostSource(ResourceLocation res) throws Exception {
        return FrostPixels.source(res);
    }
}
