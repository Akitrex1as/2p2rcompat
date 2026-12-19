package p2rcompat.mixin;

import java.util.ArrayList;
import java.util.Map;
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
import p2rcompat.emissive.EmissiveTextures;

@Mixin(
   value = {TextureMap.class},
   remap = false
)
public abstract class TextureMapMixin {
   @Shadow
   @Final
   private Map<String, TextureAtlasSprite> field_110574_e;
   @Shadow
   @Final
   private String field_94254_c;

   @Shadow
   public abstract TextureAtlasSprite func_174942_a(ResourceLocation var1);

   @Inject(
      method = {"func_110571_b"},
      at = {@At("HEAD")}
   )
   private void p2rcompat$stitchEmissiveTextures(IResourceManager var1, CallbackInfo var2) {
      if ("textures".equals(this.field_94254_c)) {
         for (ResourceLocation var4 : EmissiveTextures.collect(new ArrayList<>(this.field_110574_e.keySet()), var1)) {
            this.func_174942_a(var4);
         }
         this.func_174942_a(p2rcompat.SnowStepsRender.DRIP);
      }
   }
}
