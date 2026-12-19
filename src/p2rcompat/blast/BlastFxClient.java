package p2rcompat.blast;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.GL11;

/**
 * What a client shows of a big blast (BlastFxNet), in the game's own look: the vanilla explosion puffs
 * (textures/entity/explosion.png) and big smoke (the smoke frames of textures/particle/particles.png), only scaled up
 * to the crater. Puffs keep bursting over the crater while the server is still breaking it, so the blocks vanishing
 * over several ticks and the dark walls before the light pass stay out of sight; once the server says it is done, smoke
 * covers the chunks being redrawn for a moment and blows away. Blasts that overlap (a pile of TNT going off) share one
 * cover that grows to take them all in, instead of each starting its own. Same on every planet, as vanilla's is.
 */
public final class BlastFxClient {

    public static final BlastFxClient INSTANCE = new BlastFxClient();

    /** At most this many puffs at once, for all blasts together. */
    private static final int MAX_PUFFS = 2500;
    /** A blast the server never reports as finished (out of reach, lost packet) lets go by itself after this. */
    private static final int GIVE_UP = 60 * 20;
    /** Puffs keep bursting at least this long after the last blast joined the cover. */
    private static final int MIN_BURST = 8;
    /** How fast the blast front travels for the far boom, blocks per tick: about the speed of sound. */
    private static final double FRONT = 17.0;

    private static final ResourceLocation EXPLOSION = new ResourceLocation("textures/entity/explosion.png");
    private static final ResourceLocation PARTICLES = new ResourceLocation("textures/particle/particles.png");

    private final List<Cover> covers = new ArrayList<>();
    private final Random rand = new Random();
    private World lastWorld;
    private int puffCount;
    private boolean broken;

    private BlastFxClient() {
    }

    /** From the network thread: queued for the client thread. */
    static void receive(byte kind, int id, double x, double y, double z, float size, float radius) {
        Minecraft mc = Minecraft.func_71410_x();
        mc.func_152344_a(() -> INSTANCE.handle(kind, id, x, y, z, size, radius));
    }

