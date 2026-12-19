package p2rcompat.storm;

import asmodeuscore.core.astronomy.dimension.world.data.DustStormSaveData;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.orecruncher.dsurround.client.sound.Sounds;

import java.util.Random;

/**
 * Gives the dust storms of Mars the sound of a Dynamic Surroundings desert storm. It comes from random spots on the
 * ground around the player, like the sound of rain, so it is heard indoors as well. Without air around it needs a
 * frequency module, like every other sound in Galacticraft.
 */
public class DustStormSound {

    private static final String MARS = "mars";
    private static final String MARS_DIMENSION = "planet.mars";
    /** How far from the player, in blocks, the sound may start. */
    private static final int RADIUS = 10;
    /** Spots tried per tick in the strongest storm. */
    private static final int MAX_SAMPLES = 100;
    /** Every tick of silence adds one chance in this many to play. */
    private static final int RARITY = 50;
    /** Dynamic Surroundings plays dust at the rain intensity, and its heaviest level is 0.625. */
    private static final float STORM_VOLUME = 0.625F;
    private static final int GEAR_NOT_PRESENT = -1;
    /** Half the size of the box Galacticraft checks for air around a sound. */
    private static final double SOUND_BOX = 0.0015D;

    private final Random random = new Random();
    private int soundCounter;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.func_71410_x();
        World world = mc.field_71441_e;
        Entity viewer = mc.func_175606_aa();
        if (world == null || viewer == null || mc.func_147113_T() || Sounds.DUST == null) {
            return;
        }
        if (!MARS_DIMENSION.equals(world.field_73011_w.func_186058_p().func_186065_b())) {
            return;
        }
        float strength = Math.min(DustStormSaveData.get(world, MARS).getStormStrength(1.0F), 1.0F);
        if (strength <= 0.0F) {
            return;
        }
        BlockPos source = findSource(world, viewer, strength);
        if (source != null && random.nextInt(RARITY) < soundCounter++) {
            soundCounter = 0;
            if (canHear(mc.field_71439_g, world, source)) {
                playDust(world, viewer, source, strength);
            }
        }
    }

    /**
     * A random spot of open ground near the viewer's height, or null when none of this tick's tries hit one: a player
     * deep underground hears nothing. Any spot will do, so the search stops at the first.
     */
    private BlockPos findSource(World world, Entity viewer, float strength) {
        int viewerX = (int) Math.floor(viewer.field_70165_t);
        int viewerY = (int) Math.floor(viewer.field_70163_u);
        int viewerZ = (int) Math.floor(viewer.field_70161_v);
        int samples = (int) (MAX_SAMPLES * strength * strength);
        for (int i = 0; i < samples; i++) {
            int x = viewerX + random.nextInt(RADIUS) - random.nextInt(RADIUS);
            int z = viewerZ + random.nextInt(RADIUS) - random.nextInt(RADIUS);
            BlockPos top = world.func_175725_q(new BlockPos(x, 0, z));
            if (Math.abs(top.func_177956_o() - viewerY) <= RADIUS) {
                return top;
            }
        }
        return null;
    }

    /** The conditions of Galacticraft's EventHandlerGC.onSoundPlayed, which only makes other sounds quieter. */
    private boolean canHear(EntityPlayerSP player, World world, BlockPos source) {
        if (player == null) {
            return false;
        }
        PlayerGearData gear = (PlayerGearData) ClientProxyCore.playerItemData.get(PlayerUtil.getName(player));
        if (gear != null && gear.getFrequencyModule() != GEAR_NOT_PRESENT) {
            return true;
        }
        double x = source.func_177958_n() + 0.5D;
        double y = source.func_177956_o() + 0.5D;
        double z = source.func_177952_p() + 0.5D;
        AxisAlignedBB box = new AxisAlignedBB(x - SOUND_BOX, y - SOUND_BOX, z - SOUND_BOX,
                x + SOUND_BOX, y + SOUND_BOX, z + SOUND_BOX);
        return OxygenUtil.isAABBInBreathableAirBlock(player) && OxygenUtil.isAABBInBreathableAirBlock(world, box);
    }

    /** The pitch is lower when the storm is above the viewer's roof, as with vanilla rain. */
    private void playDust(World world, Entity viewer, BlockPos source, float strength) {
        BlockPos column = new BlockPos((int) Math.floor(viewer.field_70165_t), 0, (int) Math.floor(viewer.field_70161_v));
        boolean overhead = source.func_177956_o() > viewer.field_70163_u + 1.0D
                && world.func_175725_q(column).func_177956_o() > (int) Math.floor(viewer.field_70163_u);
        float pitch = (overhead ? 0.5F : 1.0F) - (random.nextFloat() - random.nextFloat()) * 0.1F;
        world.func_184134_a(source.func_177958_n() + 0.5D, source.func_177956_o() + 0.5D, source.func_177952_p() + 0.5D,
                Sounds.DUST, SoundCategory.WEATHER, strength * STORM_VOLUME, pitch, false);
    }
}
