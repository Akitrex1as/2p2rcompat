package p2rcompat.missile;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * The «Пуск» tab of Galactic Research's mission control station: pick one of the missiles standing on pads nearby,
 * pick the body, type the target's X and Z, set the target, launch. Laid out like the station's own tabs (same size,
 * same tab strip); the other two tabs take the player back to the station's screens. The server (Control) decides
 * everything; this only shows its answers. A GuiContainer (with an empty container) so JEI's item list stays beside
 * it, as it does beside the station's own tabs.
 */
public final class ControlGui extends GuiContainer {

    static final ResourceLocation STATION_TEXTURE =
            new ResourceLocation("galacticresearch", "textures/gui/container/mission_control_station.png");
    private static final int W = 176, H = 201, TEXT = 0x404040, LACKING = 0xAA0000;
    private static final int PREV = 0, NEXT = 1, BODY = 2, SET = 3, LAUNCH = 4;

    private MissileNet.ToClient data;
    private int selectedId = -1;
    private int body;
    private GuiTextField fieldX, fieldZ;
    private GuiButton prev, next, bodyButton, set, launch;
    private int ticks;
    /** Typed but not yet set targets, per station and missile: {world, X, Z}. Kept while the game runs. */
    private static final java.util.Map<String, String[]> DRAFTS = new java.util.HashMap<>();

