package p2rcompat.emissive;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.ForgeHooksClient;

final class EmissiveModel implements IBakedModel {
   private final IBakedModel model;
   private final IBlockState state;
   private final boolean drawsInLayer;

   EmissiveModel(IBakedModel var1, IBlockState var2) {
      this.model = var1;
      this.state = var2;
      this.drawsInLayer = var2.func_177230_c().canRenderInLayer(var2, EmissiveTextures.LAYER);
   }

   public List<BakedQuad> func_188616_a(IBlockState var1, EnumFacing var2, long var3) {
      Block var5 = this.state.func_177230_c();
      ArrayList var6 = new ArrayList();

      try {
         for (BlockRenderLayer var10 : BlockRenderLayer.values()) {
            if (var5.canRenderInLayer(this.state, var10)) {
               ForgeHooksClient.setRenderLayer(var10);

               for (BakedQuad var12 : this.model.func_188616_a(var1, var2, var3)) {
                  if (var10 == EmissiveTextures.LAYER) {
                     var6.add(var12);
                  }

                  BakedQuad var13 = EmissiveTextures.emissiveQuad(var12);
                  if (var13 != null) {
                     var6.add(var13);
                  }
               }
            }
         }
      } finally {
         ForgeHooksClient.setRenderLayer(EmissiveTextures.LAYER);
      }

      return var6;
   }

   public boolean func_177555_b() {
      return this.drawsInLayer && this.model.func_177555_b();
   }

   public boolean isAmbientOcclusion(IBlockState var1) {
      return this.drawsInLayer && this.model.isAmbientOcclusion(var1);
   }

   public boolean func_177556_c() {
      return this.model.func_177556_c();
   }

   public boolean func_188618_c() {
      return this.model.func_188618_c();
   }

   public TextureAtlasSprite func_177554_e() {
      return this.model.func_177554_e();
   }

   public ItemCameraTransforms func_177552_f() {
      return this.model.func_177552_f();
   }

   public ItemOverrideList func_188617_f() {
      return this.model.func_188617_f();
   }
}
