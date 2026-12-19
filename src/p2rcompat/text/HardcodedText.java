package p2rcompat.text;

import net.minecraft.client.resources.I18n;

import java.util.Locale;

/**
 * Translates lines that Galacticraft and AsmodeusCore write straight into their code. The mixins that catch such a line pass
 * it here; its key in our lang files is made from the English text: "Small Mode" in the section "map" is
 * p2rcompat.map.small_mode.
 */
public final class HardcodedText {

    private HardcodedText() {
    }

    /** The translation, or the message itself when the lang files have none. */
    public static String translate(String section, String message) {
        String trimmed = message.trim();
        String key = "p2rcompat." + section + "." + trimmed.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        if (!I18n.func_188566_a(key)) {
            return message;
        }
        // Units are appended right after a number, so keep the spacing around the text
        return message.substring(0, message.indexOf(trimmed)) + I18n.func_135052_a(key);
    }
}
