package p2rcompat;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

/**
 * Snow on the plants standing in Snow Real Magic's snow (user request, 2026-12-07): a white pixel on every upper edge
 * of the plant's texture, so each leaf and petal carries a little snow, and snow over the whole of a face looking up.
 * Made from the plant's own model and texture, so it fits any plant SRM takes. SnowStepsRender draws it.
 */
final class PlantSnow {

    /** Snow sits this far in front of the face it lies on. */
    private static final float OUT = 0.002F;
    /** The snow texture's texel used for the snow. */
    private static final int SNOW_TEXEL = 5;
    private static final Map<BakedQuad, List<BakedQuad>> CAPS = new ConcurrentHashMap<>();
    /** Per sprite name: which of its 16x16 cells are solid, null when the texture could not be read. */
    private static final Map<String, boolean[]> SOLID = new ConcurrentHashMap<>();
    private static final boolean[] NONE = new boolean[0];

    private PlantSnow() {
    }

    static void clear() {
        CAPS.clear();
        SOLID.clear();
    }

    /** The snow quads for the plant's model at pos (the model's variant chosen by position, as vanilla does). */
    static List<BakedQuad> quads(IBakedModel model, IBlockState plant, BlockPos pos, TextureAtlasSprite snow) {
        long rand = positionRandom(pos);
        List<BakedQuad> out = new ArrayList<>();
        add(out, model.func_188616_a(plant, null, rand), snow);
        for (EnumFacing f : EnumFacing.values()) {
            add(out, model.func_188616_a(plant, f, rand), snow);
        }
        return out;
    }

    private static void add(List<BakedQuad> out, List<BakedQuad> quads, TextureAtlasSprite snow) {
        if (quads == null) {
            return;
        }
        for (BakedQuad q : quads) {
            List<BakedQuad> caps = CAPS.get(q);
            if (caps == null) {
                caps = caps(q, snow);
                CAPS.put(q, caps);
            }
            out.addAll(caps);
        }
    }

    /** vanilla's MathHelper.getPositionRandom */
    private static long positionRandom(BlockPos pos) {
        long i = (long) (pos.func_177958_n() * 3129871) ^ (long) pos.func_177952_p() * 116129781L ^ (long) pos.func_177956_o();
        return i * i * 42317861L + i * 11L;
    }

    private static List<BakedQuad> caps(BakedQuad q, TextureAtlasSprite snow) {
        int[] data = q.func_178209_a();
        TextureAtlasSprite sprite = q.func_187508_a();
        if (data == null || data.length != 28 || sprite == null || sprite == snow) {
            return Collections.emptyList();
        }
        boolean[] solid = solid(sprite);
        if (solid == NONE) {
            return Collections.emptyList();
        }
        int g = (int) Math.round(Math.sqrt(solid.length));
        float u0 = sprite.func_94209_e(), du = sprite.func_94212_f() - u0;
        float v0 = sprite.func_94206_g(), dv = sprite.func_94210_h() - v0;
        if (du == 0 || dv == 0) {
            return Collections.emptyList();
        }
        float[][] p = new float[4][3];
        float[] s = new float[4], t = new float[4];
        for (int i = 0; i < 4; i++) {
            for (int c = 0; c < 3; c++) {
                p[i][c] = Float.intBitsToFloat(data[i * 7 + c]);
            }
            s[i] = (Float.intBitsToFloat(data[i * 7 + 4]) - u0) / du * g;
            t[i] = (Float.intBitsToFloat(data[i * 7 + 5]) - v0) / dv * g;
        }
        // P(s, t) = P0 + A (s - s0) + B (t - t0), from two other corners
        float[] a = new float[3], b = new float[3];
        if (!solve(p, s, t, 1, 3, a, b) && !solve(p, s, t, 1, 2, a, b)) {
            return Collections.emptyList();
        }
        float[] n = cross(sub(p[2], p[1]), sub(p[0], p[1]));
        float len = (float) Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
        if (len < 1e-6F) {
            return Collections.emptyList();
        }
        for (int c = 0; c < 3; c++) {
            n[c] /= len;
        }
        if (n[1] < -0.3F) {
            return Collections.emptyList(); // facing down
        }
        int sLo = clamp(Math.round(min(s)), g), sHi = clamp(Math.round(max(s)), g);
        int tLo = clamp(Math.round(min(t)), g), tHi = clamp(Math.round(max(t)), g);
        float sMid = (sLo + sHi) / 2F, tMid = (tLo + tHi) / 2F;
        boolean[] cs = new boolean[4], ct = new boolean[4];
        for (int i = 0; i < 4; i++) {
            cs[i] = s[i] > sMid;
            ct[i] = t[i] > tMid;
        }
        List<BakedQuad> out = new ArrayList<>();
        boolean top = n[1] > 0.7F;
        // Which way is up across the texture: along t or s, toward more or fewer texels
        boolean alongT = Math.abs(b[1]) >= Math.abs(a[1]);
        int up = (alongT ? b[1] : a[1]) > 0 ? 1 : -1;
        int rows = alongT ? tHi - tLo : sHi - sLo, cols = alongT ? sHi - sLo : tHi - tLo;
        for (int r = 0; r < rows; r++) {
            int run = -1;
            for (int c = 0; c <= cols; c++) {
                boolean cap = false;
                if (c < cols) {
                    int ss = alongT ? sLo + c : sLo + r, tt = alongT ? tLo + r : tLo + c;
                    if (at(solid, g, ss, tt, sLo, sHi, tLo, tHi)) {
                        cap = top || !at(solid, g, alongT ? ss : ss + up, alongT ? tt + up : tt, sLo, sHi, tLo, tHi);
                    }
                }
                if (cap && run < 0) {
                    run = c;
                } else if (!cap && run >= 0) {
                    int s0 = alongT ? sLo + run : sLo + r, s1 = alongT ? sLo + c : sLo + r + 1;
                    int t0 = alongT ? tLo + r : tLo + run, t1 = alongT ? tLo + r + 1 : tLo + c;
                    out.add(quad(q, p[0], s[0], t[0], a, b, n, s0, s1, t0, t1, cs, ct, snow));
                    run = -1;
                }
            }
        }
        return out;
    }

