package p2rcompat.emissive;

import com.google.common.collect.ImmutableList;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.MinecraftForgeClient;

public final class EmissiveTextures {
   public static final BlockRenderLayer LAYER = BlockRenderLayer.CUTOUT_MIPPED;
   private static final int FULL_BRIGHT = 15728880;
   private static final int BLOCK_STRIDE = 7;
   private static final EnumFacing[] SIDES = new EnumFacing[]{
      null, EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST
   };
   private static final Map<String, String> EMISSIVE_NAMES = new ConcurrentHashMap<>();
   private static final Map<Block, Boolean> GLOWING_BLOCKS = new ConcurrentHashMap<>();
   private static final Map<String, Integer> LIGHT = new ConcurrentHashMap<>();

   private EmissiveTextures() {
   }

   public static List<ResourceLocation> collect(Iterable<String> var0, IResourceManager var1) {
      EMISSIVE_NAMES.clear();
      GLOWING_BLOCKS.clear();
      LIGHT.clear();
      HashMap var2 = new HashMap();
      ArrayList var3 = new ArrayList();

      for (String var5 : var0) {
         ResourceLocation var6 = new ResourceLocation(var5);
         String var7 = var6.func_110624_b();
         String var8 = (String)var2.get(var7);
         if (var8 == null) {
            var8 = readSuffix(var7, var1);
            var2.put(var7, var8);
         }

         if (!var8.isEmpty() && !var6.func_110623_a().endsWith(var8)) {
            String var9 = var6.func_110623_a() + var8;
            if (exists(new ResourceLocation(var7, "textures/" + var9 + ".png"), var1)) {
               EMISSIVE_NAMES.put(var5, var7 + ":" + var9);
               var3.add(new ResourceLocation(var7, var9));
               Integer var10 = readLight(new ResourceLocation(var7, "textures/" + var9 + ".png.mcmeta"), var1);
               if (var10 != null) {
                  LIGHT.put(var5, var10);
               }
            }
         }
      }

      System.out.println("[2P2Rcompat] Found " + var3.size() + " emissive textures");
      return var3;
   }

