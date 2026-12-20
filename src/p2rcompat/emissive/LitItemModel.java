package p2rcompat.emissive;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import p2rcompat.shader.PlanetSky;
import p2rcompat.shader.Shaders;

import java.util.ArrayList;
import java.util.List;

/**
 * LitModel for items in a hand, on the ground or in a frame. The faces with light of their own come without the direction
 * they look in; the game does without it, but shaders turned such gems black. Here they get the direction and the glow mark.
 */
public final class LitItemModel extends WrappedModel {

    private static final int STRIDE = EmissiveTextures.BLOCK_STRIDE;

    private LitItemModel(IBakedModel model) {
        super(model);
    }

    public static IBakedModel wrap(IBakedModel model) {
        return PlanetSky.readsGlowMarks() && Shaders.drawsItems() ? new LitItemModel(model) : model;
    }

    @Override
    public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
        List<BakedQuad> quads = new ArrayList<>();
        for (BakedQuad quad : model.getQuads(state, side, rand)) {
            int level = LitModel.level(quad);
            quads.add(level > 0 ? marked(quad, level) : quad);
        }
        return quads;
    }

    /** In the vertex format of items, where the direction stands in place of the light. */
    private static BakedQuad marked(BakedQuad quad, int level) {
        int[] data = quad.getVertexData().clone();
        int normal = normal(data);
        for (int vertex = 0; vertex < 4; vertex++) {
            int at = vertex * STRIDE;
            data[at + 3] = EmissiveTextures.glowMark(level) | data[at + 3] & 0xFFFFFF;
            data[at + 6] = normal;
        }
        return new BakedQuad(data, quad.getTintIndex(), quad.getFace(), quad.getSprite(), quad.shouldApplyDiffuseLighting(),
                DefaultVertexFormats.ITEM);
    }

    /** At right angles to both diagonals of the face, packed as three signed bytes. */
    private static int normal(int[] data) {
        float ax = between(data, 1, 3, 0), ay = between(data, 1, 3, 1), az = between(data, 1, 3, 2);
        float bx = between(data, 0, 2, 0), by = between(data, 0, 2, 1), bz = between(data, 0, 2, 2);
        float x = by * az - bz * ay, y = bz * ax - bx * az, z = bx * ay - by * ax;
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        if (length == 0) {
            return 127 << 8;   // up
        }
        return pack(x / length) | pack(y / length) << 8 | pack(z / length) << 16;
    }

    private static float between(int[] data, int from, int to, int axis) {
        return Float.intBitsToFloat(data[to * STRIDE + axis]) - Float.intBitsToFloat(data[from * STRIDE + axis]);
    }

    private static int pack(float value) {
        return Math.round(value * 127) & 0xFF;
    }
}
