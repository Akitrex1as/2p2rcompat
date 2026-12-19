package p2rcompat;

import net.minecraftforge.common.MinecraftForge;
import p2rcompat.storm.DustStormSound;
import p2rcompat.torch.TorchLight;

final class ClientSetup {

    private ClientSetup() {
    }

    static void init() {
        MinecraftForge.EVENT_BUS.register(new DustStormSound());
        MinecraftForge.EVENT_BUS.register(new AtlasInfoOverlay());
        MinecraftForge.EVENT_BUS.register(new ExtraSettingsButton());
        if (net.minecraftforge.fml.common.Loader.isModLoaded("enhancedvisuals")) {
            MinecraftForge.EVENT_BUS.register(new VisualEffectsScreen.Opener());
        }
        MinecraftForge.EVENT_BUS.register(new KeyDefaults());
        // left Alt (LWJGL key 56): hold to look around while the jetpack keeps its heading
        JetpackFlight.lookAround = new net.minecraft.client.settings.KeyBinding("key.p2rcompat.jetpack_look", 56,
                "key.categories.movement");
        net.minecraftforge.fml.client.registry.ClientRegistry.registerKeyBinding(JetpackFlight.lookAround);
        MinecraftForge.EVENT_BUS.register(new JetpackFlight());
        MinecraftForge.EVENT_BUS.register(new JetpackPose());
        MinecraftForge.EVENT_BUS.register(new JetpackFx.Deferred());
        MinecraftForge.EVENT_BUS.register(p2rcompat.blast.BlastFxClient.INSTANCE);
        net.minecraftforge.client.ClientCommandHandler.instance.func_71560_a(new MobShots());
    }

    static void postInit() {
        TorchLight.disableHeldLight();
        if (net.minecraftforge.fml.common.Loader.isModLoaded("jeresources")) {
            JerDrops.register();
        }
    }
}
