package p2rcompat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import hunternif.mc.atlas.AntiqueAtlasMod;
import hunternif.mc.atlas.item.ItemAtlas;
import hunternif.mc.atlas.marker.GlobalMarkersData;
import hunternif.mc.atlas.marker.Marker;
import hunternif.mc.atlas.marker.MarkersData;
import hunternif.mc.atlas.registry.MarkerRegistry;
import hunternif.mc.atlas.registry.MarkerType;
import micdoodle8.mods.galacticraft.core.client.screen.DrawGameScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Antique Atlas markers on Galacticraft's display screen map (owner's choice 2026-11-25: markers are placed in the
 * atlas, the screen only shows them). Drawn: the global markers (villages, structures the atlas marks by itself) and
 * the markers of the first atlas in the viewer's inventory, then the players as small dots (white: you).
 * The screen map (MapUtil.getMap) is 352 x 352 pixels at 2 blocks a pixel, centred on the screen block; the screen
 * shows the part textureA..textureB of it stretched over frameA..frameB (GameScreenBasic.draw2DTexture), so a world
 * position maps linearly onto the screen. Only the Overworld has this map.
 */
public final class ScreenMarkers {
    private static final ResourceLocation PLAYER = new ResourceLocation("p2rcompat", "textures/screen/player_dot.png");
    private static final double MAP = 352.0, BLOCKS_PER_PIXEL = 2.0, Z = -0.002;   // negative z: in front of the map

    private ScreenMarkers() {}

    public static void draw(DrawGameScreen scr, float frameA, float frameBx, float frameBy,
                            double ax, double ay, double bx, double by) {
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.world;
        EntityPlayerSP me = mc.player;
        if (world == null || me == null || scr.driver == null) return;
        BlockPos pos = scr.driver.getPos();
        int cx = pos.getX(), cz = pos.getZ();
        float size = (frameBx - frameA) * 0.07F;

        List<Marker> markers = new ArrayList<>();
        try {
            GlobalMarkersData global = AntiqueAtlasMod.globalMarkersData.getData();
            if (global != null) addAll(markers, global.getMarkersInDimension(0));
            ItemStack atlas = findAtlas(me);
            if (atlas != null) {
                MarkersData own = AntiqueAtlasMod.markersData.getMarkersData(atlas.getItemDamage(), world);
                if (own != null) addAll(markers, own.getMarkersInDimension(0));
            }
        } catch (RuntimeException e) {
            return;   // atlas data not ready on this client yet
        }

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        for (Marker m : markers) {
            MarkerType type = MarkerRegistry.find(m.getType());
            if (type == null || type.isTechnical() || type.getIcon() == null) continue;
            quad(mc, type.getIcon(), m.getX(), m.getZ(), cx, cz, size, frameA, frameBx, frameBy, ax, ay, bx, by);
        }
        if (world.playerEntities != null) {
            for (EntityPlayer p : world.playerEntities) {
                if (p == me) GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                else GlStateManager.color(0.35F, 0.8F, 1.0F, 1.0F);   // other players: a light blue dot
                quad(mc, PLAYER, p.posX, p.posZ, cx, cz, (frameBx - frameA) * 0.025F, frameA, frameBx, frameBy, ax, ay, bx, by);
            }
        }
        // a screen with a space dish beside it is a radar: missiles in the air, at their targets, blinking red; a mark
        // shrinks to a third as its missile closes in, so targets near each other come apart
        List<int[]> threats = p2rcompat.missile.Threats.client;
        if (!threats.isEmpty() && p2rcompat.missile.Alarm.radarScreen(world, pos)) {
            int dim = world.provider.getDimension();
            float alpha = (System.currentTimeMillis() / 300L) % 2L == 0L ? 1.0F : 0.3F;
            GlStateManager.color(1.0F, 0.15F, 0.1F, alpha);
            for (int[] t : threats) {
                if (t[0] != dim) continue;
                float mark = 0.03F - 0.02F * p2rcompat.missile.Threats.progress(t);
                quad(mc, PLAYER, t[1] + 0.5, t[2] + 0.5, cx, cz, (frameBx - frameA) * mark, frameA, frameBx, frameBy, ax, ay, bx, by);
            }
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void addAll(List<Marker> to, Collection<Marker> from) {
        if (from != null) to.addAll(from);
    }

    private static ItemStack findAtlas(EntityPlayer p) {
        for (ItemStack s : p.inventory.offHandInventory) if (isAtlas(s)) return s;
        for (ItemStack s : p.inventory.mainInventory) if (isAtlas(s)) return s;
        return null;
    }

    private static boolean isAtlas(ItemStack s) {
        return s != null && s.getItem() instanceof ItemAtlas;
    }

    private static void quad(Minecraft mc, ResourceLocation icon, double wx, double wz, int cx, int cz, float size,
                             float frameA, float frameBx, float frameBy, double ax, double ay, double bx, double by) {
        double u = ((wx - cx) / BLOCKS_PER_PIXEL + MAP / 2) / MAP, v = ((wz - cz) / BLOCKS_PER_PIXEL + MAP / 2) / MAP;
        if (u < ax || u > bx || v < ay || v > by) return;
        double x = frameA + (u - ax) / (bx - ax) * (frameBx - frameA), y = frameA + (v - ay) / (by - ay) * (frameBy - frameA);
        double h = size / 2.0;
        mc.getTextureManager().bindTexture(icon);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX);
        b.pos(x - h, y + h, Z).tex(0, 1).endVertex();
        b.pos(x + h, y + h, Z).tex(1, 1).endVertex();
        b.pos(x + h, y - h, Z).tex(1, 0).endVertex();
        b.pos(x - h, y - h, Z).tex(0, 0).endVertex();
        t.draw();
    }
}
