package p2rcompat;

import asmodeuscore.core.astronomy.SpaceData;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;

@Mod(modid = "2p2rcompat", name = "2P2Rcompat", version = "1.0.0", acceptableRemoteVersions = "*",
        dependencies = "required-after:asmodeuscore;required-after:galacticraftcore;required-after:galacticraftplanets;"
                + "required-after-client:celeritasdynamiclights;required-after-client:dsurround;"
                + "after:galaxyspace;after:galacticresearch;after:quark;after:funtnt;after:jeresources;after:futuremc")
public class P2RCompat {

    @Mod.Instance("2p2rcompat")
    public static P2RCompat instance;

    @Mod.EventHandler
    public void preInit(net.minecraftforge.fml.common.event.FMLPreInitializationEvent event) {
        Profiling.load();
        JetpackNet.init();
        p2rcompat.blast.BlastFxNet.init();
        p2rcompat.missile.Missiles.preInit(FMLCommonHandler.instance().getSide().isClient());
        if (net.minecraftforge.fml.common.Loader.isModLoaded("galaxyspace")) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new OrientationItems());
            if (FMLCommonHandler.instance().getSide().isClient()) {
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new OrientationItems.Models());
            }
        }
        // blocks and items are registered right after pre-initialisation, so their handlers go on the bus now
        if (net.minecraftforge.fml.common.Loader.isModLoaded("futuremc")) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new p2rcompat.blackstone.Blackstone());
            if (FMLCommonHandler.instance().getSide().isClient()) {
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new p2rcompat.blackstone.BlackstoneModels());
            }
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        p2rcompat.trade.FantasyWeaponTrades.register();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new EndGate());
        FunTnt.init();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new TreeFeller());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(p2rcompat.blast.BlastPlanner.INSTANCE);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new LagSampler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(AutoSaveSpread.INSTANCE);
        p2rcompat.missile.Missiles.init();
        if (net.minecraftforge.fml.common.Loader.isModLoaded("galaxyspace")) {
            p2rcompat.ruins.SpaceRuins.register();
            OrientationSchematic.registerPage();
            net.minecraftforge.fml.common.registry.GameRegistry.registerWorldGenerator(new p2rcompat.ruins.SpaceRuins(), 100);
        }
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(Combustion.handler());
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
            ServerLang.load(net.minecraftforge.fml.common.Loader.instance().getConfigDir().getParentFile());
        }
    }

    @Mod.EventHandler
    public void loadComplete(net.minecraftforge.fml.common.event.FMLLoadCompleteEvent event) {
        FunTnt.loadComplete();
        Salvage.register();   // after every mod's init: GalaxySpace fills the same list in its own init
        Combustion.loadComplete();
        IceMelt.loadComplete();
    }

    @Mod.EventHandler
    public void serverStarting(net.minecraftforge.fml.common.event.FMLServerStartingEvent event) {
        if (net.minecraftforge.fml.common.Loader.isModLoaded("galaxyspace")) event.registerServerCommand(new p2rcompat.ruins.RuinCommand());
        event.registerServerCommand(new GenCommand());
        event.registerServerCommand(new Profiling.Command());
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        ServerRules.apply();
    }
}
