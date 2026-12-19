package p2rcompat.missile;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.core.event.EventLandingPadRemoval;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Combat missiles: the missile (EntityMissile, MissileItem), built in GalaxySpace's rocket assembler (MissileParts) with
 * its schematic as the key (MissileSchematic), and launched from the «Пуск» tab of Galactic Research's mission control
 * station (StationTab, Control, ControlGui). Wires them into the game.
 */
public final class Missiles {

    public static MissileItem missile;
    public static Item schematic;
    public static SimpleNetworkWrapper net;

    /** Set while a missile takes off, so its launch pad stays where it is. */
    static boolean keepPad;

    private Missiles() {
    }

    public static void preInit(boolean client) {
        net = NetworkRegistry.INSTANCE.newSimpleChannel("p2rmissile");
        net.registerMessage(MissileNet.ServerHandler.class, MissileNet.ToServer.class, 0, Side.SERVER);
        net.registerMessage(MissileNet.ClientHandler.class, MissileNet.ToClient.class, 1, Side.CLIENT);
        net.registerMessage(MissileNet.ThreatHandler.class, MissileNet.ThreatList.class, 2, Side.CLIENT);
        MinecraftForge.EVENT_BUS.register(new Registry());
        EntityRegistry.registerModEntity(new ResourceLocation("2p2rcompat", "missile"), EntityMissile.class, "p2r_missile",
                0, p2rcompat.P2RCompat.instance, 150, 1, false);
        if (client) MissileClient.preInit();
    }

    public static void init() {
        MissileParts.registerDisplayRecipes();
        ForgeChunkManager.setForcedChunkLoadingCallback(p2rcompat.P2RCompat.instance, new MissileChunks());
        MinecraftForge.EVENT_BUS.register(new RadiationZones.Handler());
        MinecraftForge.EVENT_BUS.register(new Missiles.Pads());
        MinecraftForge.EVENT_BUS.register(new Threats.Handler());
    }

    /** A message to everyone on the server, in gold. */
    static void announce(World world, String key, Object... args) {
        MinecraftServer server = world.func_73046_m();
        if (server == null) return;
        TextComponentTranslation c = new TextComponentTranslation(key, args);
        c.func_150256_b().func_150238_a(TextFormatting.GOLD);
        server.func_184103_al().func_148539_a(c);
    }

    /** A coordinate rounded to 50 blocks: the announcements tell the area, not the spot. */
    static int area(double v) {
        return (int) (Math.round(v / 50.0) * 50L);
    }

    static TextComponentTranslation body(World world) {
        return new TextComponentTranslation(bodyKey(world.field_73011_w.getDimension()));
    }

    static TextComponentTranslation warheadName(String id) {
        Block w = Warheads.block(id);
        return w == null ? new TextComponentTranslation("p2rcompat.missile.no_warhead")
                : new TextComponentTranslation(w.func_149739_a() + ".name");
    }

    /** Translation key of the body a dimension belongs to (as Galacticraft names it). */
    public static String bodyKey(int dim) {
        try {
            CelestialBody body = WorldUtil.getReachableCelestialBodiesForDimensionID(dim);
            if (body != null) return body.getTranslationKey();
        } catch (RuntimeException ignored) {
            // unknown dimension
        }
        return dim == 0 ? "planet.overworld" : "p2rcompat.control.unknown_body";
    }

    public static final class Registry {
        @SubscribeEvent
        public void items(RegistryEvent.Register<Item> event) {
            missile = new MissileItem();
            event.getRegistry().register(missile);
            schematic = MissileSchematic.createItem();
            event.getRegistry().register(schematic);
        }
    }

    public static final class Pads {
        @SubscribeEvent
        public void padRemoval(EventLandingPadRemoval event) {
            if (keepPad) event.allow = false;
        }
    }
}
