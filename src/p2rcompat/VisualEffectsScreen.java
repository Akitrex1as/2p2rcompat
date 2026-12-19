package p2rcompat;

import com.creativemd.creativecore.CreativeCore;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import team.creative.enhancedvisuals.api.Visual;
import team.creative.enhancedvisuals.api.VisualCategory;
import team.creative.enhancedvisuals.api.VisualHandler;
import team.creative.enhancedvisuals.client.VisualManager;
import team.creative.enhancedvisuals.client.sound.SoundMuteHandler;
import team.creative.enhancedvisuals.common.handler.VisualHandlers;
import team.creative.enhancedvisuals.common.visual.VisualRegistry;

/**
 * Options -> "Visual effects": switches for Enhanced Visuals (players' request 2026-12-18: the red pulsing screen at
 * low health annoys some of them). The mod's own settings are buried in the mod list and have hundreds of fields.
 * The switches are the mod's own "enabled" fields, saved by CreativeCore into config/enhancedvisuals-client.json, so
 * both screens always agree. What is already on the screen goes away at once.
 */
public final class VisualEffectsScreen extends GuiScreen {
    private static final int OPEN = 26020, ALL = 1, DONE = 2, FIRST = 10;
    private static final String[] NAMES = {"lowhealth", "damage", "explosion", "hunger", "enderman", "splash", "sand", "potion"};

    private final GuiScreen parent;

    private VisualEffectsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    private static VisualHandler handler(int i) {
        switch (i) {
            case 0: return VisualHandlers.HEARTBEAT;
            case 1: return VisualHandlers.DAMAGE;
            case 2: return VisualHandlers.EXPLOSION;
            case 3: return VisualHandlers.SATURATION;
            case 4: return VisualHandlers.SLENDER;
            case 5: return VisualHandlers.SPLASH;
            case 6: return VisualHandlers.SAND;
            default: return VisualHandlers.POTION;
        }
    }

    @Override
    public void initGui() {
        buttonList.clear();
        int x = width / 2, y = height / 6;
        buttonList.add(new GuiButton(ALL, x - 155, y, 310, 20, ""));
        for (int i = 0; i < NAMES.length; i++) {
            buttonList.add(new GuiButton(FIRST + i, i % 2 == 0 ? x - 155 : x + 5, y + 32 + i / 2 * 24, 150, 20, ""));
        }
        buttonList.add(new GuiButton(DONE, x - 100, y + 140, 200, 20, I18n.format("gui.done")));
        label();
    }

    private void label() {
        int on = 0, all = 0;
        for (VisualHandler h : VisualRegistry.handlers()) {
            all++;
            if (h.enabled) on++;
        }
        for (GuiButton b : buttonList) {
            if (b.id == ALL) {
                b.displayString = I18n.format("p2rcompat.effects.all") + ": "
                        + I18n.format(on == all ? "options.on" : on == 0 ? "options.off" : "p2rcompat.effects.some");
            } else if (b.id >= FIRST) {
                int i = b.id - FIRST;
                b.displayString = I18n.format("p2rcompat.effects." + NAMES[i]) + ": "
                        + I18n.format(handler(i).enabled ? "options.on" : "options.off");
            }
        }
    }

    @Override
    public void actionPerformed(GuiButton button) {
        int id = button.id;
        if (id == DONE) {
            mc.displayGuiScreen(parent);
            return;
        }
        if (id == ALL) {
            boolean any = false;
            for (VisualHandler h : VisualRegistry.handlers()) any |= h.enabled;
            for (VisualHandler h : VisualRegistry.handlers()) set(h, !any);             // anything on -> everything off
        } else if (id >= FIRST) {
            VisualHandler h = handler(id - FIRST);
            set(h, !h.enabled);
        }
        label();
        CreativeCore.configHandler.save("enhancedvisuals", Side.CLIENT);
    }

    private static void set(VisualHandler h, boolean on) {
        h.enabled = on;
        if (on) return;
        for (VisualCategory c : VisualCategory.values()) {
            List<Visual> list = (List<Visual>) (List) VisualManager.visuals(c);
            if (list == null) continue;
            for (Visual v : new ArrayList<Visual>(list)) {
                if (v.handler != h) continue;
                if (v.endless) {
                    // kept by its handler for good: 1 = full colours for the hunger shader, 0 = invisible for the rest
                    v.setOpacityInternal(h == VisualHandlers.SATURATION ? 1 : 0);
                } else {
                    v.removeFromDisplay();
                    list.remove(v);
                }
            }
        }
        if (h == VisualHandlers.EXPLOSION && SoundMuteHandler.isMuting) SoundMuteHandler.endMuting();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, I18n.format("p2rcompat.effects.title"), width / 2, 15, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partial);
        for (GuiButton b : buttonList) {
            if (b.id < FIRST || mouseX < b.x || mouseY < b.y
                    || mouseX >= b.x + b.width || mouseY >= b.y + 20) continue;
            drawHoveringText(fontRenderer.listFormattedStringToWidth(I18n.format("p2rcompat.effects." + NAMES[b.id - FIRST] + ".tip"), 200),
                    mouseX, mouseY);
        }
    }

    /** The button on the Options screen. Its place is free: Universal Tweaks removes the snooper button there. */
    public static final class Opener {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onInit(GuiScreenEvent.InitGuiEvent.Post event) {
            GuiScreen s = event.getGui();
            if (s == null || !"net.minecraft.client.gui.GuiOptions".equals(s.getClass().getName())) return;
            List<GuiButton> buttons = (List<GuiButton>) event.getButtonList();
            int x = s.width / 2 + 5, y = s.height / 6 + 114;
            for (GuiButton b : buttons) {
                if (b.visible && b.x < x + 150 && b.x + b.width > x
                        && Math.abs(b.y - y) < 20) {
                    y += 24;                                                            // taken after all: the gap above "Done"
                    break;
                }
            }
            buttons.add(new GuiButton(OPEN, x, y, 150, 20, I18n.format("p2rcompat.effects.open")));
        }

        @SubscribeEvent
        public void onClick(GuiScreenEvent.ActionPerformedEvent.Post event) {
            GuiScreen s = event.getGui();
            if (event.getButton().id == OPEN && "net.minecraft.client.gui.GuiOptions".equals(s.getClass().getName())) {
                s.mc.displayGuiScreen(new VisualEffectsScreen(s));
            }
        }
    }
}
