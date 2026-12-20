package p2rcompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * The pack's key layout, for keyboards without a number pad and for a left hand on WASD. Hwyla, the atlas librarian
 * marks, the creative toolbar, the cinematic camera and FPS Reducer sat on the number pad or on Pause, which laptops
 * and compact keyboards lack. Once per layout version, every key still on the pack's old value moves to the new
 * one; a key the player picked for themselves stays. The new values also become the keys' defaults, so «Reset» in
 * the controls (or the key wizard, F7) goes back to the pack layout. The version is kept in
 * config/2p2rcompat-keys.properties.
 *
 * The key wizard marks two keys red when key and modifier match, whatever their context, so Hwyla's in-game keys
 * don't share JEI's screen keys: Shift+R / Shift+U for the recipe and uses of the block you look at (JEI keeps R / U
 * for the item under the cursor), O for Hwyla's overlay, Shift+O its settings, Alt+O liquids (JEI keeps Ctrl+O).
 */
public final class KeyDefaults {

    private static final int LAYOUT = 2;
    private static final File FILE = new File("config", "2p2rcompat-keys.properties");

    /** key description, new key, new modifier, then each earlier pack value (key, modifier); LWJGL 2 key codes */
    private static final Object[][] MOVES = {
            {"waila.keybind.wailadisplay", 24, KeyModifier.NONE, 79, KeyModifier.NONE},                 // numpad 1 -> O
            {"waila.keybind.wailaconfig", 24, KeyModifier.SHIFT, 82, KeyModifier.NONE,                  // numpad 0, Ctrl+O
                    24, KeyModifier.CONTROL},                                                           //   -> Shift+O
            {"waila.keybind.liquid", 24, KeyModifier.ALT, 80, KeyModifier.NONE, 24, KeyModifier.SHIFT}, // numpad 2, Shift+O -> Alt+O
            {"waila.keybind.recipe", 19, KeyModifier.SHIFT, 81, KeyModifier.NONE, 19, KeyModifier.NONE}, // numpad 3, R -> Shift+R
            {"waila.keybind.usage", 22, KeyModifier.SHIFT, 75, KeyModifier.NONE, 22, KeyModifier.NONE},  // numpad 4, U -> Shift+U
            {"key.aaam.librarian", 21, KeyModifier.SHIFT, 77, KeyModifier.NONE},                        // numpad 6 -> Shift+Y
            {"key.saveToolbarActivator", 52, KeyModifier.NONE, 72, KeyModifier.NONE},                   // numpad 8 -> .
            {"key.smoothCamera", 64, KeyModifier.NONE, 76, KeyModifier.NONE},                           // numpad 5 -> F6
            {"key.spectatorOutlines", 0, KeyModifier.NONE, 71, KeyModifier.NONE},                       // numpad 7 -> none
            {"FpsReducer.key.forceIdle", 207, KeyModifier.NONE, 197, KeyModifier.NONE},                 // Pause -> End
            {"FpsReducer.key.guiOpen", 207, KeyModifier.SHIFT, 207, KeyModifier.NONE},                  // End -> Shift+End
    };

    /**
     * The same for Demonica, whose keys sat on Hwyla's O, the sensor goggles' K and JEI's R. It names its keys by the
     * translated text, so after a change of language the game no longer knows them and they are back on those three:
     * they move at every start, not once.
     */
    private static final Object[][] SHADER_MOVES = {
            {"iris.keybind.toggleShaders", 25, KeyModifier.NONE, 37, KeyModifier.NONE},                 // K -> P
            {"iris.keybind.shaderPackSelection", 25, KeyModifier.SHIFT, 24, KeyModifier.NONE},          // O -> Shift+P
            {"iris.keybind.reload", 0, KeyModifier.NONE, 19, KeyModifier.NONE},                         // R -> none
    };

    private boolean done;

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (done || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings == null || mc.gameSettings.keyBindings == null) return;
        done = true;
        try {
            apply(mc);
        } catch (RuntimeException e) {
            System.out.println("[2P2Rcompat] Клавіші: " + e);
        }
    }

    private static void apply(Minecraft mc) {
        Properties p = new Properties();
        if (FILE.isFile()) {
            try (InputStream in = new FileInputStream(FILE)) {
                p.load(in);
            } catch (IOException ignored) {
            }
        }
        int seen;
        try {
            seen = Integer.parseInt(p.getProperty("layout", "0").trim());
        } catch (NumberFormatException e) {
            seen = 0;
        }
        int moved = 0;
        for (KeyBinding kb : mc.gameSettings.keyBindings) {
            for (Object[] m : MOVES) {
                if (m[0].equals(kb.getKeyDescription()) && move(kb, m, seen < LAYOUT)) moved++;
            }
            for (Object[] m : SHADER_MOVES) {
                if (I18n.format((String) m[0]).equals(kb.getKeyDescription()) && move(kb, m, true)) moved++;
            }
        }
        if (moved > 0) {
            KeyBinding.resetKeyBindingArrayAndHash();
            mc.gameSettings.saveOptions();
        }
        if (seen < LAYOUT) {
            p.setProperty("layout", String.valueOf(LAYOUT));
            FILE.getParentFile().mkdirs();
            try (OutputStream out = new FileOutputStream(FILE)) {
                p.store(out, "2P2Rcompat key layout version: keys still on the old pack values were moved once");
            } catch (IOException e) {
                System.out.println("[2P2Rcompat] Не вдалося записати " + FILE + ": " + e);
            }
            System.out.println("[2P2Rcompat] Клавіші збірки (версія " + LAYOUT + "): перепризначено " + moved);
        }
    }

    /** Gives the key its pack default and, if asked, moves it there from an old value. */
    private static boolean move(KeyBinding kb, Object[] m, boolean fromOldValues) {
        setDefault(kb, (Integer) m[1], (KeyModifier) m[2]);
        for (int i = 3; fromOldValues && i + 1 < m.length; i += 2) {
            if (kb.getKeyCode() == (Integer) m[i] && kb.getKeyModifier() == m[i + 1]) {
                kb.setKeyModifierAndCode((KeyModifier) m[2], (Integer) m[1]);
                return true;
            }
        }
        return false;
    }

    private static void setDefault(KeyBinding kb, int code, KeyModifier mod) {
        set(kb, code, "field_151472_e", "keyCodeDefault");
        set(kb, mod, "keyModifierDefault");
    }

    private static void set(KeyBinding kb, Object value, String... names) {
        for (String n : names) {
            try {
                Field f = KeyBinding.class.getDeclaredField(n);
                f.setAccessible(true);
                f.set(kb, value);
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
    }
}
