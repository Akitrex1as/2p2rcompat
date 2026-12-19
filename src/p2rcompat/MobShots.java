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

    @Override public String func_71517_b() { return "p2rmobshots"; }
    @Override public String func_71518_a(ICommandSender sender) { return "/p2rmobshots [filter]"; }
    @Override public int func_82362_a() { return 0; }
    @Override public boolean func_184882_a(MinecraftServer server, ICommandSender sender) { return true; }

    @Override
    public void func_184881_a(MinecraftServer server, ICommandSender sender, String[] args) {
        Minecraft mc = Minecraft.func_71410_x();
        World world = mc.field_71441_e;
        if (world == null || mc.field_71439_g == null) return;
        String filter = args.length > 0 ? args[0].toLowerCase() : "";
        File dir = new File(mc.field_71412_D, "mobshots");
        dir.mkdirs();
        BlockPos pos = mc.field_71439_g.func_180425_c();
        Framebuffer fb = new Framebuffer(S, S, true);
        int done = 0, failed = 0;
        try {
            for (ResourceLocation id : ForgeRegistries.ENTITIES.getKeys()) {
                if (!id.toString().contains(filter)) continue;
                try {
                    Entity e = EntityList.func_188429_b(id, world);
                    if (!(e instanceof EntityLivingBase)) continue;
                    e.func_70107_b(pos.func_177958_n() + 0.5, pos.func_177956_o(), pos.func_177952_p() + 0.5);
                    if (e instanceof EntityLiving) {
                        try { ((EntityLiving) e).func_180482_a(world.func_175649_E(pos), null); } catch (Throwable ignored) { }
                    }
                    if ("slimeling".equals(id.func_110623_a())) {
                        // its colour comes from the egg it hatched from; a fresh one is black. Blue egg.
                        net.minecraft.nbt.NBTTagCompound tag = e.func_189511_e(new net.minecraft.nbt.NBTTagCompound());
                        tag.func_74776_a("colorRed", 0.15f); tag.func_74776_a("colorGreen", 0.45f); tag.func_74776_a("colorBlue", 1.0f);
                        e.func_70020_e(tag);
                    }
                    EntityLivingBase mob = (EntityLivingBase) e;
                    float h = Math.max(0.3f, e.field_70131_O), w = Math.max(0.3f, e.field_70130_N);
                    int scale = Math.max(4, (int) (S * 0.78f / Math.max(h, w * 1.25f)));
                    int feet = (int) (S / 2 + h * scale / 2);
                    BufferedImage black = draw(fb, 0f, mob, scale, feet), white = draw(fb, 1f, mob, scale, feet);
                    javax.imageio.ImageIO.write(alpha(black, white), "png",
                            new File(dir, id.func_110624_b() + "_" + id.func_110623_a() + ".png"));
                    done++;
                } catch (Throwable t) {
                    failed++;
                    TreeFeller.LOG.warn("mobshots: {} failed: {}", id, t.toString());
                }
            }
        } finally {
            fb.func_147608_a();
            mc.func_147110_a().func_147610_a(true);
        }
        sender.func_145747_a(new TextComponentString("Знімки мобів: " + done + " (помилок " + failed + ") у " + dir));
    }

    static BufferedImage draw(Framebuffer fb, float bg, EntityLivingBase mob, int scale, int feet) {
        fb.func_147604_a(bg, bg, bg, 0f);
        fb.func_147614_f();
        fb.func_147610_a(true);
        GlStateManager.func_179128_n(5889); GlStateManager.func_179094_E(); GlStateManager.func_179096_D();
        GlStateManager.func_179130_a(0, S, S, 0, 1000, 3000);
        GlStateManager.func_179128_n(5888); GlStateManager.func_179094_E(); GlStateManager.func_179096_D();
        GlStateManager.func_179109_b(0, 0, -2000);
        GlStateManager.func_179126_j();
        try {
            GuiInventory.func_147046_a(S / 2, feet, scale, -32f, -6f, mob);   // turned a little to the right, a 3/4 view
        } finally {
            GlStateManager.func_179128_n(5889); GlStateManager.func_179121_F();
            GlStateManager.func_179128_n(5888); GlStateManager.func_179121_F();
        }
        return ScreenShotHelper.func_186719_a(S, S, fb);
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
