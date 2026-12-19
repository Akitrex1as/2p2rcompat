package p2rcompat;

import net.darkhax.gamestages.GameStageHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The End waits until a player has landed on the farthest world. The portal answers by throwing them back rather than
 * with a message; the eye's recipe in JEI shows what is missing. Creative players pass, so the pack can still be tested.
 */
public final class EndGate {
    private static final int THE_END = 1;
    private static final int REPEL_TICKS = 20;

    private final Map<UUID, Integer> repelledAt = new HashMap<>();

    @SubscribeEvent
    public void onTravel(EntityTravelToDimensionEvent event) {
        if (event.getDimension() != THE_END || !(event.getEntity() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getEntity();
        if (player.capabilities.isCreativeMode || GameStageHelper.hasStage(player, "p2r_end")) {
            return;
        }
        event.setCanceled(true);
        Integer last = repelledAt.get(player.getUniqueID());
        if (last == null || Math.abs(player.ticksExisted - last) >= REPEL_TICKS) {
            repelledAt.put(player.getUniqueID(), player.ticksExisted);
            repel(player);
        }
    }

    private static void repel(EntityPlayer player) {
        Vec3d look = player.getLookVec();
        player.motionX = -look.x * 0.9D;
        player.motionY = 0.55D;
        player.motionZ = -look.z * 0.9D;
        player.velocityChanged = true;
        World world = player.world;
        double x = player.posX;
        double y = player.posY;
        double z = player.posZ;
        world.playSound(null, x, y, z, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.6F);
        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.PORTAL, x, y + 1.0D, z, 40, 0.4D, 0.6D, 0.4D, 0.3D);
        }
    }
}
