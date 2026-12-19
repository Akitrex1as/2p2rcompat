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
        if (player.field_71075_bZ.field_75098_d || GameStageHelper.hasStage(player, "p2r_end")) {
            return;
        }
        event.setCanceled(true);
        Integer last = repelledAt.get(player.func_110124_au());
        if (last == null || Math.abs(player.field_70173_aa - last) >= REPEL_TICKS) {
            repelledAt.put(player.func_110124_au(), player.field_70173_aa);
            repel(player);
        }
    }

    private static void repel(EntityPlayer player) {
        Vec3d look = player.func_70040_Z();
        player.field_70159_w = -look.field_72450_a * 0.9D;
        player.field_70181_x = 0.55D;
        player.field_70179_y = -look.field_72449_c * 0.9D;
        player.field_70133_I = true;
        World world = player.field_70170_p;
        double x = player.field_70165_t;
        double y = player.field_70163_u;
        double z = player.field_70161_v;
        world.func_184148_a(null, x, y, z, SoundEvents.field_187534_aX, SoundCategory.PLAYERS, 1.0F, 0.6F);
        if (world instanceof WorldServer) {
            ((WorldServer) world).func_175739_a(EnumParticleTypes.PORTAL, x, y + 1.0D, z, 40, 0.4D, 0.6D, 0.4D, 0.3D);
        }
    }
}
