package p2rcompat;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/**
 * The blue glow of the air around the Earth seen from its space station. It is drawn in the plane and the units of
 * Galacticraft's picture of the Earth (the picture covers -1..1), right after that picture. Shader packs take one
 * colour per quad in the sky, so the glow is made of thin bands that fade outwards, not of a smooth gradient.
 */
public final class OrbitHaze {

    /** how far the glow reaches beyond the edge, and how far it covers the picture itself */
    private static final float OUTSIDE = 0.14F, INSIDE = 0.10F;
    private static final int OUTSIDE_BANDS = 14, INSIDE_BANDS = 6;
    private static final float EDGE_ALPHA = 0.6F, INSIDE_ALPHA = 0.28F;
    /** pieces along a side on which the sunlight changes */
    private static final int PIECES = 24;

    private OrbitHaze() {}

    /** @param celestialAngle the world's celestial angle, 0 at noon */
    public static void draw(float celestialAngle) {
        // the Sun moves along the picture's x axis
        float sun = (float) -Math.sin(celestialAngle * Math.PI * 2.0);

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < OUTSIDE_BANDS; i++) {
            float fade = 1.0F - (i + 0.5F) / OUTSIDE_BANDS;
            float step = OUTSIDE / OUTSIDE_BANDS;
            band(buffer, 1.0F + i * step, 1.0F + (i + 1) * step, EDGE_ALPHA * fade * fade, fade, sun);
        }
        for (int i = 0; i < INSIDE_BANDS; i++) {
            float fade = 1.0F - (i + 0.5F) / INSIDE_BANDS;
            float step = INSIDE / INSIDE_BANDS;
            band(buffer, 1.0F - (i + 1) * step, 1.0F - i * step, INSIDE_ALPHA * fade * fade, fade, sun);
        }
        tessellator.draw();
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    /** one square frame between the half-sizes a and b */
    private static void band(BufferBuilder buffer, float a, float b, float alpha, float fade, float sun) {
        quad(buffer, -b, -a, -a, a, alpha, fade, sun);
        quad(buffer, a, b, -a, a, alpha, fade, sun);
        for (int i = 0; i < PIECES; i++) {
            float x0 = -b + 2.0F * b * i / PIECES, x1 = -b + 2.0F * b * (i + 1) / PIECES;
            quad(buffer, x0, x1, a, b, alpha, fade, sun);
            quad(buffer, x0, x1, -b, -a, alpha, fade, sun);
        }
    }

    /** light blue at the edge of the Earth, deeper blue further out; brighter on the side of the Sun */
    private static void quad(BufferBuilder buffer, float x0, float x1, float z0, float z1, float alpha, float fade,
            float sun) {
        float light = 0.65F + 0.35F * (x0 + x1) * 0.5F * sun;
        float r = 0.15F + 0.30F * fade, g = 0.42F + 0.30F * fade, a = alpha * light;
        buffer.pos(x0, 0.0, z1).color(r, g, 1.0F, a).endVertex();
        buffer.pos(x1, 0.0, z1).color(r, g, 1.0F, a).endVertex();
        buffer.pos(x1, 0.0, z0).color(r, g, 1.0F, a).endVertex();
        buffer.pos(x0, 0.0, z0).color(r, g, 1.0F, a).endVertex();
    }
}