   private static String readSuffix(String var0, IResourceManager var1) {
      for (String var5 : new String[]{"optifine", "mcpatcher"}) {
         try {
            IResource var6 = var1.func_110536_a(new ResourceLocation(var0, var5 + "/emissive.properties"));

            String var8;
            try {
               Properties var7 = new Properties();
               var7.load(var6.func_110527_b());
               var8 = var7.getProperty("suffix.emissive", "").trim();
            } catch (Throwable var10) {
               if (var6 != null) {
                  try {
                     var6.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (var6 != null) {
               var6.close();
            }

            return var8;
         } catch (IOException var11) {
         }
      }

      return "";
   }

   private static Integer readLight(ResourceLocation var0, IResourceManager var1) {
      try {
         IResource var2 = var1.func_110536_a(var0);

         Integer var6;
         label56: {
            try {
               Scanner var3 = new Scanner(var2.func_110527_b(), "UTF-8").useDelimiter("\\A");
               String var4 = var3.hasNext() ? var3.next() : "";
               Matcher var5 = Pattern.compile("\"emissive\"\\s*:\\s*\\{[^}]*\"light\"\\s*:\\s*(\\d+)").matcher(var4);
               if (var5.find()) {
                  var6 = Math.max(0, Math.min(15, Integer.parseInt(var5.group(1))));
                  break label56;
               }
            } catch (Throwable var8) {
               if (var2 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (var2 != null) {
               var2.close();
            }

            return null;
         }

         if (var2 != null) {
            var2.close();
         }

         return var6;
      } catch (RuntimeException | IOException var9) {
         return null;
      }
   }

   private static boolean exists(ResourceLocation var0, IResourceManager var1) {
      try {
         IResource var2 = var1.func_110536_a(var0);

         boolean var3;
         try {
            var3 = true;
         } catch (Throwable var6) {
            if (var2 != null) {
               try {
                  var2.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (var2 != null) {
            var2.close();
         }

         return var3;
      } catch (IOException var7) {
         return false;
      }
   }

   public static boolean needsPass(Block var0, BlockRenderLayer var1) {
      return var1 == LAYER && hasEmissive(var0);
   }

   public static IBakedModel wrap(IBlockState var0, IBakedModel var1) {
      return (IBakedModel)(MinecraftForgeClient.getRenderLayer() == LAYER && hasEmissive(var0.func_177230_c()) ? new EmissiveModel(var1, var0) : var1);
   }

   private static boolean hasEmissive(Block var0) {
      if (EMISSIVE_NAMES.isEmpty()) {
         return false;
      } else {
         Boolean var1 = GLOWING_BLOCKS.get(var0);
         if (var1 == null) {
            var1 = scan(var0);
            GLOWING_BLOCKS.put(var0, var1);
         }

         return var1;
      }
   }

   private static boolean scan(Block var0) {
      BlockRendererDispatcher var1 = Minecraft.func_71410_x().func_175602_ab();
      BlockRenderLayer var2 = MinecraftForgeClient.getRenderLayer();

      boolean var6;
      try {
         ImmutableList var3 = var0.func_176194_O().func_177619_a();
         Iterator var4 = var3.iterator();

         IBlockState var5;
         do {
            if (!var4.hasNext()) {
               return false;
            }

            var5 = (IBlockState)var4.next();
         } while (var5.func_185901_i() != EnumBlockRenderType.MODEL || !hasEmissive(var0, var5, var1.func_184389_a(var5)));

         var6 = true;
      } finally {
         ForgeHooksClient.setRenderLayer(var2);
      }

      return var6;
   }

   private static boolean hasEmissive(Block var0, IBlockState var1, IBakedModel var2) {
      for (BlockRenderLayer var6 : BlockRenderLayer.values()) {
         if (var0.canRenderInLayer(var1, var6)) {
            ForgeHooksClient.setRenderLayer(var6);

            for (EnumFacing var10 : SIDES) {
               try {
                  for (BakedQuad var12 : var2.func_188616_a(var1, var10, 0L)) {
                     if (emissiveSprite(var12.func_187508_a()) != null) {
                        return true;
                     }
                  }
               } catch (RuntimeException var13) {
               }
            }
         }
      }

      return false;
   }

   private static TextureAtlasSprite emissiveSprite(TextureAtlasSprite var0) {
      if (var0 == null) {
         return null;
      } else {
         String var1 = EMISSIVE_NAMES.get(var0.func_94215_i());
         return var1 == null ? null : Minecraft.func_71410_x().func_147117_R().func_110572_b(var1);
      }
   }

   static BakedQuad emissiveQuad(BakedQuad var0) {
      TextureAtlasSprite var1 = var0.func_187508_a();
      TextureAtlasSprite var2 = emissiveSprite(var1);
      if (var2 == null) {
         return null;
      } else {
         VertexFormat var3 = var0.getFormat();
         int var4 = var3.func_181719_f();
         int var5 = var3.func_177344_b(0) / 4;
         int[] var6 = var0.func_178209_a();
         int[] var7 = new int[28];
         Integer var8 = LIGHT.get(var1.func_94215_i());
         int var9 = var8 == null ? FULL_BRIGHT : var8 * 16 << 16 | var8 * 16;

         for (int var10 = 0; var10 < 4; var10++) {
            int var11 = var10 * var4;
            int var12 = var10 * BLOCK_STRIDE;
            var7[var12] = var6[var11];
            var7[var12 + 1] = var6[var11 + 1];
            var7[var12 + 2] = var6[var11 + 2];
            var7[var12 + 3] = -1;
            var7[var12 + 4] = Float.floatToRawIntBits(var2.func_94214_a((double)var1.func_188537_a(Float.intBitsToFloat(var6[var11 + var5]))));
            var7[var12 + 5] = Float.floatToRawIntBits(var2.func_94207_b((double)var1.func_188536_b(Float.intBitsToFloat(var6[var11 + var5 + 1]))));
            var7[var12 + 6] = var9;
         }

         return new BakedQuad(var7, -1, var0.func_178210_d(), var2, false, DefaultVertexFormats.field_176600_a);
      }
   }
}
