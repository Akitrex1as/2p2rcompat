package p2rcompat;

import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/**
 * Closes Galacticraft's travelling screen when it would stay for good. It waits for the player to start falling in the
 * new world, so someone who arrives without falling (flying in creative mode, held up by something) never gets out of
 * it: Escape does not close it either. Client only.
 */
public final class TravelScreen {

    /** Ticks in the new world after which the screen closes anyway (5 s); a falling player closes it at once. */
    private static final int PATIENCE = 100;

    private TravelScreen() {
    }

    /** Called every tick of the screen with the world it waits for and the ticks so far; returns the new count. */
    public static int tick(int dimension, int waited) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.player.world == null
                || mc.player.world.provider.getDimension() != dimension) {
            return 0;
        }
        if (waited == PATIENCE) {
            mc.displayGuiScreen((GuiScreen) null);
            // Galacticraft opens the screen again every tick while this is set
            TickHandlerClient.teleportingGui = null;
        }
        return waited + 1;
    }
}