    private ControlGui(MissileNet.ToClient data) {
        super(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return true;
            }
        });
        xSize = W;
        ySize = H;
        this.data = data;
        MissileNet.Entry e = selected();
        if (e != null) selectedId = e.id;
    }

    /** From the server: open the tab, or refresh it. */
    static void receive(MissileNet.ToClient m) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.currentScreen instanceof ControlGui && ((ControlGui) mc.currentScreen).data.pos == m.pos) {
                ((ControlGui) mc.currentScreen).update(m);
                return;
            }
            // straight from screen to screen: closing first would grab the mouse and centre it. The server has
            // already closed the station's container (Control, on OPEN).
            mc.displayGuiScreen(new ControlGui(m));
        });
    }

    private MissileNet.Entry selected() {
        for (MissileNet.Entry e : data.missiles) if (e.id == selectedId) return e;
        return data.missiles.isEmpty() ? null : data.missiles.get(0);
    }

    private int index() {
        MissileNet.Entry e = selected();
        return e == null ? -1 : data.missiles.indexOf(e);
    }

    private void update(MissileNet.ToClient m) {
        this.data = m;
        MissileNet.Entry e = selected();
        selectedId = e == null ? -1 : e.id;
        if (body >= data.bodies.size()) body = 0;
        refresh();
    }

    private String draftKey(MissileNet.Entry e) {
        return data.pos + ":" + e.id;
    }

    /** Remembers what is typed for the selected missile, to find it again when the tab is opened later. */
    private void saveDraft() {
        MissileNet.Entry e = selected();
        if (e == null || fieldX == null || e.launched) return;
        int dim = data.bodies.isEmpty() ? data.here : data.bodies.get(body).dim;
        DRAFTS.put(draftKey(e), new String[] {String.valueOf(dim), fieldX.getText(), fieldZ.getText()});
    }

    /** Puts the selected missile's typed coordinates, or its target, or this body and empty fields into the controls. */
    private void loadTarget() {
        MissileNet.Entry e = selected();
        body = 0;
        String[] draft = e == null ? null : DRAFTS.get(draftKey(e));
        if (draft != null) {
            for (int i = 0; i < data.bodies.size(); i++) if (String.valueOf(data.bodies.get(i).dim).equals(draft[0])) body = i;
            fieldX.setText(draft[1]);
            fieldZ.setText(draft[2]);
        } else if (e != null && e.hasTarget) {
            for (int i = 0; i < data.bodies.size(); i++) if (data.bodies.get(i).dim == e.dim) body = i;
            fieldX.setText(String.valueOf(e.x));
            fieldZ.setText(String.valueOf(e.z));
        } else {
            fieldX.setText("");
            fieldZ.setText("");
        }
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    @Override
    public void initGui() {
        super.initGui();
        int left = left(), top = top();
        buttonList.clear();
        prev = new GuiButton(PREV, left + 7, top + 22, 20, 20, "<");
        next = new GuiButton(NEXT, left + W - 27, top + 22, 20, 20, ">");
        bodyButton = new GuiButton(BODY, left + 7, top + 92, W - 14, 20, "");
        set = new GuiButton(SET, left + 7, top + 140, 79, 20, I18n.format("p2rcompat.control.set"));
        launch = new GuiButton(LAUNCH, left + 90, top + 140, 79, 20, I18n.format("p2rcompat.control.launch"));
        buttonList.add(prev);
        buttonList.add(next);
        buttonList.add(bodyButton);
        buttonList.add(set);
        buttonList.add(launch);
        String oldX = fieldX == null ? null : fieldX.getText(), oldZ = fieldZ == null ? null : fieldZ.getText();
        fieldX = new GuiTextField(10, fontRenderer, left + 19, top + 118, 66, 14);
        fieldZ = new GuiTextField(11, fontRenderer, left + 102, top + 118, 66, 14);
        fieldX.setMaxStringLength(9);
        fieldZ.setMaxStringLength(9);
        if (oldX == null) loadTarget();
        else {
            fieldX.setText(oldX);
            fieldZ.setText(oldZ);
        }
        refresh();
    }

    private void refresh() {
        if (prev == null) return;
        MissileNet.Entry e = selected();
        boolean ready = e != null && !e.launched;
        prev.enabled = data.missiles.size() > 1;
        next.enabled = data.missiles.size() > 1;
        bodyButton.enabled = ready && data.bodies.size() > 1;
        MissileNet.Body b = data.bodies.isEmpty() ? null : data.bodies.get(body);
        String name = b == null ? "?" : I18n.format(b.key);
        if (b != null && e != null && b.minTier > e.tier) {
            bodyButton.displayString = I18n.format("p2rcompat.control.body_tier", name, b.minTier);
        } else {
            bodyButton.displayString = I18n.format("p2rcompat.control.body", name);
        }
        set.enabled = ready && b != null && e.tier >= b.minTier && number(fieldX) != null && number(fieldZ) != null;
        launch.enabled = ready && e.hasTarget && !e.warhead.isEmpty() && e.fuel >= e.need && enoughEnergy(e);
    }

    private static Integer number(GuiTextField f) {
        try {
            return Integer.valueOf(f.getText().trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void send(byte kind) {
        MissileNet.Entry e = selected();
        int dim = data.bodies.isEmpty() ? data.here : data.bodies.get(body).dim;
        Integer x = number(fieldX), z = number(fieldZ);
        Missiles.net.sendToServer(new MissileNet.ToServer(kind, data.pos, e == null ? 0 : e.id, dim,
                x == null ? 0 : x, z == null ? 0 : z));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (!button.enabled) return;
        int n = data.missiles.size();
        switch (button.id) {
            case PREV:
            case NEXT:
                if (n > 0) {
                    saveDraft();
                    int i = Math.floorMod(index() + (button.id == NEXT ? 1 : -1), n);
                    selectedId = data.missiles.get(i).id;
                    loadTarget();
                }
                break;
            case BODY:
                if (!data.bodies.isEmpty()) body = (body + 1) % data.bodies.size();
                break;
            case SET:
                send(MissileNet.ToServer.TARGET);
                break;
            case LAUNCH:
                send(MissileNet.ToServer.LAUNCH);
                break;
            default:
                break;
        }
        refresh();
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == 1) {
            mc.player.closeScreen();
            return;
        }
        if (key == 15) {   // Tab: between the two fields
            boolean x = fieldX.isFocused();
            fieldX.setFocused(!x);
            fieldZ.setFocused(x);
            return;
        }
        if (Character.isLetter(c) || (c > ' ' && c != '-' && !Character.isDigit(c))) return;
        fieldX.textboxKeyTyped(c, key);
        fieldZ.textboxKeyTyped(c, key);
        refresh();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        int left = left(), top = top();
        if (button == 0 && mouseY >= top - 7 && mouseY < top + 9) {
            if (mouseX >= left + 4 && mouseX < left + 74) {
                tab(MissileNet.ToServer.MISSIONS);
                return;
            }
            if (mouseX >= left + 74 && mouseX < left + 144) {
                tab(MissileNet.ToServer.LOCATOR);
                return;
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
        fieldX.mouseClicked(mouseX, mouseY, button);
        fieldZ.mouseClicked(mouseX, mouseY, button);
    }

    private void tab(byte kind) {
        mc.getSoundHandler().playSound(net.minecraft.client.audio.PositionedSoundRecord.getMasterRecord(
                net.minecraft.init.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        Missiles.net.sendToServer(new MissileNet.ToServer(kind, data.pos, 0, 0, 0, 0));
    }

    /** Closed (Esc, another tab, walked away): what is typed stays for next time. */
    @Override
    public void onGuiClosed() {
        saveDraft();
        super.onGuiClosed();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        fieldX.updateCursorCounter();
        fieldZ.updateCursorCounter();
        // fuel loaders keep filling: ask again now and then
        if (++ticks % 40 == 0) Missiles.net.sendToServer(new MissileNet.ToServer(MissileNet.ToServer.REFRESH, data.pos, 0, 0, 0, 0));
    }

    /** No slots: clicks beside the panel must not throw the held item or click the inventory on the server. */
    @Override
    public void handleMouseClick(Slot slot, int id, int button, ClickType type) {
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    /** A container panel in vanilla's style: light grey, white upper-left edge, dark lower-right edge, black rim. */
    static void panel(int x, int y, int w, int h) {
        Gui.drawRect(x + 1, y, x + w - 1, y + h, 0xFF000000);
        Gui.drawRect(x, y + 1, x + w, y + h - 1, 0xFF000000);
        Gui.drawRect(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF555555);
        Gui.drawRect(x + 1, y + 1, x + w - 3, y + h - 3, 0xFFFFFFFF);
        Gui.drawRect(x + 3, y + 3, x + w - 3, y + h - 3, 0xFFC6C6C6);
    }

    /** Draws one of the station's 70x16 tabs (active: the light one), cut to the width. */
    static void stationTab(Gui gui, int x, int y, int width, boolean active) {
        int v = active ? 140 : 124;
        gui.drawTexturedModalRect(x, y, 176, v, width - 4, 16);
        gui.drawTexturedModalRect(x + width - 4, y, 176 + 66, v, 4, 16);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        if (!data.status.isEmpty()) {
            String s = I18n.format(data.status, data.args.toArray());
            fontRenderer.drawSplitString(s, 10, 168, W - 20, TEXT);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int left = left(), top = top();
        panel(left, top + 5, W, H - 5);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(STATION_TEXTURE);
        stationTab(this, left + 4, top - 7, 70, false);
        stationTab(this, left + 74, top - 7, 70, false);
        stationTab(this, left + 144, top - 7, 32, true);
        fontRenderer.drawString(I18n.format("gui.mission_control_station.tab.missions"), left + 10, top - 3, TEXT);
        fontRenderer.drawString(I18n.format("gui.mission_control_station.tab.locator"), left + 80, top - 3, TEXT);
        fontRenderer.drawString(I18n.format("p2rcompat.control.tab"), left + 149, top - 3, TEXT);

        String title = I18n.format("p2rcompat.control.title");
        fontRenderer.drawString(title, left + 10, top + 10, TEXT);

        MissileNet.Entry e = selected();
        if (e == null) {
            fontRenderer.drawSplitString(I18n.format("p2rcompat.control.none"), left + 10, top + 48, W - 20, TEXT);
        } else {
            String head = I18n.format("p2rcompat.control.missile", index() + 1, data.missiles.size(), e.tier);
            fontRenderer.drawString(head, left + (W - fontRenderer.getStringWidth(head)) / 2, top + 28, TEXT);
            Block w = Warheads.block(e.warhead);
            String warhead = w == null ? I18n.format("p2rcompat.control.no_warhead") : new ItemStack(w).getDisplayName();
            // what keeps the missile on the pad is red
            line(left, top + 45, I18n.format("p2rcompat.control.warhead", warhead), w == null);
            line(left, top + 56, I18n.format("p2rcompat.control.fuel", e.fuel, e.need), !e.launched && e.fuel < e.need);
            // the creative missile takes no energy: only the station's own is shown
            if (data.power >= 0) line(left, top + 67, e.energy > 0
                    ? I18n.format("p2rcompat.control.energy", kilo(data.power), kilo(e.energy))
                    : I18n.format("p2rcompat.control.energy_free", kilo(data.power)), !e.launched && !enoughEnergy(e));
            String target = e.launched ? I18n.format("p2rcompat.control.in_flight")
                    : e.hasTarget ? I18n.format("p2rcompat.control.target", e.x, e.z, I18n.format(bodyKey(e.dim)))
                    : I18n.format("p2rcompat.control.no_target");
            line(left, top + 78, target, !e.launched && !e.hasTarget);
        }
        fontRenderer.drawString("X", left + 9, top + 121, TEXT);
        fontRenderer.drawString("Z", left + 92, top + 121, TEXT);
        fieldX.drawTextBox();
        fieldZ.drawTextBox();
    }

    /** 120000 as "120k": six-digit energies would not fit the line. */
    private static String kilo(int gj) {
        return gj >= 1000 ? gj / 1000 + "k" : String.valueOf(gj);
    }

    private void line(int left, int y, String s, boolean lacking) {
        fontRenderer.drawString(fontRenderer.trimStringToWidth(s, W - 20), left + 10, y, lacking ? LACKING : TEXT);
    }

    private boolean enoughEnergy(MissileNet.Entry e) {
        return e.energy <= 0 || data.power >= e.energy;
    }

    private String bodyKey(int dim) {
        for (MissileNet.Body b : data.bodies) if (b.dim == dim) return b.key;
        return "p2rcompat.control.unknown_body";
    }
}