    private void handle(byte kind, int id, double x, double y, double z, float size, float radius) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e == null || broken) return;
        if (kind == BlastFxNet.SETTLED) {
            for (Cover c : covers) c.settled(id);
            return;
        }
        double r = Math.max(radius, 2.0);
        boolean waved = kind == BlastFxNet.START;
        for (Cover c : covers) {
            if (c.joins(x, y, z, r)) {
                c.add(id, x, y, z, r, waved);
                return;
            }
        }
        Cover c = new Cover(x, y, z, r);
        c.add(id, x, y, z, r, waved);
        covers.add(c);
    }

    // ------------------------------------------------------------------------------------------------ simulation

    private static final class Puff {
        final boolean smoke;              // big smoke; otherwise an explosion puff
        double x, y, z, px, py, pz;       // now and last tick, for smooth drawing
        double vx, vy, vz;
        float half, grey;
        int age, life;

        Puff(boolean smoke) {
            this.smoke = smoke;
        }
    }

    /** One cover over one or more overlapping blasts. */
    private final class Cover {
        double x, y, z, radius;
        float front;                      // how far from the centre the puffs reach yet
        final List<Integer> pending = new ArrayList<>();
        final List<Puff> puffs = new ArrayList<>();
        int age, lastJoin, settledAt = -1;
        boolean boomed;
        int smokeLight = 0xF000F0;

        Cover(double x, double y, double z, double radius) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
        }

        /** A new blast overlapping this cover (or just touching it) joins it. */
        boolean joins(double bx, double by, double bz, double br) {
            if (settledAt >= 0 && age - settledAt > hold()) return false;   // already blowing away
            double dx = bx - x, dy = by - y, dz = bz - z;
            double d = radius + br + 4;
            return dx * dx + dy * dy + dz * dz <= d * d;
        }

        /** Grows to the smallest sphere around both, and keeps bursting until the new blast is done too. */
        void add(int id, double bx, double by, double bz, double br, boolean waved) {
            if (pending.contains(id)) return;
            double dx = bx - x, dy = by - y, dz = bz - z;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d + br > radius) {
                if (d + radius <= br) {           // the new one holds this one
                    x = bx;
                    y = by;
                    z = bz;
                    radius = br;
                } else {
                    double nr = (d + radius + br) / 2;
                    double k = (nr - radius) / d;
                    x += dx * k;
                    y += dy * k;
                    z += dz * k;
                    radius = nr;
                }
            }
            if (waved) pending.add(id);
            lastJoin = age;
            settledAt = -1;
            boomed = false;
        }

        void settled(int id) {
            if (pending.remove((Integer) id) && pending.isEmpty() && settledAt < 0 && age - lastJoin >= MIN_BURST) {
                settledAt = age;
            }
        }

        /** Smoke time once the server is done: long enough for the redrawn chunks to come in. */
        int hold() {
            return (int) Math.max(12, Math.min(40, 10 + radius / 4));
        }

        /** Puff size, about a fifth of the crater; small craters get vanilla-sized puffs. */
        float half() {
            return (float) Math.max(1.5, Math.min(radius * 0.18, 14.0));
        }

        /** How many puffs it takes for no gap to show through. */
        int target(float h) {
            return (int) Math.max(16, Math.min(600, 2.2 * radius * radius / (h * h)));
        }

        boolean bursting() {
            if (age - lastJoin < MIN_BURST) return true;
            return !pending.isEmpty() && age - lastJoin < GIVE_UP;
        }

        private void tick() {
            age++;
            boolean burst = bursting();
            if (!burst && settledAt < 0) settledAt = age;
            front = (float) Math.min(radius, front + Math.max(2.0, radius / 5));
            float h = half();
            // smoke is what hides the crater, from the first tick until the redrawn chunks are in; the explosion
            // puffs are only the flash on top, thick right after a blast joins and sparse while the wave goes on
            if (burst) {
                int n = room((int) Math.ceil(target(h) / (age - lastJoin < 10 ? 11.0 : 44.0)));
                for (int i = 0; i < n; i++) spawn(false, h);
            }
            if (burst || age - settledAt <= hold()) {
                if ((age & 3) == 1) {
                    World w = Minecraft.func_71410_x().field_71441_e;
                    smokeLight = w.func_175626_b(new BlockPos(x, y + radius + 1, z), 0);
                }
                int n = room((int) Math.ceil(target(h) * 1.4 / 28.0));
                for (int i = 0; i < n; i++) spawn(true, h);
            }
            boom();
            for (Iterator<Puff> it = puffs.iterator(); it.hasNext(); ) {
                Puff p = it.next();
                p.px = p.x;
                p.py = p.y;
                p.pz = p.z;
                if (++p.age >= p.life) {
                    it.remove();
                    puffCount--;
                    continue;
                }
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
                if (p.smoke) {
                    p.vx *= 0.96;
                    p.vz *= 0.96;
                    p.vy = p.vy * 0.96 + 0.004 * p.half;
                }
            }
        }

        private void spawn(boolean smoke, float h) {
            double ux, uy, uz, l;
            do {
                ux = rand.nextDouble() * 2 - 1;
                uy = rand.nextDouble() * 2 - 1;
                uz = rand.nextDouble() * 2 - 1;
                l = ux * ux + uy * uy + uz * uz;
            } while (l > 1);
            double reach = front * 1.02;
            Puff p = new Puff(smoke);
            p.x = p.px = x + ux * reach;
            p.y = p.py = y + uy * reach;
            p.z = p.pz = z + uz * reach;
            if (smoke) {
                // vanilla big smoke: dark grey, drifting up and apart, frames from the big blob down to a speck
                p.grey = rand.nextFloat() * 0.3F;
                p.half = h * (0.9F + rand.nextFloat() * 0.5F);
                p.life = 20 + rand.nextInt(16);
                double s = h * 0.03;
                p.vx = ux * s + (rand.nextDouble() - 0.5) * s;
                p.vy = s * 0.5;
                p.vz = uz * s + (rand.nextDouble() - 0.5) * s;
            } else {
                // vanilla explosion puff: light grey, glowing, still
                p.grey = rand.nextFloat() * 0.6F + 0.4F;
                p.half = h * (0.7F + rand.nextFloat() * 0.3F);
                p.life = 8 + rand.nextInt(6);
            }
            puffs.add(p);
            puffCount++;
        }

        /** Far away the blast is heard when its front gets there (close by, the explosion's own sound plays). */
        private void boom() {
            if (boomed) return;
            Entity view = Minecraft.func_71410_x().func_175606_aa();
            if (view == null) return;
            double d = Math.sqrt(view.func_70092_e(x, y, z));
            if ((age - lastJoin) * FRONT < d) return;
            boomed = true;
            double reach = radius * 12 + 48;
            if (d <= 64 || d > reach) return;
            SoundEvent sound = net.minecraftforge.fml.common.registry.ForgeRegistries.SOUND_EVENTS
                    .getValue(new ResourceLocation("minecraft", "entity.generic.explode"));
            if (sound != null) {
                float vol = (float) Math.max(0.3, Math.min(4.0, 4.0 * (1 - d / reach)));
                Minecraft.func_71410_x().field_71441_e.func_184134_a(view.field_70165_t, view.field_70163_u,
                        view.field_70161_v, sound, SoundCategory.BLOCKS, vol, 0.5F + rand.nextFloat() * 0.1F, false);
            }
        }

        boolean finished() {
            return settledAt >= 0 && age - settledAt > hold() && puffs.isEmpty();
        }
    }

    /** How many of n new puffs fit under the cap. */
    private int room(int n) {
        return Math.max(0, Math.min(n, MAX_PUFFS - puffCount));
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71441_e != lastWorld) {
            covers.clear();
            puffCount = 0;
            lastWorld = mc.field_71441_e;
        }
        if (covers.isEmpty() || mc.func_147113_T()) return;
        try {
            for (Iterator<Cover> it = covers.iterator(); it.hasNext(); ) {
                Cover c = it.next();
                c.tick();
                if (c.finished()) {
                    puffCount -= c.puffs.size();
                    it.remove();
                }
            }
        } catch (Throwable t) {
            fail(t);
        }
    }

    // ------------------------------------------------------------------------------------------------ drawing

    @SubscribeEvent
    public void draw(RenderWorldLastEvent event) {
        if (covers.isEmpty() || broken) return;
        try {
            drawPuffs(event.getPartialTicks());
        } catch (Throwable t) {
            fail(t);
        }
    }

    private void drawPuffs(float pt) {
        Minecraft mc = Minecraft.func_71410_x();
        Entity view = mc.func_175606_aa();
        if (view == null) return;
        double cx = view.field_70142_S + (view.field_70165_t - view.field_70142_S) * pt;
        double cy = view.field_70137_T + (view.field_70163_u - view.field_70137_T) * pt;
        double cz = view.field_70136_U + (view.field_70161_v - view.field_70136_U) * pt;
        // camera-facing axes, as vanilla particles face the camera
        float yawDeg = view.field_70177_z, pitchDeg = view.field_70125_A;
        if (mc.field_71474_y.field_74320_O == 2) {
            yawDeg += 180.0F;
            pitchDeg = -pitchDeg;
        }
        double yaw = Math.toRadians(yawDeg), pitch = Math.toRadians(pitchDeg);
        double rx = Math.cos(yaw), rz = Math.sin(yaw);
        double ux = -Math.sin(pitch) * Math.sin(yaw), uy = Math.cos(pitch), uz = Math.sin(pitch) * Math.cos(yaw);

        float lastX = OpenGlHelper.lastBrightnessX, lastY = OpenGlHelper.lastBrightnessY;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT
                | GL11.GL_LIGHTING_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        // the textures are opaque pixels, so like vanilla particles: cut out, written to depth, no sorting needed
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(516, 0.1F);   // GL_GREATER
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
        GL11.glEnable(2929);   // GL_DEPTH_TEST
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        float sun = mc.field_71441_e.func_72971_b(pt);
        Tessellator tes = Tessellator.func_178181_a();
        BufferBuilder buf = tes.func_178180_c();
        for (int pass = 0; pass < 2; pass++) {
            boolean smoke = pass == 1;
            mc.func_110434_K().func_110577_a(smoke ? PARTICLES : EXPLOSION);
            buf.func_181668_a(GL11.GL_QUADS, DefaultVertexFormats.field_181704_d);
            for (Cover c : covers) {
                // the lightmap may be off at this point of the frame, so smoke is shaded by its colour, as bright
                // as the open air over the crater (the light inside is still being worked out); explosions glow
                float shade = 1.0F;
                if (smoke) {
                    int skyLight = c.smokeLight >> 20 & 15, blockLight = c.smokeLight >> 4 & 15;
                    shade = 0.25F + 0.75F * Math.max(skyLight * sun, blockLight) / 15.0F;
                }
                int sky = 240, block = 240;
                for (Puff p : c.puffs) {
                    if (p.smoke != smoke) continue;
                    float t = (p.age + pt) / p.life;
                    float u0, v0, u1, v1;
                    if (smoke) {
                        int frame = 7 - Math.min(7, (int) (t * 8));        // vanilla smoke: big blob down to a speck
                        u0 = frame / 16.0F;
                        u1 = u0 + 1 / 16.0F;
                        v0 = 0.0F;
                        v1 = 1 / 16.0F;
                    } else {
                        int frame = Math.min(15, (int) (t * 16));          // vanilla explosion: 4 x 4 frames
                        u0 = (frame % 4) / 4.0F;
                        v0 = (frame / 4) / 4.0F;
                        u1 = u0 + 0.25F;
                        v1 = v0 + 0.25F;
                    }
                    double x = p.px + (p.x - p.px) * pt - cx, y = p.py + (p.y - p.py) * pt - cy,
                            z = p.pz + (p.z - p.pz) * pt - cz;
                    double h = p.half;
                    double ax = rx * h, az = rz * h;                       // right
                    double bx = ux * h, by = uy * h, bz = uz * h;          // up
                    float g = p.grey * shade;
                    buf.func_181662_b(x - ax - bx, y - by, z - az - bz).func_187315_a(u1, v1).func_181666_a(g, g, g, 1.0F).func_187314_a(sky, block).func_181675_d();
                    buf.func_181662_b(x - ax + bx, y + by, z - az + bz).func_187315_a(u1, v0).func_181666_a(g, g, g, 1.0F).func_187314_a(sky, block).func_181675_d();
                    buf.func_181662_b(x + ax + bx, y + by, z + az + bz).func_187315_a(u0, v0).func_181666_a(g, g, g, 1.0F).func_187314_a(sky, block).func_181675_d();
                    buf.func_181662_b(x + ax - bx, y - by, z + az - bz).func_187315_a(u0, v1).func_181666_a(g, g, g, 1.0F).func_187314_a(sky, block).func_181675_d();
                }
            }
            tes.func_78381_a();
        }
        OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, lastX, lastY);
        GL11.glPopAttrib();
        mc.func_110434_K().func_110577_a(net.minecraft.client.renderer.texture.TextureMap.field_110575_b);
    }

    private void fail(Throwable t) {
        broken = true;
        covers.clear();
        System.err.println("[2P2Rcompat] blast effects turned off: " + t);
        t.printStackTrace();
    }
}
