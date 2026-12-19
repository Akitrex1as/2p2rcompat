package p2rcompat;

import de.shyrik.atlasextras.core.Configuration;
import hunternif.mc.atlas.client.gui.GuiAtlas;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Atlas Extras writes the position, biome and time of the open atlas under the book, during the HUD pass. With a big
 * GUI scale there is no free space around the book (under it is the hotbar), so AtlasInfoMixin only collects those
 * lines here and they are drawn after the book itself, in its top left corner on a dark translucent strip.
 */
public final class AtlasInfoOverlay {
    private static final String[] LINES = new String[8];
    private static FontRenderer font;

    public static void collect(FontRenderer fr, int line, String text) {
        if (line < 0 || line >= LINES.length) return;
        font = fr;
        LINES[line] = text;
    }

    @SubscribeEvent
    public void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (font == null) return;
        try {
            if (!(event.getGui() instanceof GuiAtlas)) return;
            GuiAtlas gui = (GuiAtlas) event.getGui();
            int x = gui.getGuiX() + 20, y = gui.getGuiY() + 14;
            int step = font.field_78288_b + 2;
            int width = 0, count = 0;
            for (String s : LINES) if (s != null) { width = Math.max(width, font.func_78256_a(s)); count++; }
            if (count == 0) return;
            Gui.func_73734_a(x - 3, y - 3, x + width + 3, y + count * step + 1, 0x90000000);
            int row = 0;
            for (String s : LINES) {
                if (s == null) continue;
                font.func_175065_a(s, x, y + row * step, Configuration.HUD.RGB, true);
                row++;
            }
        } finally {
            java.util.Arrays.fill(LINES, null);
        }
    }
}
