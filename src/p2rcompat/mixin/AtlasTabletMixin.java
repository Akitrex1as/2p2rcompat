package p2rcompat.mixin;

import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import p2rcompat.AtlasTablet;

/**
 * Every texture Antique Atlas draws (the book, its frame, the biome tiles, markers) is bound in AtlasRenderHelper.
 * Once the player has flown (AtlasTablet.active) the textures that have a tablet version are drawn from it.
 */
@Mixin(targets = "hunternif.mc.atlas.util.AtlasRenderHelper", remap = false)
public abstract class AtlasTabletMixin {

    @ModifyArg(method = {"drawTexturedRect", "drawAutotileCorner"}, require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureManager;func_110577_a(Lnet/minecraft/util/ResourceLocation;)V"))
    private static ResourceLocation p2rcompat$tablet(ResourceLocation loc) {
        return AtlasTablet.swap(loc);
    }
}
