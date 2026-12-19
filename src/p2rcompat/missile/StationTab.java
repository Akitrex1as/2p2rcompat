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
        if (event.getWorld().field_72995_K && Control.isStation(event.getWorld(), event.getPos())) station = event.getPos();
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
        public void func_191745_a(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (!field_146125_m) return;
            GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
            mc.func_110434_K().func_110577_a(ControlGui.STATION_TEXTURE);
            ControlGui.stationTab(this, field_146128_h, field_146129_i, field_146120_f, false);
            mc.field_71466_p.func_78276_b(I18n.func_135052_a("p2rcompat.control.tab"), field_146128_h + 5, field_146129_i + 4, 0x404040);
        }

        @Override
        public boolean func_146116_c(Minecraft mc, int mouseX, int mouseY) {
            if (!super.func_146116_c(mc, mouseX, mouseY)) return false;
            Missiles.net.sendToServer(new MissileNet.ToServer(MissileNet.ToServer.OPEN, pos.func_177986_g(), 0, 0, 0, 0));
            return true;
        }
    }
}
