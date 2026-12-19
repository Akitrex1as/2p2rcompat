package p2rcompat;

import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Celeritas Extra puts its "Extra Settings..." button on the video settings screen above "Done", where the option list
 * still draws its last row, so the button covers that row. It only checks other buttons, not the list. This runs after
 * it and puts both buttons side by side on the Done row, the layout Celeritas Extra itself falls back to.
 */
public final class ExtraSettingsButton {

    private static final int DONE = 200;

    private static final int SUBTITLES = 201;
    private static final int SOUND_OUTPUT = 300;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
        GuiScreen screen = event.getGui();
        if (screen == null) {
            return;
        }
        String name = screen.getClass().getName();
        if ("ichttt.mods.moresoundconfig.gui.GuiSound".equals(name)) {
            soundScreen(screen, (List<GuiButton>) event.getButtonList());
            return;
        }
        if (!"net.minecraft.client.gui.GuiVideoSettings".equals(name)) {
            return;
        }
        GuiButton extra = null;
        GuiButton done = null;
        for (GuiButton button : (List<GuiButton>) event.getButtonList()) {
            if (button.getClass().getName().endsWith("NothiriumOptionsAdapter$ExtraButton")) {
                extra = button;
            } else if (button.id == DONE) {
                done = button;
            }
        }
        if (extra == null || done == null || extra.y == done.y) {
            return;
        }
        int center = screen.width / 2;
        done.x = center - 100;
        done.width = 98;
        extra.x = center + 2;
        extra.y = done.y;
        extra.width = 98;
    }

    /**
     * More Sound Config puts its output-device button at a fixed height made for the vanilla sound screen. Mods add
     * sound categories here, so the subtitles button sits lower and the output button covers it, with Done pushed off
     * the screen. Subtitles and output share the subtitles row like the category rows above, and Done goes below them.
     */
    private static void soundScreen(GuiScreen screen, List<GuiButton> buttons) {
        GuiButton subtitles = null;
        GuiButton output = null;
        GuiButton done = null;
        for (GuiButton button : buttons) {
            if (button.id == SUBTITLES) {
                subtitles = button;
            } else if (button.id == SOUND_OUTPUT) {
                output = button;
            } else if (button.id == DONE) {
                done = button;
            }
        }
        if (subtitles == null || output == null || done == null) {
            return;
        }
        int center = screen.width / 2;
        subtitles.x = center - 155;
        subtitles.width = 150;
        output.x = center + 5;
        output.y = subtitles.y;
        output.width = 150;
        output.displayString = net.minecraft.client.Minecraft.getMinecraft().fontRenderer.trimStringToWidth(output.displayString, 142);
        done.x = center - 100;
        done.y = subtitles.y + 24;
        done.width = 200;
    }
}
