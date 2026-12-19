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
        server.getWorld(0).getGameRules().setOrCreateGameRule("announceAdvancements", "false");
    }
}