    private static boolean at(boolean[] solid, int g, int s, int t, int sLo, int sHi, int tLo, int tHi) {
        if (s < sLo || s >= sHi || t < tLo || t >= tHi) {
            return false;
        }
        return solid[Math.floorMod(t, g) * g + Math.floorMod(s, g)];
    }

    private static BakedQuad quad(BakedQuad q, float[] p0, float s0, float t0, float[] a, float[] b, float[] n,
            int sa, int sb, int ta, int tb, boolean[] cs, boolean[] ct, TextureAtlasSprite snow) {
        int normal = ((int) (n[0] * 127) & 255) | ((int) (n[1] * 127) & 255) << 8 | ((int) (n[2] * 127) & 255) << 16;
        int[] data = new int[28];
        for (int i = 0; i < 4; i++) {
            float ss = (cs[i] ? sb : sa) - s0, tt = (ct[i] ? tb : ta) - t0;
            int o = i * 7;
            for (int c = 0; c < 3; c++) {
                data[o + c] = Float.floatToRawIntBits(p0[c] + a[c] * ss + b[c] * tt + n[c] * OUT);
            }
            data[o + 3] = -1;
            data[o + 4] = Float.floatToRawIntBits(snow.func_94214_a(SNOW_TEXEL + (cs[i] ? 0.75 : 0.25)));
            data[o + 5] = Float.floatToRawIntBits(snow.func_94207_b(SNOW_TEXEL + (ct[i] ? 0.75 : 0.25)));
            data[o + 6] = normal;
        }
        return new BakedQuad(data, -1, q.func_178210_d(), snow, q.shouldApplyDiffuseLighting(),
                DefaultVertexFormats.field_176599_b);
    }

    private static boolean solve(float[][] p, float[] s, float[] t, int j, int k, float[] a, float[] b) {
        float ds1 = s[j] - s[0], dt1 = t[j] - t[0], ds3 = s[k] - s[0], dt3 = t[k] - t[0];
        float det = ds1 * dt3 - dt1 * ds3;
        if (Math.abs(det) < 1e-6F) {
            return false;
        }
        for (int c = 0; c < 3; c++) {
            float e1 = p[j][c] - p[0][c], e3 = p[k][c] - p[0][c];
            a[c] = (e1 * dt3 - e3 * dt1) / det;
            b[c] = (e3 * ds1 - e1 * ds3) / det;
        }
        return true;
    }

    /** Solid cells of the sprite on a 16x16 grid (its own size when smaller), NONE when unreadable. */
    private static boolean[] solid(TextureAtlasSprite sprite) {
        String name = sprite.func_94215_i();
        boolean[] cached = SOLID.get(name);
        if (cached != null) {
            return cached;
        }
        boolean[] result = NONE;
        try {
            int w = sprite.func_94211_a(), h = sprite.func_94216_b();
            int[] argb = null;
            if (sprite.func_110970_k() > 0) {
                int[][] frame = sprite.func_147965_a(0);
                if (frame != null && frame.length > 0 && frame[0] != null && frame[0].length >= w * h) {
                    argb = frame[0];
                }
            }
            if (argb == null) {
                ResourceLocation id = new ResourceLocation(name);
                ResourceLocation file = new ResourceLocation(id.func_110624_b(), "textures/" + id.func_110623_a() + ".png");
                try (InputStream in = Minecraft.func_71410_x().func_110442_L().func_110536_a(file).func_110527_b()) {
                    BufferedImage img = ImageIO.read(in);
                    w = img.getWidth();
                    h = Math.min(img.getHeight(), w); // an animation's first frame
                    argb = img.getRGB(0, 0, w, h, null, 0, w);
                }
            }
            int g = Math.min(16, Math.min(w, h));
            result = new boolean[g * g];
            for (int y = 0; y < g; y++) {
                for (int x = 0; x < g; x++) {
                    int x0 = x * w / g, x1 = (x + 1) * w / g, y0 = y * h / g, y1 = (y + 1) * h / g;
                    int on = 0, all = 0;
                    for (int yy = y0; yy < y1; yy++) {
                        for (int xx = x0; xx < x1; xx++) {
                            all++;
                            if ((argb[yy * w + xx] >>> 24) >= 128) {
                                on++;
                            }
                        }
                    }
                    result[y * g + x] = on * 2 > all;
                }
            }
        } catch (Exception e) {
            result = NONE;
        }
        SOLID.put(name, result);
        return result;
    }

    private static int clamp(int v, int g) {
        return Math.max(0, Math.min(g, v));
    }

    private static float min(float[] v) {
        return Math.min(Math.min(v[0], v[1]), Math.min(v[2], v[3]));
    }

    private static float max(float[] v) {
        return Math.max(Math.max(v[0], v[1]), Math.max(v[2], v[3]));
    }

    private static float[] sub(float[] x, float[] y) {
        return new float[] {x[0] - y[0], x[1] - y[1], x[2] - y[2]};
    }

    private static float[] cross(float[] x, float[] y) {
        return new float[] {x[1] * y[2] - x[2] * y[1], x[2] * y[0] - x[0] * y[2], x[0] * y[1] - x[1] * y[0]};
    }
}
