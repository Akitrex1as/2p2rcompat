package p2rcompat.missile;

import asmodeuscore.core.event.RadiationEvent;
import asmodeuscore.core.registers.potions.ACPotions;
import asmodeuscore.core.utils.ACAttributePlayer;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * What a nuclear warhead leaves: a zone where the player's radiation level (AsmodeusCore's, the one GalaxySpace's
 * solar radiation raises and its tablets lower) climbs, faster near the centre and while the zone is fresh, for three
 * in-game days. The same things protect as against solar radiation: a radiation-proof suit, a radiation stabiliser's
 * bubble, a sealed airlock above, creative mode (GalaxySpace cancels the RadiationEvent for those). Above level 54 the
 * radiation sickness effect follows, as in space. Off Galacticraft's worlds nothing ever lowered the level, so there it
 * now falls by one every 30 s outside any zone, as it does on airless worlds without solar radiation.
 */
public final class RadiationZones extends WorldSavedData {

    public static final String NAME = "p2r_radiation_zones";
    /** Three in-game days. */
    static final long DURATION = 3L * 24000L;
    private static final double MAX_LEVEL = 70.0, SICK_LEVEL = 54.0;

    private static final class Zone {
        int dim;
        double x, y, z;
        float radius;
        long start;
    }

    private final List<Zone> zones = new ArrayList<>();

    public RadiationZones(String name) {
        super(name);
    }

    /** Kept with the overworld's data (one store for every world); times are the overworld's. */
    private static RadiationZones get(World world) {
        MapStorage storage = world.func_175693_T();
        RadiationZones data = (RadiationZones) storage.func_75742_a(RadiationZones.class, NAME);
        if (data == null) {
            data = new RadiationZones(NAME);
            storage.func_75745_a(NAME, data);
        }
        return data;
    }

    private static long now(World world) {
        return world.func_73046_m().func_71218_a(0).func_82737_E();
    }

    static void add(World world, double x, double y, double z, float radius) {
        RadiationZones data = get(world);
        Zone zone = new Zone();
        zone.dim = world.field_73011_w.getDimension();
        zone.x = x;
        zone.y = y;
        zone.z = z;
        zone.radius = radius;
        zone.start = now(world);
        data.zones.add(zone);
        data.func_76185_a();
        System.out.println("[2P2Rcompat] Зона радіації: радіус " + (int) radius + " у світі " + zone.dim + ", "
                + (int) x + " " + (int) y + " " + (int) z + ", на 3 ігрові доби");
    }

    /** 0 outside every zone; up to 1 at the centre of a fresh one. */
    private double strength(EntityPlayer player, long time) {
        double best = 0.0;
        int dim = player.field_70170_p.field_73011_w.getDimension();
        for (Zone zone : zones) {
            if (zone.dim != dim) continue;
            double age = (time - zone.start) / (double) DURATION;
            if (age >= 1.0) continue;
            double d = Math.sqrt(player.func_70092_e(zone.x, zone.y, zone.z)) / zone.radius;
            if (d >= 1.0) continue;
            best = Math.max(best, (1.0 - age) * (1.0 - d * d));
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------- players

    public static final class Handler {
        @SubscribeEvent
        public void playerTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP)) return;
            EntityPlayerMP player = (EntityPlayerMP) event.player;
            if (player.field_70173_aa % 20 != 0) return;
            IAttributeInstance level = player.func_110148_a(ACAttributePlayer.RADIATION_LVL);
            if (level == null) return;
            RadiationZones data = get(player.field_70170_p);
            long time = now(player.field_70170_p);
            if (player.field_70173_aa % 1200 == 0 && data.zones.removeIf(z -> time - z.start >= DURATION)) {
                data.func_76185_a();
            }
            double k = data.zones.isEmpty() ? 0.0 : data.strength(player, time);
            if (k <= 0.0) {
                if (!(player.field_70170_p.field_73011_w instanceof IGalacticraftWorldProvider)
                        && player.field_70173_aa % 600 == 0 && level.func_111126_e() > 0.0) {
                    level.func_111128_a(Math.max(0.0, level.func_111126_e() - 1.0));
                }
                return;
            }
            if (player.field_71075_bZ.field_75098_d || player.func_175149_v()) return;
            RadiationEvent check = new RadiationEvent(player, (int) level.func_111126_e(), 20);
            MinecraftForge.EVENT_BUS.post(check);
            if (check.isCanceled() || asmodeuscore.core.event.AsmodeusEvent.getRadiationArmor(player, 1.0F)) return;
            // every second near the centre of a fresh zone, every few seconds at its edge or late in its life
            int period = k > 0.5 ? 1 : k > 0.2 ? 2 : 4;
            if ((player.field_70173_aa / 20) % period != 0) return;
            double next = Math.min(MAX_LEVEL, level.func_111126_e() + (k > 0.75 ? 2.0 : 1.0));
            level.func_111128_a(next);
            if (next > SICK_LEVEL) player.func_70690_d(new PotionEffect(ACPotions.radiation, 100));
        }
    }

    // ------------------------------------------------------------------------------------------- saving

    @Override
    public void func_76184_a(NBTTagCompound nbt) {
        zones.clear();
        NBTTagList list = nbt.func_150295_c("Zones", 10);
        for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound t = list.func_150305_b(i);
            Zone zone = new Zone();
            zone.dim = t.func_74762_e("Dim");
            zone.x = t.func_74769_h("X");
            zone.y = t.func_74769_h("Y");
            zone.z = t.func_74769_h("Z");
            zone.radius = t.func_74760_g("R");
            zone.start = t.func_74763_f("Start");
            zones.add(zone);
        }
    }

    @Override
    public NBTTagCompound func_189551_b(NBTTagCompound nbt) {
        NBTTagList list = new NBTTagList();
        for (Zone zone : zones) {
            NBTTagCompound t = new NBTTagCompound();
            t.func_74768_a("Dim", zone.dim);
            t.func_74780_a("X", zone.x);
            t.func_74780_a("Y", zone.y);
            t.func_74780_a("Z", zone.z);
            t.func_74776_a("R", zone.radius);
            t.func_74772_a("Start", zone.start);
            list.func_74742_a(t);
        }
        nbt.func_74782_a("Zones", list);
        return nbt;
    }
}
