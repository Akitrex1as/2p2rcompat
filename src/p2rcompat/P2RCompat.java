package p2rcompat;

import asmodeuscore.core.astronomy.SpaceData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import p2rcompat.blackstone.Blackstone;
import p2rcompat.blackstone.BlackstoneModels;
import p2rcompat.blast.BlastFxNet;
import p2rcompat.blast.BlastPlanner;
import p2rcompat.missile.Missiles;
import p2rcompat.ruins.RuinCommand;
import p2rcompat.ruins.SpaceRuins;
import p2rcompat.trade.FantasyWeaponTrades;

/**
 * The mod itself: starts every other part at the stage of loading it needs. What a part does is written in its own class;
 * the changes to other mods are in the mixin package and need no start from here.
 */
@Mod(modid = "2p2rcompat", name = "2P2Rcompat", version = "1.0.0", acceptableRemoteVersions = "*",
        dependencies = "required-after:asmodeuscore;required-after:galacticraftcore;required-after:galacticraftplanets;"
                + "required-after-client:celeritasdynamiclights;required-after-client:dsurround;"
                + "after:galaxyspace;after:galacticresearch;after:quark;after:funtnt;after:jeresources;after:futuremc")
public class P2RCompat {

    @Mod.Instance("2p2rcompat")
    public static P2RCompat instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Profiling.load();
        JetpackNet.init();
        BlastFxNet.init();
        Missiles.preInit(FMLCommonHandler.instance().getSide().isClient());
        if (Loader.isModLoaded("galaxyspace")) {
            MinecraftForge.EVENT_BUS.register(new OrientationItems());
            if (FMLCommonHandler.instance().getSide().isClient()) {
                MinecraftForge.EVENT_BUS.register(new OrientationItems.Models());
            }
        }
        // blocks and items are registered right after pre-initialisation, so their handlers go on the bus now
        if (Loader.isModLoaded("futuremc")) {
            MinecraftForge.EVENT_BUS.register(new Blackstone());
            if (FMLCommonHandler.instance().getSide().isClient()) {
                MinecraftForge.EVENT_BUS.register(new BlackstoneModels());
            }
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        FantasyWeaponTrades.register();
        MinecraftForge.EVENT_BUS.register(new EndGate());
        FunTnt.init();
        MinecraftForge.EVENT_BUS.register(new TreeFeller());
        MinecraftForge.EVENT_BUS.register(BlastPlanner.INSTANCE);
        MinecraftForge.EVENT_BUS.register(new LagSampler());
        MinecraftForge.EVENT_BUS.register(AutoSaveSpread.INSTANCE);
        Missiles.init();
        if (Loader.isModLoaded("galaxyspace")) {
            SpaceRuins.register();
            OrientationSchematic.registerPage();
            GameRegistry.registerWorldGenerator(new SpaceRuins(), 100);
        }
        MinecraftForge.EVENT_BUS.register(Combustion.handler());
        if (FMLCommonHandler.instance().getSide().isClient()) {
            ClientSetup.init();
        }
        SaroSkinSync.init(FMLCommonHandler.instance().getSide().isClient());
        ClientGate.init();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Build the lists now, before any server thread can read them, so the planet map never has to
        SpaceData.refreshGalaxies();
        System.out.println("[2P2Rcompat] Planet lists built, redundant rebuilds disabled");
        if (FMLCommonHandler.instance().getSide().isClient()) {
            ClientSetup.postInit();
        } else {
            // Dedicated server: text translated on the server should come out in Ukrainian, not English
            ServerLang.load(Loader.instance().getConfigDir().getParentFile());
        }
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        FunTnt.loadComplete();
        Salvage.register();   // after every mod's init: GalaxySpace fills the same list in its own init
        Combustion.loadComplete();
        IceMelt.loadComplete();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        if (Loader.isModLoaded("galaxyspace")) event.registerServerCommand(new RuinCommand());
        event.registerServerCommand(new GenCommand());
        event.registerServerCommand(new Profiling.Command());
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        ServerRules.apply();
    }
}
