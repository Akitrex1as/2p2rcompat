package p2rcompat;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

/** Game rules the server always starts with, whatever the world has saved. */
final class ServerRules {

    private ServerRules() {
    }

    /** Each player learns about planets on their own, so one player's advancements must not reach the others through chat. */
    static void apply() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        server.func_71218_a(0).func_82736_K().func_82764_b("announceAdvancements", "false");
    }
}
