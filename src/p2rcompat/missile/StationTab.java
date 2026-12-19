package p2rcompat.missile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Client: adds the «Пуск» tab to Galactic Research's mission control station, next to its «Місії» and «Локатор» tabs
 * (on both of its screens). The station's position is the last one the player right-clicked.
 */
public final class StationTab {

    private static final String MISSIONS = "igentuman.galacticresearch.client.gui.MCS.GuiMissionControlStation";
    private static final String LOCATOR = "igentuman.galacticresearch.client.gui.MCS.GuiMissionControlStationLocator";
    private static final int BUTTON_ID = 2602;

    private static BlockPos station;

    @SubscribeEvent
    public void rightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isRemote && Control.isStation(event.getWorld(), event.getPos())) station = event.getPos();
    }

    @SubscribeEvent
    public void initGui(GuiScreenEvent.InitGuiEvent.Post event) {
        String name = event.getGui().getClass().getName();
        if (station == null || !(event.getGui() instanceof GuiContainer) || !(MISSIONS.equals(name) || LOCATOR.equals(name))) return;
        GuiContainer gui = (GuiContainer) event.getGui();
        event.getButtonList().add(new Tab(gui.getGuiLeft() + 144, gui.getGuiTop() - 7, station));
    }

    /** The tab itself: drawn like the station's inactive tabs; a click asks the server for the missiles' screen. */
    private static final class Tab extends GuiButton {
        private final BlockPos pos;

        Tab(int x, int y, BlockPos pos) {
            super(BUTTON_ID, x, y, 32, 16, "");
            this.pos = pos;
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (!visible) return;
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            mc.getTextureManager().bindTexture(ControlGui.STATION_TEXTURE);
            ControlGui.stationTab(this, x, y, width, false);
            mc.fontRenderer.drawString(I18n.format("p2rcompat.control.tab"), x + 5, y + 4, 0x404040);
        }

        @Override
        public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
            if (!super.mousePressed(mc, mouseX, mouseY)) return false;
            Missiles.net.sendToServer(new MissileNet.ToServer(MissileNet.ToServer.OPEN, pos.toLong(), 0, 0, 0, 0));
            return true;
        }
    }
}
