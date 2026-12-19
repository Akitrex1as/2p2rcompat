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
            double mx = player.posX - player.prevPosX;
            double my = player.posY - player.prevPosY;
            double mz = player.posZ - player.prevPosZ;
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
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        // tip the head toward the heading: about the axis up x heading
        GlStateManager.rotate(pose[0], (float) Math.cos(pose[1]), 0.0F, (float) Math.sin(pose[1]));
        GlStateManager.translate(-x, -y, -z);
        pushed = true;
    }

    @SubscribeEvent
    public void onPost(RenderPlayerEvent.Post event) {
        if (pushed) {
            GlStateManager.popMatrix();
            pushed = false;
        }
    }

    private static boolean flying(EntityPlayer player) {
        if (player == Minecraft.getMinecraft().player) {
            return JetpackFlight.cruise;
        }
        if (player.onGround) {
            return false;
        }
        ItemStack chest = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        return chest != null && !chest.isEmpty() && chest.getItem() instanceof IJetpackArmor
                && ((IJetpackArmor) chest.getItem()).isActivated(chest);
    }
}
