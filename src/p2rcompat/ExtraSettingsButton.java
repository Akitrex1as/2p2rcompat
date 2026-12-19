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
            } else if (button.field_146127_k == DONE) {
                done = button;
            }
        }
        if (extra == null || done == null || extra.field_146129_i == done.field_146129_i) {
            return;
        }
        int center = screen.field_146294_l / 2;
        done.field_146128_h = center - 100;
        done.field_146120_f = 98;
        extra.field_146128_h = center + 2;
        extra.field_146129_i = done.field_146129_i;
        extra.field_146120_f = 98;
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
            if (button.field_146127_k == SUBTITLES) {
                subtitles = button;
            } else if (button.field_146127_k == SOUND_OUTPUT) {
                output = button;
            } else if (button.field_146127_k == DONE) {
                done = button;
            }
        }
        if (subtitles == null || output == null || done == null) {
            return;
        }
        int center = screen.field_146294_l / 2;
        subtitles.field_146128_h = center - 155;
        subtitles.field_146120_f = 150;
        output.field_146128_h = center + 5;
        output.field_146129_i = subtitles.field_146129_i;
        output.field_146120_f = 150;
        output.field_146126_j = net.minecraft.client.Minecraft.func_71410_x().field_71466_p.func_78269_a(output.field_146126_j, 142);
        done.field_146128_h = center - 100;
        done.field_146129_i = subtitles.field_146129_i + 24;
        done.field_146120_f = 200;
    }
}
