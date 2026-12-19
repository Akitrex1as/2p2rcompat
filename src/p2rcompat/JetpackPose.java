package p2rcompat;

import galaxyspace.api.item.IJetpackArmor;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * A player flying a jetpack fast lies along the flight path, like on elytra: upright while climbing straight up,
 * flat in level flight, head down in a dive. Works for every player in view: the engine state comes from the jetpack's
 * synced "activated" flag and the path from how the player moved this tick.
 */
public final class JetpackPose {

    /** Speed (m/s) above which the body follows the flight path, as JetpackFlight's flight mode. */
    private static final double FLIGHT = 6.0;
    /** Body height the tilt turns around (blocks above the feet). */
    private static final float PIVOT = 0.9F;

    /** Per player: tilt from upright (degrees) and heading, eased frame to frame. */
    private final Map<EntityPlayer, float[]> poses = new WeakHashMap<>();
    private boolean pushed;

    @SubscribeEvent
    public void onPre(RenderPlayerEvent.Pre event) {
        pushed = false;
        EntityPlayer player = event.getEntityPlayer();
        boolean flying = flying(player);
        float[] pose = poses.get(player);
        if (pose == null) {
            // the usual case: nobody near flies, nothing to work out
            if (!flying) {
                return;
            }
            pose = new float[2];
            poses.put(player, pose);
        }
        float target = 0.0F;
        if (flying) {
            double mx = player.field_70165_t - player.field_70169_q;
            double my = player.field_70163_u - player.field_70167_r;
            double mz = player.field_70161_v - player.field_70166_s;
            double speed = Math.sqrt(mx * mx + my * my + mz * mz) * 20.0;
            if (speed >= FLIGHT) {
                double horizontal = Math.sqrt(mx * mx + mz * mz);
                target = (float) Math.min(150.0, 90.0 - Math.toDegrees(Math.atan2(my, horizontal)));
                if (horizontal > 1.0E-3) {
                    pose[1] = (float) Math.atan2(-mx, mz);
                }
            }
        }
        pose[0] += (target - pose[0]) * 0.12F;
        if (pose[0] < 0.5F) {
            if (!flying) {
                poses.remove(player);
            }
            return;
        }
        float x = (float) event.getX();
        float y = (float) event.getY() + PIVOT;
        float z = (float) event.getZ();
        GlStateManager.func_179094_E();
        GlStateManager.func_179109_b(x, y, z);
        // tip the head toward the heading: about the axis up x heading
        GlStateManager.func_179114_b(pose[0], (float) Math.cos(pose[1]), 0.0F, (float) Math.sin(pose[1]));
        GlStateManager.func_179109_b(-x, -y, -z);
        pushed = true;
    }

    @SubscribeEvent
    public void onPost(RenderPlayerEvent.Post event) {
        if (pushed) {
            GlStateManager.func_179121_F();
            pushed = false;
        }
    }

    private static boolean flying(EntityPlayer player) {
        if (player == Minecraft.func_71410_x().field_71439_g) {
            return JetpackFlight.cruise;
        }
        if (player.field_70122_E) {
            return false;
        }
        ItemStack chest = player.func_184582_a(EntityEquipmentSlot.CHEST);
        return chest != null && !chest.func_190926_b() && chest.func_77973_b() instanceof IJetpackArmor
                && ((IJetpackArmor) chest.func_77973_b()).isActivated(chest);
    }
}
