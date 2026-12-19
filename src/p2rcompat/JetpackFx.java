package p2rcompat;

import galaxyspace.api.item.IJetpackArmor;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * While a GalaxySpace jetpack (or a spacesuit with the jetpack module) flies, its gravity drive shows at the six side
 * emitters: each glows cyan, holds a small orb of field and trails a fading field column, longer while climbing. The
 * look is GalaxySpace's own for gravity technology: the orb is the lit top of its Gravity Module, drawn additively so
 * its dark parts vanish. Placed in the suit model's body frame (its matrix is taken right after the body part), so it
 * follows the body, but drawn at the end of the frame: the glow writes no depth, so anything drawn after it that lies
 * behind it on screen (the space suit's sleeves, oxygen tanks, other layers, water) would paint over it. The
 * emitter shapes are the jetpack.obj boxes of wing1 (which GalaxySpace draws turned 10 degrees about Z) and wing2, all
 * brought into the wing2 frame.
 */
public final class JetpackFx {

    private static final String MODEL = "galaxyspace.systems.SolarSystem.planets.overworld.render.item.ItemSpaceSuitModel";
    /** GalaxySpace's lit Gravity Module top: a cyan orb in a dark frame, 32 x 32. */
    private static final ResourceLocation FIELD =
            new ResourceLocation("galaxyspace", "textures/blocks/overworld/gravitation_module_top_on.png");
    /** The orb inside the frame (texture share), and the strip of it the trail uses: centre down to the dark rim. */
    private static final float ORB_MIN = 4.0F / 32.0F;
    private static final float ORB_MAX = 28.0F / 32.0F;
    private static final float TRAIL_U0 = 13.0F / 32.0F;
    private static final float TRAIL_U1 = 19.0F / 32.0F;
    private static final float TRAIL_V0 = 16.0F / 32.0F;
    private static final float TRAIL_V1 = 28.0F / 32.0F;

    private static Field partType;
    private static Class<?> modelClass;
    private static boolean broken;

    private JetpackFx() {
    }

    /** Called after ModelOBJArmor.render has drawn the body part; the matrix still holds the jetpack's frame. */
    public static void afterBody(Object model, Entity entity, float age) {
        if (broken || !(entity instanceof EntityPlayer)) {
            return;
        }
        Class<?> c = model.getClass();
        if (c != modelClass) {
            // other armor models come here too; the name is compared once, then the class itself
            if (modelClass != null || !MODEL.equals(c.getName())) {
                return;
            }
            modelClass = c;
        }
        try {
            if (partType == null) {
                Field f = model.getClass().getDeclaredField("partType");
                f.setAccessible(true);
                partType = f;
            }
            int type = partType.getInt(model);
            if (type != 5 && type != 6) {
                return;
            }
            EntityPlayer player = (EntityPlayer) entity;
            ItemStack chest = player.func_184582_a(EntityEquipmentSlot.CHEST);
            if (chest == null || chest.func_190926_b() || !(chest.func_77973_b() instanceof IJetpackArmor)) {
                return;
            }
            IJetpackArmor jetpack = (IJetpackArmor) chest.func_77973_b();
            if (player.field_70122_E || !jetpack.isActivated(chest) || !jetpack.canFly(chest, player)) {
                return;
            }
            java.nio.FloatBuffer m = java.nio.ByteBuffer.allocateDirect(64).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer();
            net.minecraft.client.renderer.GlStateManager.func_179111_a(2982 /* GL_MODELVIEW_MATRIX */, m);
            for (Pending p : PENDING) {
                if (p.matrix.equals(m)) {
                    return; // the same body again: the enchantment glint pass re-renders the armor model
                }
            }
            PENDING.add(new Pending(m, age, player.field_70163_u - player.field_70167_r > 0.02));
        } catch (Throwable t) {
            broken = true;
            System.err.println("[2P2Rcompat] jetpack effect turned off: " + t);
        }
    }

    /** A field waiting to be drawn: the body frame it was placed in, and how it looked. */
    private static final class Pending {
        final java.nio.FloatBuffer matrix;
        final float age;
        final boolean climbing;

        Pending(java.nio.FloatBuffer matrix, float age, boolean climbing) {
            this.matrix = matrix;
            this.age = age;
            this.climbing = climbing;
        }
    }

    private static final java.util.List<Pending> PENDING = new java.util.ArrayList<>();
    /** Between the camera setup and the end of the world pass; outside it (the inventory's player) a field is drawn
     * as soon as its player is done. */
    private static boolean inWorld;

    private static void flush() {
        if (PENDING.isEmpty()) {
            return;
        }
        try {
            for (Pending p : PENDING) {
                GL11.glPushMatrix();
                net.minecraft.client.renderer.GlStateManager.func_179096_D();
                net.minecraft.client.renderer.GlStateManager.func_179110_a(p.matrix);
                draw(p.age, p.climbing);
                GL11.glPopMatrix();
            }
        } catch (Throwable t) {
            broken = true;
            System.err.println("[2P2Rcompat] jetpack effect turned off: " + t);
        }
        PENDING.clear();
    }

    /** Client events that draw the fields placed during the frame. */
    public static final class Deferred {
        @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void camera(net.minecraftforge.client.event.EntityViewRenderEvent.CameraSetup event) {
            inWorld = true;
            PENDING.clear();
        }

        @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void worldLast(net.minecraftforge.client.event.RenderWorldLastEvent event) {
            flush();
            inWorld = false;
        }

        @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void playerDone(net.minecraftforge.client.event.RenderPlayerEvent.Post event) {
            if (!inWorld) {
                flush();
            }
        }
    }

    private static void draw(float age, boolean climbing) {
        float lastX = OpenGlHelper.lastBrightnessX;
        float lastY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT);
        GL11.glPushMatrix();
        GL11.glRotatef(-10.0F, 0.0F, 0.0F, 1.0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
        GL11.glEnable(2929); // GL_DEPTH_TEST
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, 240.0F, 240.0F);
        Tessellator tessellator = Tessellator.func_178181_a();
        BufferBuilder buffer = tessellator.func_178180_c();

        // glowing shell just outside each emitter box, added on top of its texture
        float pulse = (float) Math.sin(age * 0.6F);
        float glow = (climbing ? 0.75F : 0.6F) + 0.15F * pulse;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        buffer.func_181668_a(GL11.GL_TRIANGLES, DefaultVertexFormats.field_181706_f);
        for (int i = 0; i < GLOW.length; i += 3) {
            buffer.func_181662_b(GLOW[i], GLOW[i + 1], GLOW[i + 2]).func_181666_a(0.2F, 0.95F, 0.95F, glow).func_181675_d();
        }
        tessellator.func_78381_a();
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        // the field: an orb at each emitter (three crossed squares, so it looks round from any side) and a column
        // fading out along the emitter axis (two crossed planes); additive, so the texture's black is see-through
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        Minecraft.func_71410_x().func_110434_K().func_110577_a(FIELD);
        buffer.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181709_i);
        float bright = climbing ? 0.9F : 0.7F;
        for (int n = 0, k = 0; k < NOZZLES.length; n++, k += 7) {
            float ox = NOZZLES[k], oy = NOZZLES[k + 1], oz = NOZZLES[k + 2];
            float dx = NOZZLES[k + 3], dy = NOZZLES[k + 4], dz = NOZZLES[k + 5] * 0.4F;
            float dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= dl;
            dy /= dl;
            dz /= dl;
            float width = NOZZLES[k + 6];
            // each emitter breathes a little out of step with the others
            float beat = (float) Math.sin(age * 0.5F + n * 1.1F);
            float r = width * (0.55F + 0.08F * beat);
            float cx = ox + dx * r * 0.5F, cy = oy + dy * r * 0.5F, cz = oz + dz * r * 0.5F;
            float c = bright + 0.1F * beat;
            quad(buffer, cx, cy, cz, r, 0, 0, 0, r, 0, ORB_MIN, ORB_MAX, ORB_MIN, ORB_MAX, c);
            quad(buffer, cx, cy, cz, r, 0, 0, 0, 0, r, ORB_MIN, ORB_MAX, ORB_MIN, ORB_MAX, c);
            quad(buffer, cx, cy, cz, 0, r, 0, 0, 0, r, ORB_MIN, ORB_MAX, ORB_MIN, ORB_MAX, c);
            // the column: across the axis in the horizontal plane, then perpendicular to both
            float len = width * (climbing ? 3.2F : 2.0F) * (1.0F + 0.1F * beat);
            float half = width * 0.3F;
            float ax = -dz, az = dx;
            float al = (float) Math.sqrt(ax * ax + az * az);
            ax /= al;
            az /= al;
            float bx = dy * az, by = dz * ax - dx * az, bz = -dy * ax;
            plane(buffer, ox, oy, oz, dx * len, dy * len, dz * len, ax * half, 0.0F, az * half, c * 0.8F);
            plane(buffer, ox, oy, oz, dx * len, dy * len, dz * len, bx * half, by * half, bz * half, c * 0.8F);
        }
        tessellator.func_78381_a();
        Minecraft.func_71410_x().func_110434_K().func_110577_a(TextureMap.field_110575_b);

        OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, lastX, lastY);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /** A square centred on (cx, cy, cz) spanned by the half-sides a and b, showing the texture area u0..u1, v0..v1. */
    private static void quad(BufferBuilder b, float cx, float cy, float cz, float ax, float ay, float az,
                             float bx, float by, float bz, float u0, float u1, float v0, float v1, float c) {
        b.func_181662_b(cx - ax - bx, cy - ay - by, cz - az - bz).func_187315_a(u0, v0).func_181666_a(c, c, c, 1.0F).func_181675_d();
        b.func_181662_b(cx + ax - bx, cy + ay - by, cz + az - bz).func_187315_a(u1, v0).func_181666_a(c, c, c, 1.0F).func_181675_d();
        b.func_181662_b(cx + ax + bx, cy + ay + by, cz + az + bz).func_187315_a(u1, v1).func_181666_a(c, c, c, 1.0F).func_181675_d();
        b.func_181662_b(cx - ax + bx, cy - ay + by, cz - az + bz).func_187315_a(u0, v1).func_181666_a(c, c, c, 1.0F).func_181675_d();
    }

    /** A plane from the emitter (o) along l, half-width s, the orb's centre-to-rim strip: bright at the emitter, fading. */
    private static void plane(BufferBuilder b, float ox, float oy, float oz, float lx, float ly, float lz,
                              float sx, float sy, float sz, float c) {
        b.func_181662_b(ox - sx, oy - sy, oz - sz).func_187315_a(TRAIL_U0, TRAIL_V0).func_181666_a(c, c, c, 1.0F).func_181675_d();
        b.func_181662_b(ox + sx, oy + sy, oz + sz).func_187315_a(TRAIL_U1, TRAIL_V0).func_181666_a(c, c, c, 1.0F).func_181675_d();
        b.func_181662_b(ox + sx + lx, oy + sy + ly, oz + sz + lz).func_187315_a(TRAIL_U1, TRAIL_V1).func_181666_a(c, c, c, 1.0F).func_181675_d();
        b.func_181662_b(ox - sx + lx, oy - sy + ly, oz - sz + lz).func_187315_a(TRAIL_U0, TRAIL_V1).func_181666_a(c, c, c, 1.0F).func_181675_d();
    }

    // generated from galaxyspace models/jetpack.obj: nozzle box triangles (x, y, z), grown 6 % from each box centre
    private static final float[] GLOW = {
        0.7978f, -0.1257f, 0.5228f,
        0.8065f, 0.0155f, 0.6329f,
        0.7962f, -0.0787f, 0.6642f,
        0.6491f, -0.1207f, 0.5220f,
        0.6578f, 0.0205f, 0.6322f,
        0.6594f, -0.0264f, 0.4907f,
        0.6491f, -0.1207f, 0.5220f,
        0.7962f, -0.0787f, 0.6642f,
        0.6475f, -0.0737f, 0.6635f,
        0.8065f, 0.0155f, 0.6329f,
        0.6594f, -0.0264f, 0.4907f,
        0.6578f, 0.0205f, 0.6322f,
        0.7962f, -0.0787f, 0.6642f,
        0.6578f, 0.0205f, 0.6322f,
        0.6475f, -0.0737f, 0.6635f,
        0.7978f, -0.1257f, 0.5228f,
        0.6594f, -0.0264f, 0.4907f,
        0.8081f, -0.0314f, 0.4915f,
        0.7978f, -0.1257f, 0.5228f,
        0.8081f, -0.0314f, 0.4915f,
        0.8065f, 0.0155f, 0.6329f,
        0.6491f, -0.1207f, 0.5220f,
        0.6475f, -0.0737f, 0.6635f,
        0.6578f, 0.0205f, 0.6322f,
        0.6491f, -0.1207f, 0.5220f,
        0.7978f, -0.1257f, 0.5228f,
        0.7962f, -0.0787f, 0.6642f,
        0.8065f, 0.0155f, 0.6329f,
        0.8081f, -0.0314f, 0.4915f,
        0.6594f, -0.0264f, 0.4907f,
        0.7962f, -0.0787f, 0.6642f,
        0.8065f, 0.0155f, 0.6329f,
        0.6578f, 0.0205f, 0.6322f,
        0.7978f, -0.1257f, 0.5228f,
        0.6491f, -0.1207f, 0.5220f,
        0.6594f, -0.0264f, 0.4907f,
        0.6385f, -0.0774f, 0.5003f,
        0.6372f, 0.0714f, 0.6004f,
        0.6242f, -0.0205f, 0.6373f,
        0.4906f, -0.0734f, 0.4858f,
        0.4893f, 0.0753f, 0.5859f,
        0.5036f, 0.0184f, 0.4489f,
        0.4906f, -0.0734f, 0.4858f,
        0.6242f, -0.0205f, 0.6373f,
        0.4762f, -0.0165f, 0.6228f,
        0.6372f, 0.0714f, 0.6004f,
        0.5036f, 0.0184f, 0.4489f,
        0.4893f, 0.0753f, 0.5859f,
        0.6242f, -0.0205f, 0.6373f,
        0.4893f, 0.0753f, 0.5859f,
        0.4762f, -0.0165f, 0.6228f,
        0.6385f, -0.0774f, 0.5003f,
        0.5036f, 0.0184f, 0.4489f,
        0.6516f, 0.0145f, 0.4634f,
        0.6385f, -0.0774f, 0.5003f,
        0.6516f, 0.0145f, 0.4634f,
        0.6372f, 0.0714f, 0.6004f,
        0.4906f, -0.0734f, 0.4858f,
        0.4762f, -0.0165f, 0.6228f,
        0.4893f, 0.0753f, 0.5859f,
        0.4906f, -0.0734f, 0.4858f,
        0.6385f, -0.0774f, 0.5003f,
        0.6242f, -0.0205f, 0.6373f,
        0.6372f, 0.0714f, 0.6004f,
        0.6516f, 0.0145f, 0.4634f,
        0.5036f, 0.0184f, 0.4489f,
        0.6242f, -0.0205f, 0.6373f,
        0.6372f, 0.0714f, 0.6004f,
        0.4893f, 0.0753f, 0.5859f,
        0.6385f, -0.0774f, 0.5003f,
        0.4906f, -0.0734f, 0.4858f,
        0.5036f, 0.0184f, 0.4489f,
        0.4905f, -0.0227f, 0.4691f,
        0.4799f, 0.1284f, 0.5650f,
        0.4644f, 0.0374f, 0.6030f,
        0.3442f, -0.0203f, 0.4422f,
        0.3336f, 0.1309f, 0.5381f,
        0.3598f, 0.0707f, 0.4042f,
        0.3442f, -0.0203f, 0.4422f,
        0.4644f, 0.0374f, 0.6030f,
        0.3181f, 0.0398f, 0.5761f,
        0.4799f, 0.1284f, 0.5650f,
        0.3598f, 0.0707f, 0.4042f,
        0.3336f, 0.1309f, 0.5381f,
        0.4644f, 0.0374f, 0.6030f,
        0.3336f, 0.1309f, 0.5381f,
        0.3181f, 0.0398f, 0.5761f,
        0.4905f, -0.0227f, 0.4691f,
        0.3598f, 0.0707f, 0.4042f,
        0.5060f, 0.0683f, 0.4311f,
        0.4905f, -0.0227f, 0.4691f,
        0.5060f, 0.0683f, 0.4311f,
        0.4799f, 0.1284f, 0.5650f,
        0.3442f, -0.0203f, 0.4422f,
        0.3181f, 0.0398f, 0.5761f,
        0.3336f, 0.1309f, 0.5381f,
        0.3442f, -0.0203f, 0.4422f,
        0.4905f, -0.0227f, 0.4691f,
        0.4644f, 0.0374f, 0.6030f,
        0.4799f, 0.1284f, 0.5650f,
        0.5060f, 0.0683f, 0.4311f,
        0.3598f, 0.0707f, 0.4042f,
        0.4644f, 0.0374f, 0.6030f,
        0.4799f, 0.1284f, 0.5650f,
        0.3336f, 0.1309f, 0.5381f,
        0.4905f, -0.0227f, 0.4691f,
        0.3442f, -0.0203f, 0.4422f,
        0.3598f, 0.0707f, 0.4042f,
        -0.8503f, -0.1473f, 0.5228f,
        -0.8589f, -0.0060f, 0.6329f,
        -0.8605f, -0.0530f, 0.4915f,
        -0.7103f, -0.0010f, 0.6322f,
        -0.7016f, -0.1423f, 0.5220f,
        -0.7119f, -0.0480f, 0.4907f,
        -0.7016f, -0.1423f, 0.5220f,
        -0.8487f, -0.1003f, 0.6642f,
        -0.8503f, -0.1473f, 0.5228f,
        -0.7119f, -0.0480f, 0.4907f,
        -0.8589f, -0.0060f, 0.6329f,
        -0.7103f, -0.0010f, 0.6322f,
        -0.8487f, -0.1003f, 0.6642f,
        -0.7103f, -0.0010f, 0.6322f,
        -0.8589f, -0.0060f, 0.6329f,
        -0.7119f, -0.0480f, 0.4907f,
        -0.8503f, -0.1473f, 0.5228f,
        -0.8605f, -0.0530f, 0.4915f,
        -0.8503f, -0.1473f, 0.5228f,
        -0.8487f, -0.1003f, 0.6642f,
        -0.8589f, -0.0060f, 0.6329f,
        -0.7103f, -0.0010f, 0.6322f,
        -0.7000f, -0.0953f, 0.6635f,
        -0.7016f, -0.1423f, 0.5220f,
        -0.7016f, -0.1423f, 0.5220f,
        -0.7000f, -0.0953f, 0.6635f,
        -0.8487f, -0.1003f, 0.6642f,
        -0.7119f, -0.0480f, 0.4907f,
        -0.8605f, -0.0530f, 0.4915f,
        -0.8589f, -0.0060f, 0.6329f,
        -0.8487f, -0.1003f, 0.6642f,
        -0.7000f, -0.0953f, 0.6635f,
        -0.7103f, -0.0010f, 0.6322f,
        -0.7119f, -0.0480f, 0.4907f,
        -0.7016f, -0.1423f, 0.5220f,
        -0.8503f, -0.1473f, 0.5228f,
        -0.6910f, -0.0990f, 0.5003f,
        -0.6897f, 0.0498f, 0.6004f,
        -0.7040f, -0.0071f, 0.4634f,
        -0.5417f, 0.0538f, 0.5859f,
        -0.5430f, -0.0950f, 0.4858f,
        -0.5561f, -0.0031f, 0.4489f,
        -0.5430f, -0.0950f, 0.4858f,
        -0.6767f, -0.0421f, 0.6373f,
        -0.6910f, -0.0990f, 0.5003f,
        -0.5561f, -0.0031f, 0.4489f,
        -0.6897f, 0.0498f, 0.6004f,
        -0.5417f, 0.0538f, 0.5859f,
        -0.6767f, -0.0421f, 0.6373f,
        -0.5417f, 0.0538f, 0.5859f,
        -0.6897f, 0.0498f, 0.6004f,
        -0.5561f, -0.0031f, 0.4489f,
        -0.6910f, -0.0990f, 0.5003f,
        -0.7040f, -0.0071f, 0.4634f,
        -0.6910f, -0.0990f, 0.5003f,
        -0.6767f, -0.0421f, 0.6373f,
        -0.6897f, 0.0498f, 0.6004f,
        -0.5417f, 0.0538f, 0.5859f,
        -0.5287f, -0.0381f, 0.6228f,
        -0.5430f, -0.0950f, 0.4858f,
        -0.5430f, -0.0950f, 0.4858f,
        -0.5287f, -0.0381f, 0.6228f,
        -0.6767f, -0.0421f, 0.6373f,
        -0.5561f, -0.0031f, 0.4489f,
        -0.7040f, -0.0071f, 0.4634f,
        -0.6897f, 0.0498f, 0.6004f,
        -0.6767f, -0.0421f, 0.6373f,
        -0.5287f, -0.0381f, 0.6228f,
        -0.5417f, 0.0538f, 0.5859f,
        -0.5561f, -0.0031f, 0.4489f,
        -0.5430f, -0.0950f, 0.4858f,
        -0.6910f, -0.0990f, 0.5003f,
        -0.5430f, -0.0443f, 0.4691f,
        -0.5324f, 0.1069f, 0.5650f,
        -0.5585f, 0.0467f, 0.4311f,
        -0.3861f, 0.1093f, 0.5381f,
        -0.3967f, -0.0419f, 0.4422f,
        -0.4123f, 0.0491f, 0.4042f,
        -0.3967f, -0.0419f, 0.4422f,
        -0.5168f, 0.0159f, 0.6030f,
        -0.5430f, -0.0443f, 0.4691f,
        -0.4123f, 0.0491f, 0.4042f,
        -0.5324f, 0.1069f, 0.5650f,
        -0.3861f, 0.1093f, 0.5381f,
        -0.5168f, 0.0159f, 0.6030f,
        -0.3861f, 0.1093f, 0.5381f,
        -0.5324f, 0.1069f, 0.5650f,
        -0.4123f, 0.0491f, 0.4042f,
        -0.5430f, -0.0443f, 0.4691f,
        -0.5585f, 0.0467f, 0.4311f,
        -0.5430f, -0.0443f, 0.4691f,
        -0.5168f, 0.0159f, 0.6030f,
        -0.5324f, 0.1069f, 0.5650f,
        -0.3861f, 0.1093f, 0.5381f,
        -0.3706f, 0.0183f, 0.5761f,
        -0.3967f, -0.0419f, 0.4422f,
        -0.3967f, -0.0419f, 0.4422f,
        -0.3706f, 0.0183f, 0.5761f,
        -0.5168f, 0.0159f, 0.6030f,
        -0.4123f, 0.0491f, 0.4042f,
        -0.5585f, 0.0467f, 0.4311f,
        -0.5324f, 0.1069f, 0.5650f,
        -0.5168f, 0.0159f, 0.6030f,
        -0.3706f, 0.0183f, 0.5761f,
        -0.3861f, 0.1093f, 0.5381f,
        -0.4123f, 0.0491f, 0.4042f,
        -0.3967f, -0.0419f, 0.4422f,
        -0.5430f, -0.0443f, 0.4691f
    };

    // per emitter: exit point (x, y, z), axis pointing out (x, y, z), emitter width
    private static final float[] NOZZLES = {
        0.7212f, -0.1129f, 0.5975f, -0.1028f, -0.9439f, 0.3137f, 0.1400f,
        0.5555f, -0.0599f, 0.5667f, -0.1306f, -0.9200f, 0.3696f, 0.1400f,
        0.4021f, -0.0042f, 0.5279f, -0.1557f, -0.9115f, 0.3806f, 0.1400f,
        -0.7737f, -0.1345f, 0.5975f, 0.1028f, -0.9439f, 0.3137f, 0.1400f,
        -0.6080f, -0.0814f, 0.5667f, 0.1306f, -0.9200f, 0.3696f, 0.1400f,
        -0.4546f, -0.0258f, 0.5279f, 0.1557f, -0.9115f, 0.3806f, 0.1400f
    };
}
