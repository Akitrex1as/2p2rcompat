package p2rcompat;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Loader;
import p2rcompat.blast.BlastFxClient;
import p2rcompat.storm.DustStormSound;
import p2rcompat.torch.TorchLight;

/** Starts the parts only a player's game has. A dedicated server must not touch this class: it lacks the client classes. */
final class ClientSetup {

    /** LWJGL code of left Alt. */
    private static final int LEFT_ALT = 56;

    private ClientSetup() {
    }

    static void init() {
        MinecraftForge.EVENT_BUS.register(new DustStormSound());
        MinecraftForge.EVENT_BUS.register(new AtlasInfoOverlay());
        MinecraftForge.EVENT_BUS.register(new ExtraSettingsButton());
        if (Loader.isModLoaded("enhancedvisuals")) {
            MinecraftForge.EVENT_BUS.register(new VisualEffectsScreen.Opener());
        }
        MinecraftForge.EVENT_BUS.register(new KeyDefaults());
        // hold to look around while the jetpack keeps its heading
        JetpackFlight.lookAround = new KeyBinding("key.p2rcompat.jetpack_look", LEFT_ALT, "key.categories.movement");
        ClientRegistry.registerKeyBinding(JetpackFlight.lookAround);
        MinecraftForge.EVENT_BUS.register(new JetpackFlight());
        MinecraftForge.EVENT_BUS.register(new JetpackTooltip());
        MinecraftForge.EVENT_BUS.register(new JetpackPose());
        MinecraftForge.EVENT_BUS.register(new JetpackFx.Deferred());
        MinecraftForge.EVENT_BUS.register(BlastFxClient.INSTANCE);
        ClientCommandHandler.instance.registerCommand(new MobShots());
    }

    static void postInit() {
        TorchLight.disableHeldLight();
        if (Loader.isModLoaded("jeresources")) {
            JerDrops.register();
        }
    }
}
