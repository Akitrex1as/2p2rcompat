package p2rcompat.text;

import net.minecraft.client.resources.I18n;

import java.util.Locale;

public final class HardcodedText {

    private HardcodedText() {
    }

    // Galacticraft and AsmodeusCore hardcode some lines, so look them up by key at the moment they are shown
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
