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
        for (ResourceLocation rl : TEXTURES.values()) Minecraft.getMinecraft().getTextureManager().deleteTexture(rl);
        TEXTURES.clear();
        model = null;
        quads = null;
        base = null;
    }

    static IBakedModel cargoModel() {
        if (model == null) {
            model = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getModelManager().getModel(CARGO);
        }
        return model;
    }

    /** Draws the model at the current matrix: retextured for the warhead, or plain from the atlas without one. */
    static void draw(String warhead) {
        Minecraft mc = Minecraft.getMinecraft();
        ResourceLocation texture = warhead == null || warhead.isEmpty() ? null : texture(warhead);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        if (texture == null) {
            mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            buffer.begin(7, DefaultVertexFormats.ITEM);
            for (BakedQuad q : cargoModel().getQuads(null, null, 0L)) buffer.addVertexData(q.getVertexData());
            tessellator.draw();
            return;
        }
        mc.getTextureManager().bindTexture(texture);
        buffer.begin(7, DefaultVertexFormats.ITEM);
        for (int[] data : remapped()) buffer.addVertexData(data);
        tessellator.draw();
        mc.getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }

    /** The model's quads with UVs taken from the atlas sprite to the whole of our texture (ITEM format: 7 ints a vertex). */
    private static List<int[]> remapped() {
        if (quads == null) {
            List<int[]> list = new ArrayList<>();
            for (BakedQuad q : cargoModel().getQuads(null, null, 0L)) {
                TextureAtlasSprite s = q.getSprite();
                int[] data = q.getVertexData().clone();
                for (int v = 0; v < 4; v++) {
                    int i = v * 7 + 4;
                    float u = Float.intBitsToFloat(data[i]), w = Float.intBitsToFloat(data[i + 1]);
                    u = (u - s.getMinU()) / (s.getMaxU() - s.getMinU());
                    w = (w - s.getMinV()) / (s.getMaxV() - s.getMinV());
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
            rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("p2r_missile", new DynamicTexture(image));
        } catch (Exception e) {
            System.out.println("[2P2Rcompat] Текстура ракети для " + warhead + ": " + e);
            rl = null;
        }
        TEXTURES.put(warhead, rl);
        return rl;
    }

    private static BufferedImage base() throws java.io.IOException {
        if (base == null) {
            try (InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(CARGO_TEXTURE).getInputStream()) {
                base = TextureUtil.readBufferedImage(in);
            }
        }
        return base;
    }

    /** The TNT's side texture, nearest-neighbour scaled over the cargo bay. */
    private static void paintBay(BufferedImage image, String warhead) {
        Block block = Warheads.block(warhead);
        if (block == null) return;
        IBlockState state = block.getDefaultState();
        IBakedModel m = Minecraft.getMinecraft().getBlockRendererDispatcher().getModelForState(state);
        TextureAtlasSprite sprite = null;
        List<BakedQuad> side = m.getQuads(state, EnumFacing.NORTH, 0L);
        if (!side.isEmpty()) sprite = side.get(0).getSprite();
        if (sprite == null) sprite = m.getParticleTexture();
        if (sprite == null) return;
        // the atlas drops a still sprite's pixels once it is uploaded: read its PNG (an animation's first frame)
        BufferedImage tex = null;
        ResourceLocation name = new ResourceLocation(sprite.getIconName());
        ResourceLocation file = new ResourceLocation(name.getNamespace(), "textures/" + name.getPath() + ".png");
        try (InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(file).getInputStream()) {
            tex = TextureUtil.readBufferedImage(in);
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
