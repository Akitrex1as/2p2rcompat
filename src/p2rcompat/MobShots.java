package p2rcompat;

import java.awt.image.BufferedImage;
import java.io.File;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Client command /p2rmobshots [filter]: renders every living mob (or those whose id contains filter) the way the
 * inventory screen draws the player, into <game dir>/mobshots/<mod>_<name>.png, 256x256 with a transparent background.
 * Each mob is drawn twice, on black and on white, and the alpha comes from the difference, so no GL calls beyond
 * vanilla's are needed. For the wiki's pictures of mobs; harmless to keep (it only reads and writes local files).
 */
final class MobShots extends CommandBase {

    static final int S = 256;

    @Override public String getName() { return "p2rmobshots"; }
    @Override public String getUsage(ICommandSender sender) { return "/p2rmobshots [filter]"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return true; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.world;
        if (world == null || mc.player == null) return;
        String filter = args.length > 0 ? args[0].toLowerCase() : "";
        File dir = new File(mc.gameDir, "mobshots");
        dir.mkdirs();
        BlockPos pos = mc.player.getPosition();
        Framebuffer fb = new Framebuffer(S, S, true);
        int done = 0, failed = 0;
        try {
            for (ResourceLocation id : ForgeRegistries.ENTITIES.getKeys()) {
                if (!id.toString().contains(filter)) continue;
                try {
                    Entity e = EntityList.createEntityByIDFromName(id, world);
                    if (!(e instanceof EntityLivingBase)) continue;
                    e.setPosition(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                    if (e instanceof EntityLiving) {
                        try { ((EntityLiving) e).onInitialSpawn(world.getDifficultyForLocation(pos), null); } catch (Throwable ignored) { }
                    }
                    if ("slimeling".equals(id.getPath())) {
                        // its colour comes from the egg it hatched from; a fresh one is black. Blue egg.
                        net.minecraft.nbt.NBTTagCompound tag = e.writeToNBT(new net.minecraft.nbt.NBTTagCompound());
                        tag.setFloat("colorRed", 0.15f); tag.setFloat("colorGreen", 0.45f); tag.setFloat("colorBlue", 1.0f);
                        e.readFromNBT(tag);
                    }
                    EntityLivingBase mob = (EntityLivingBase) e;
                    float h = Math.max(0.3f, e.height), w = Math.max(0.3f, e.width);
                    int scale = Math.max(4, (int) (S * 0.78f / Math.max(h, w * 1.25f)));
                    int feet = (int) (S / 2 + h * scale / 2);
                    BufferedImage black = draw(fb, 0f, mob, scale, feet), white = draw(fb, 1f, mob, scale, feet);
                    javax.imageio.ImageIO.write(alpha(black, white), "png",
                            new File(dir, id.getNamespace() + "_" + id.getPath() + ".png"));
                    done++;
                } catch (Throwable t) {
                    failed++;
                    TreeFeller.LOG.warn("mobshots: {} failed: {}", id, t.toString());
                }
            }
        } finally {
            fb.deleteFramebuffer();
            mc.getFramebuffer().bindFramebuffer(true);
        }
        sender.sendMessage(new TextComponentString("Знімки мобів: " + done + " (помилок " + failed + ") у " + dir));
    }

    static BufferedImage draw(Framebuffer fb, float bg, EntityLivingBase mob, int scale, int feet) {
        fb.setFramebufferColor(bg, bg, bg, 0f);
        fb.framebufferClear();
        fb.bindFramebuffer(true);
        GlStateManager.matrixMode(5889); GlStateManager.pushMatrix(); GlStateManager.loadIdentity();
        GlStateManager.ortho(0, S, S, 0, 1000, 3000);
        GlStateManager.matrixMode(5888); GlStateManager.pushMatrix(); GlStateManager.loadIdentity();
        GlStateManager.translate(0, 0, -2000);
        GlStateManager.enableDepth();
        try {
            GuiInventory.drawEntityOnScreen(S / 2, feet, scale, -32f, -6f, mob);   // turned a little to the right, a 3/4 view
        } finally {
            GlStateManager.matrixMode(5889); GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888); GlStateManager.popMatrix();
        }
        return ScreenShotHelper.createScreenshot(S, S, fb);
    }

    /** the same picture on black and on white -> colour with alpha: alpha = 1 - (white - black) */
    static BufferedImage alpha(BufferedImage b, BufferedImage w) {
        BufferedImage out = new BufferedImage(b.getWidth(), b.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < b.getHeight(); y++) for (int x = 0; x < b.getWidth(); x++) {
            int pb = b.getRGB(x, y), pw = w.getRGB(x, y);
            int[] cb = {pb >> 16 & 255, pb >> 8 & 255, pb & 255}, cw = {pw >> 16 & 255, pw >> 8 & 255, pw & 255};
            int a = 255 - ((cw[0] - cb[0]) + (cw[1] - cb[1]) + (cw[2] - cb[2])) / 3;
            a = Math.max(0, Math.min(255, a));
            if (a == 0) continue;
            int r = Math.min(255, cb[0] * 255 / a), g = Math.min(255, cb[1] * 255 / a), bl = Math.min(255, cb[2] * 255 / a);
            out.setRGB(x, y, a << 24 | r << 16 | g << 8 | bl);
        }
        return out;
    }
}
