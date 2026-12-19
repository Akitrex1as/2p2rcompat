package p2rcompat.missile;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

/**
 * How a missile looks: Galacticraft's cargo rocket model with the warhead's TNT painted over the cargo bay (the chest on
 * the cargo rocket's texture). Each warhead gets its own 512x512 texture, made on first sight from the cargo rocket's
 * texture and the TNT block's side texture; the model's quads are drawn with their UVs moved from the block atlas to
 * that texture. Without a warhead it is the plain cargo rocket.
 */
final class MissileLook {

    static final ModelResourceLocation CARGO = new ModelResourceLocation("galacticraftplanets:rocket_cargo", "inventory");
    private static final ResourceLocation CARGO_TEXTURE = new ResourceLocation("galacticraftplanets", "textures/blocks/cargo_rocket.png");
    private static final int SIZE = 512;
    /** The chest on the 1024-pixel cargo texture, scaled to SIZE. */
    private static final int BAY_X = 168, BAY_Y = 315, BAY_SIZE = 197;

    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    private static IBakedModel model;
    private static List<int[]> quads;
    private static BufferedImage base;

    private MissileLook() {
    }

    /** Forgets everything after a resource reload (the atlas and the models are new). */
    static void reset() {
        for (ResourceLocation rl : TEXTURES.values()) Minecraft.func_71410_x().func_110434_K().func_147645_c(rl);
        TEXTURES.clear();
        model = null;
        quads = null;
        base = null;
    }

    static IBakedModel cargoModel() {
        if (model == null) {
            model = Minecraft.func_71410_x().func_175599_af().func_175037_a().func_178083_a().func_174953_a(CARGO);
        }
        return model;
    }

    /** Draws the model at the current matrix: retextured for the warhead, or plain from the atlas without one. */
    static void draw(String warhead) {
        Minecraft mc = Minecraft.func_71410_x();
        ResourceLocation texture = warhead == null || warhead.isEmpty() ? null : texture(warhead);
        Tessellator tessellator = Tessellator.func_178181_a();
        BufferBuilder buffer = tessellator.func_178180_c();
        if (texture == null) {
            mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
            buffer.func_181668_a(7, DefaultVertexFormats.field_176599_b);
            for (BakedQuad q : cargoModel().func_188616_a(null, null, 0L)) buffer.func_178981_a(q.func_178209_a());
            tessellator.func_78381_a();
            return;
        }
        mc.func_110434_K().func_110577_a(texture);
        buffer.func_181668_a(7, DefaultVertexFormats.field_176599_b);
        for (int[] data : remapped()) buffer.func_178981_a(data);
        tessellator.func_78381_a();
        mc.func_110434_K().func_110577_a(TextureMap.field_110575_b);
    }

    /** The model's quads with UVs taken from the atlas sprite to the whole of our texture (ITEM format: 7 ints a vertex). */
    private static List<int[]> remapped() {
        if (quads == null) {
            List<int[]> list = new ArrayList<>();
            for (BakedQuad q : cargoModel().func_188616_a(null, null, 0L)) {
                TextureAtlasSprite s = q.func_187508_a();
                int[] data = q.func_178209_a().clone();
                for (int v = 0; v < 4; v++) {
                    int i = v * 7 + 4;
                    float u = Float.intBitsToFloat(data[i]), w = Float.intBitsToFloat(data[i + 1]);
                    u = (u - s.func_94209_e()) / (s.func_94212_f() - s.func_94209_e());
                    w = (w - s.func_94206_g()) / (s.func_94210_h() - s.func_94206_g());
                    data[i] = Float.floatToRawIntBits(u);
                    data[i + 1] = Float.floatToRawIntBits(w);
                }
                list.add(data);
            }
            quads = list;
        }
        return quads;
    }

    private static ResourceLocation texture(String warhead) {
        ResourceLocation rl = TEXTURES.get(warhead);
        if (rl != null || TEXTURES.containsKey(warhead)) return rl;
        try {
            BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(base(), 0, 0, SIZE, SIZE, null);
            g.dispose();
            paintBay(image, warhead);
            rl = Minecraft.func_71410_x().func_110434_K().func_110578_a("p2r_missile", new DynamicTexture(image));
        } catch (Exception e) {
            System.out.println("[2P2Rcompat] Текстура ракети для " + warhead + ": " + e);
            rl = null;
        }
        TEXTURES.put(warhead, rl);
        return rl;
    }

    private static BufferedImage base() throws java.io.IOException {
        if (base == null) {
            try (InputStream in = Minecraft.func_71410_x().func_110442_L().func_110536_a(CARGO_TEXTURE).func_110527_b()) {
                base = TextureUtil.func_177053_a(in);
            }
        }
        return base;
    }

    /** The TNT's side texture, nearest-neighbour scaled over the cargo bay. */
    private static void paintBay(BufferedImage image, String warhead) {
        Block block = Warheads.block(warhead);
        if (block == null) return;
        IBlockState state = block.func_176223_P();
        IBakedModel m = Minecraft.func_71410_x().func_175602_ab().func_184389_a(state);
        TextureAtlasSprite sprite = null;
        List<BakedQuad> side = m.func_188616_a(state, EnumFacing.NORTH, 0L);
        if (!side.isEmpty()) sprite = side.get(0).func_187508_a();
        if (sprite == null) sprite = m.func_177554_e();
        if (sprite == null) return;
        // the atlas drops a still sprite's pixels once it is uploaded: read its PNG (an animation's first frame)
        BufferedImage tex = null;
        ResourceLocation name = new ResourceLocation(sprite.func_94215_i());
        ResourceLocation file = new ResourceLocation(name.func_110624_b(), "textures/" + name.func_110623_a() + ".png");
        try (InputStream in = Minecraft.func_71410_x().func_110442_L().func_110536_a(file).func_110527_b()) {
            tex = TextureUtil.func_177053_a(in);
        } catch (Exception e) {
            System.out.println("[2P2Rcompat] Текстура боєголовки " + file + ": " + e);
        }
        if (tex == null) return;
        int w = tex.getWidth(), h = Math.min(tex.getHeight(), w);
        for (int y = 0; y < BAY_SIZE; y++) {
            for (int x = 0; x < BAY_SIZE; x++) {
                int argb = tex.getRGB(x * w / BAY_SIZE, y * h / BAY_SIZE);
                image.setRGB(BAY_X + x, BAY_Y + y, argb | 0xFF000000);
            }
        }
    }
}
