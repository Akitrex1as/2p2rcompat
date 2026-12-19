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
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.field_71439_g == null || mc.field_71439_g.field_70170_p == null
                || mc.field_71439_g.field_70170_p.field_73011_w.getDimension() != dimension) {
            return 0;
        }
        if (waited == PATIENCE) {
            mc.func_147108_a((GuiScreen) null);
            // Galacticraft opens the screen again every tick while this is set
            TickHandlerClient.teleportingGui = null;
        }
        return waited + 1;
    }
}
