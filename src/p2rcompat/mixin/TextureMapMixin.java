package p2rcompat.mixin;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import p2rcompat.SnowStepsRender;
import p2rcompat.emissive.EmissiveTextures;

import java.util.ArrayList;
import java.util.Map;

/**
 * Adds sprites that no block model asks for to the block atlas, just before it is stitched: the emissive textures of
 * resource packs (EmissiveTextures) and the snow dripping down the sides of stairs and slabs (SnowStepsRender).
 */
@Mixin(value = TextureMap.class, remap = false)
public abstract class TextureMapMixin {

    /** mapRegisteredSprites */
    @Shadow
    @Final
    private Map<String, TextureAtlasSprite> field_110574_e;

    /** basePath: "textures" for the block and item atlas; mods have atlases of their own. */
    @Shadow
    @Final
    private String field_94254_c;

    /** registerSprite */
    @Shadow
    public abstract TextureAtlasSprite func_174942_a(ResourceLocation location);

    @Inject(method = "func_110571_b", at = @At("HEAD"))
    private void p2rcompat$stitchEmissiveTextures(IResourceManager resources, CallbackInfo ci) {
        if (!"textures".equals(field_94254_c)) {
            return;
        }
        // a copy: registering a sprite changes the map
        for (ResourceLocation emissive : EmissiveTextures.collect(new ArrayList<>(field_110574_e.keySet()), resources)) {
            func_174942_a(emissive);
        }
        func_174942_a(SnowStepsRender.DRIP);
    }
}
