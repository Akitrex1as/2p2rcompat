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
            public boolean func_75145_c(EntityPlayer player) {
                return true;
            }
        });
        field_146999_f = W;
        field_147000_g = H;
        this.data = data;
        MissileNet.Entry e = selected();
        if (e != null) selectedId = e.id;
    }

    /** From the server: open the tab, or refresh it. */
    static void receive(MissileNet.ToClient m) {
        Minecraft mc = Minecraft.func_71410_x();
        mc.func_152344_a(() -> {
            if (mc.field_71462_r instanceof ControlGui && ((ControlGui) mc.field_71462_r).data.pos == m.pos) {
                ((ControlGui) mc.field_71462_r).update(m);
                return;
            }
            // straight from screen to screen: closing first would grab the mouse and centre it. The server has
            // already closed the station's container (Control, on OPEN).
            mc.func_147108_a(new ControlGui(m));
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
        DRAFTS.put(draftKey(e), new String[] {String.valueOf(dim), fieldX.func_146179_b(), fieldZ.func_146179_b()});
    }

    /** Puts the selected missile's typed coordinates, or its target, or this body and empty fields into the controls. */
    private void loadTarget() {
        MissileNet.Entry e = selected();
        body = 0;
        String[] draft = e == null ? null : DRAFTS.get(draftKey(e));
        if (draft != null) {
            for (int i = 0; i < data.bodies.size(); i++) if (String.valueOf(data.bodies.get(i).dim).equals(draft[0])) body = i;
            fieldX.func_146180_a(draft[1]);
            fieldZ.func_146180_a(draft[2]);
        } else if (e != null && e.hasTarget) {
            for (int i = 0; i < data.bodies.size(); i++) if (data.bodies.get(i).dim == e.dim) body = i;
            fieldX.func_146180_a(String.valueOf(e.x));
            fieldZ.func_146180_a(String.valueOf(e.z));
        } else {
            fieldX.func_146180_a("");
            fieldZ.func_146180_a("");
        }
    }

    private int left() {
        return (field_146294_l - W) / 2;
    }

    private int top() {
        return (field_146295_m - H) / 2;
    }

    @Override
    public void func_73866_w_() {
        super.func_73866_w_();
        int left = left(), top = top();
        field_146292_n.clear();
        prev = new GuiButton(PREV, left + 7, top + 22, 20, 20, "<");
        next = new GuiButton(NEXT, left + W - 27, top + 22, 20, 20, ">");
        bodyButton = new GuiButton(BODY, left + 7, top + 92, W - 14, 20, "");
        set = new GuiButton(SET, left + 7, top + 140, 79, 20, I18n.func_135052_a("p2rcompat.control.set"));
        launch = new GuiButton(LAUNCH, left + 90, top + 140, 79, 20, I18n.func_135052_a("p2rcompat.control.launch"));
        field_146292_n.add(prev);
        field_146292_n.add(next);
        field_146292_n.add(bodyButton);
        field_146292_n.add(set);
        field_146292_n.add(launch);
        String oldX = fieldX == null ? null : fieldX.func_146179_b(), oldZ = fieldZ == null ? null : fieldZ.func_146179_b();
        fieldX = new GuiTextField(10, field_146289_q, left + 19, top + 118, 66, 14);
        fieldZ = new GuiTextField(11, field_146289_q, left + 102, top + 118, 66, 14);
        fieldX.func_146203_f(9);
        fieldZ.func_146203_f(9);
        if (oldX == null) loadTarget();
        else {
            fieldX.func_146180_a(oldX);
            fieldZ.func_146180_a(oldZ);
        }
        refresh();
    }

    private void refresh() {
        if (prev == null) return;
        MissileNet.Entry e = selected();
        boolean ready = e != null && !e.launched;
        prev.field_146124_l = data.missiles.size() > 1;
        next.field_146124_l = data.missiles.size() > 1;
        bodyButton.field_146124_l = ready && data.bodies.size() > 1;
        MissileNet.Body b = data.bodies.isEmpty() ? null : data.bodies.get(body);
        String name = b == null ? "?" : I18n.func_135052_a(b.key);
        if (b != null && e != null && b.minTier > e.tier) {
            bodyButton.field_146126_j = I18n.func_135052_a("p2rcompat.control.body_tier", name, b.minTier);
        } else {
            bodyButton.field_146126_j = I18n.func_135052_a("p2rcompat.control.body", name);
        }
        set.field_146124_l = ready && b != null && e.tier >= b.minTier && number(fieldX) != null && number(fieldZ) != null;
        launch.field_146124_l = ready && e.hasTarget && !e.warhead.isEmpty() && e.fuel >= e.need && enoughEnergy(e);
    }

    private static Integer number(GuiTextField f) {
        try {
            return Integer.valueOf(f.func_146179_b().trim());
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
    protected void func_146284_a(GuiButton button) throws IOException {
        if (!button.field_146124_l) return;
        int n = data.missiles.size();
        switch (button.field_146127_k) {
            case PREV:
            case NEXT:
                if (n > 0) {
                    saveDraft();
                    int i = Math.floorMod(index() + (button.field_146127_k == NEXT ? 1 : -1), n);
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
    protected void func_73869_a(char c, int key) throws IOException {
        if (key == 1) {
            field_146297_k.field_71439_g.func_71053_j();
            return;
        }
        if (key == 15) {   // Tab: between the two fields
            boolean x = fieldX.func_146206_l();
            fieldX.func_146195_b(!x);
            fieldZ.func_146195_b(x);
            return;
        }
        if (Character.isLetter(c) || (c > ' ' && c != '-' && !Character.isDigit(c))) return;
        fieldX.func_146201_a(c, key);
        fieldZ.func_146201_a(c, key);
        refresh();
    }

    @Override
    protected void func_73864_a(int mouseX, int mouseY, int button) throws IOException {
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
        super.func_73864_a(mouseX, mouseY, button);
        fieldX.func_146192_a(mouseX, mouseY, button);
        fieldZ.func_146192_a(mouseX, mouseY, button);
    }

    private void tab(byte kind) {
        field_146297_k.func_147118_V().func_147682_a(net.minecraft.client.audio.PositionedSoundRecord.func_184371_a(
                net.minecraft.init.SoundEvents.field_187909_gi, 1.0F));
        Missiles.net.sendToServer(new MissileNet.ToServer(kind, data.pos, 0, 0, 0, 0));
    }

    /** Closed (Esc, another tab, walked away): what is typed stays for next time. */
    @Override
    public void func_146281_b() {
        saveDraft();
        super.func_146281_b();
    }

    @Override
    public void func_73876_c() {
        super.func_73876_c();
        fieldX.func_146178_a();
        fieldZ.func_146178_a();
        // fuel loaders keep filling: ask again now and then
        if (++ticks % 40 == 0) Missiles.net.sendToServer(new MissileNet.ToServer(MissileNet.ToServer.REFRESH, data.pos, 0, 0, 0, 0));
    }

    /** No slots: clicks beside the panel must not throw the held item or click the inventory on the server. */
    @Override
    public void func_184098_a(Slot slot, int id, int button, ClickType type) {
    }

    @Override
    public boolean func_73868_f() {
        return false;
    }

    /** A container panel in vanilla's style: light grey, white upper-left edge, dark lower-right edge, black rim. */
    static void panel(int x, int y, int w, int h) {
        Gui.func_73734_a(x + 1, y, x + w - 1, y + h, 0xFF000000);
        Gui.func_73734_a(x, y + 1, x + w, y + h - 1, 0xFF000000);
        Gui.func_73734_a(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF555555);
        Gui.func_73734_a(x + 1, y + 1, x + w - 3, y + h - 3, 0xFFFFFFFF);
        Gui.func_73734_a(x + 3, y + 3, x + w - 3, y + h - 3, 0xFFC6C6C6);
    }

    /** Draws one of the station's 70x16 tabs (active: the light one), cut to the width. */
    static void stationTab(Gui gui, int x, int y, int width, boolean active) {
        int v = active ? 140 : 124;
        gui.func_73729_b(x, y, 176, v, width - 4, 16);
        gui.func_73729_b(x + width - 4, y, 176 + 66, v, 4, 16);
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        func_146276_q_();
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void func_146979_b(int mouseX, int mouseY) {
        if (!data.status.isEmpty()) {
            String s = I18n.func_135052_a(data.status, data.args.toArray());
            field_146289_q.func_78279_b(s, 10, 168, W - 20, TEXT);
        }
    }

    @Override
    protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
        int left = left(), top = top();
        panel(left, top + 5, W, H - 5);
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
        field_146297_k.func_110434_K().func_110577_a(STATION_TEXTURE);
        stationTab(this, left + 4, top - 7, 70, false);
        stationTab(this, left + 74, top - 7, 70, false);
        stationTab(this, left + 144, top - 7, 32, true);
        field_146289_q.func_78276_b(I18n.func_135052_a("gui.mission_control_station.tab.missions"), left + 10, top - 3, TEXT);
        field_146289_q.func_78276_b(I18n.func_135052_a("gui.mission_control_station.tab.locator"), left + 80, top - 3, TEXT);
        field_146289_q.func_78276_b(I18n.func_135052_a("p2rcompat.control.tab"), left + 149, top - 3, TEXT);

        String title = I18n.func_135052_a("p2rcompat.control.title");
        field_146289_q.func_78276_b(title, left + 10, top + 10, TEXT);

        MissileNet.Entry e = selected();
        if (e == null) {
            field_146289_q.func_78279_b(I18n.func_135052_a("p2rcompat.control.none"), left + 10, top + 48, W - 20, TEXT);
        } else {
            String head = I18n.func_135052_a("p2rcompat.control.missile", index() + 1, data.missiles.size(), e.tier);
            field_146289_q.func_78276_b(head, left + (W - field_146289_q.func_78256_a(head)) / 2, top + 28, TEXT);
            Block w = Warheads.block(e.warhead);
            String warhead = w == null ? I18n.func_135052_a("p2rcompat.control.no_warhead") : new ItemStack(w).func_82833_r();
            // what keeps the missile on the pad is red
            line(left, top + 45, I18n.func_135052_a("p2rcompat.control.warhead", warhead), w == null);
            line(left, top + 56, I18n.func_135052_a("p2rcompat.control.fuel", e.fuel, e.need), !e.launched && e.fuel < e.need);
            // the creative missile takes no energy: only the station's own is shown
            if (data.power >= 0) line(left, top + 67, e.energy > 0
                    ? I18n.func_135052_a("p2rcompat.control.energy", kilo(data.power), kilo(e.energy))
                    : I18n.func_135052_a("p2rcompat.control.energy_free", kilo(data.power)), !e.launched && !enoughEnergy(e));
            String target = e.launched ? I18n.func_135052_a("p2rcompat.control.in_flight")
                    : e.hasTarget ? I18n.func_135052_a("p2rcompat.control.target", e.x, e.z, I18n.func_135052_a(bodyKey(e.dim)))
                    : I18n.func_135052_a("p2rcompat.control.no_target");
            line(left, top + 78, target, !e.launched && !e.hasTarget);
        }
        field_146289_q.func_78276_b("X", left + 9, top + 121, TEXT);
        field_146289_q.func_78276_b("Z", left + 92, top + 121, TEXT);
        fieldX.func_146194_f();
        fieldZ.func_146194_f();
    }

    /** 120000 as "120k": six-digit energies would not fit the line. */
    private static String kilo(int gj) {
        return gj >= 1000 ? gj / 1000 + "k" : String.valueOf(gj);
    }

    private void line(int left, int y, String s, boolean lacking) {
        field_146289_q.func_78276_b(field_146289_q.func_78269_a(s, W - 20), left + 10, y, lacking ? LACKING : TEXT);
    }

    private boolean enoughEnergy(MissileNet.Entry e) {
        return e.energy <= 0 || data.power >= e.energy;
    }

    private String bodyKey(int dim) {
        for (MissileNet.Body b : data.bodies) if (b.dim == dim) return b.key;
        return "p2rcompat.control.unknown_body";
    }
}
