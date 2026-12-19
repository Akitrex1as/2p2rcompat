package p2rcompat.asm;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Saro's Skin Changer has no language files: its screens, file dialog and chat messages are German and English
 * strings written into the code. This swaps those exact string constants for Ukrainian ones while the classes load.
 * Only whole-string matches inside the mod's own classes are replaced, so its NBT keys and log lines stay as they are.
 */
public class SaroTextTransformer implements IClassTransformer {
    private static final String PREFIX = "com.sarocesch.sarosskinchanger.";
    private static final Map<String, String> T = new HashMap<>();

    static {
        T.put("[DEV] Reload-Funktion wurde entfernt und wird neu implementiert.", "\u041f\u0435\u0440\u0435\u0437\u0430\u0432\u0430\u043d\u0442\u0430\u0436\u0435\u043d\u043d\u044f \u0441\u043a\u0456\u043d\u0456\u0432 \u043f\u043e\u043a\u0438 \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u043d\u0435.");
        T.put("[DEV] Reset-Funktion wurde entfernt und wird neu implementiert.", "\u0421\u043a\u0438\u0434\u0430\u043d\u043d\u044f \u0441\u043a\u0456\u043d\u0430 \u0446\u0456\u0454\u044e \u043a\u043e\u043c\u0430\u043d\u0434\u043e\u044e \u043f\u043e\u043a\u0438 \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u043d\u0435.");
        T.put("Setze deinen Skin auf den Original-Minecraft-Skin zur\u00fcck...", "\u041f\u043e\u0432\u0435\u0440\u0442\u0430\u044e \u0442\u0432\u0456\u0439 \u043e\u0440\u0438\u0433\u0456\u043d\u0430\u043b\u044c\u043d\u0438\u0439 \u0441\u043a\u0456\u043d Minecraft...");
        T.put("Skin erfolgreich auf deinen Original-Minecraft-Skin zur\u00fcckgesetzt!", "\u0421\u043a\u0456\u043d \u043f\u043e\u0432\u0435\u0440\u043d\u0443\u0442\u043e \u0434\u043e \u043e\u0440\u0438\u0433\u0456\u043d\u0430\u043b\u044c\u043d\u043e\u0433\u043e \u0441\u043a\u0456\u043d\u0430 Minecraft!");
        T.put("Fehler beim Zur\u00fccksetzen des Skins!", "\u041d\u0435 \u0432\u0434\u0430\u043b\u043e\u0441\u044f \u0441\u043a\u0438\u043d\u0443\u0442\u0438 \u0441\u043a\u0456\u043d!");
        T.put("\u00d6ffne Skin-Changer GUI...", "\u0412\u0456\u0434\u043a\u0440\u0438\u0432\u0430\u044e \u0432\u0456\u043a\u043d\u043e \u0437\u043c\u0456\u043d\u0438 \u0441\u043a\u0456\u043d\u0430...");
        T.put("Datei ausw\u00e4hlen", "\u0412\u0438\u0431\u0440\u0430\u0442\u0438 \u0444\u0430\u0439\u043b");
        T.put("Use Skin", "\u0417\u0430\u0441\u0442\u043e\u0441\u0443\u0432\u0430\u0442\u0438 \u0441\u043a\u0456\u043d");
        T.put("Reset to Default Skin", "\u0421\u0442\u0430\u043d\u0434\u0430\u0440\u0442\u043d\u0438\u0439 \u0441\u043a\u0456\u043d");
        T.put("Server Skins", "\u0421\u043a\u0456\u043d\u0438 \u0441\u0435\u0440\u0432\u0435\u0440\u0430");
        T.put("(Keine Vorschau verf\u00fcgbar)", "(\u041f\u043e\u043f\u0435\u0440\u0435\u0434\u043d\u0456\u0439 \u043f\u0435\u0440\u0435\u0433\u043b\u044f\u0434 \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u043d\u0438\u0439)");
        T.put("Keine Datei ausgew\u00e4hlt", "\u0424\u0430\u0439\u043b \u043d\u0435 \u0432\u0438\u0431\u0440\u0430\u043d\u043e");
        T.put("Fehler: Spieler nicht gefunden!", "\u041f\u043e\u043c\u0438\u043b\u043a\u0430: \u0433\u0440\u0430\u0432\u0446\u044f \u043d\u0435 \u0437\u043d\u0430\u0439\u0434\u0435\u043d\u043e!");
        T.put("Setze Skin zur\u00fcck auf Original...", "\u041f\u043e\u0432\u0435\u0440\u0442\u0430\u044e \u043e\u0440\u0438\u0433\u0456\u043d\u0430\u043b\u044c\u043d\u0438\u0439 \u0441\u043a\u0456\u043d...");
        T.put("Skin zur\u00fcckgesetzt auf Original!", "\u0421\u043a\u0456\u043d \u043f\u043e\u0432\u0435\u0440\u043d\u0443\u0442\u043e \u0434\u043e \u043e\u0440\u0438\u0433\u0456\u043d\u0430\u043b\u044c\u043d\u043e\u0433\u043e!");
        T.put("Fehler beim Zur\u00fccksetzen: ", "\u041f\u043e\u043c\u0438\u043b\u043a\u0430 \u0441\u043a\u0438\u0434\u0430\u043d\u043d\u044f: ");
        T.put("Skin aktualisiert und angewendet!", "\u0421\u043a\u0456\u043d \u043e\u043d\u043e\u0432\u043b\u0435\u043d\u043e \u0439 \u0437\u0430\u0441\u0442\u043e\u0441\u043e\u0432\u0430\u043d\u043e!");
        T.put("Skin aktualisiert und angewendet: ", "\u0421\u043a\u0456\u043d \u043e\u043d\u043e\u0432\u043b\u0435\u043d\u043e \u0439 \u0437\u0430\u0441\u0442\u043e\u0441\u043e\u0432\u0430\u043d\u043e: ");
        T.put("Skin hochgeladen und angewendet!", "\u0421\u043a\u0456\u043d \u0437\u0430\u0432\u0430\u043d\u0442\u0430\u0436\u0435\u043d\u043e \u0439 \u0437\u0430\u0441\u0442\u043e\u0441\u043e\u0432\u0430\u043d\u043e!");
        T.put("Skin hochgeladen und angewendet: ", "\u0421\u043a\u0456\u043d \u0437\u0430\u0432\u0430\u043d\u0442\u0430\u0436\u0435\u043d\u043e \u0439 \u0437\u0430\u0441\u0442\u043e\u0441\u043e\u0432\u0430\u043d\u043e: ");
        T.put("Fehler beim Hochladen: ", "\u041f\u043e\u043c\u0438\u043b\u043a\u0430 \u0437\u0430\u0432\u0430\u043d\u0442\u0430\u0436\u0435\u043d\u043d\u044f: ");
        T.put("Datei ausgew\u00e4hlt: ", "\u0412\u0438\u0431\u0440\u0430\u043d\u043e \u0444\u0430\u0439\u043b: ");
        T.put(" KB", " \u041a\u0411");
        T.put("W\u00e4hle eine Skin-Textur", "\u0412\u0438\u0431\u0435\u0440\u0456\u0442\u044c \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u0443 \u0441\u043a\u0456\u043d\u0430");
        T.put("Bilddateien (*.png, *.jpg, *.jpeg, *.webp)", "\u0417\u043e\u0431\u0440\u0430\u0436\u0435\u043d\u043d\u044f (*.png, *.jpg, *.jpeg, *.webp)");
        T.put("Ausw\u00e4hlen", "\u0412\u0438\u0431\u0440\u0430\u0442\u0438");
        T.put(" Skin-Dateien gefunden in: ", " \u0444\u0430\u0439\u043b(\u0456\u0432) \u0441\u043a\u0456\u043d\u0456\u0432 \u0437\u043d\u0430\u0439\u0434\u0435\u043d\u043e \u0432: ");
        T.put("Seite ", "\u0421\u0442\u043e\u0440\u0456\u043d\u043a\u0430 ");
        T.put(" von ", " \u0437 ");
        T.put("Keine Skins gefunden", "\u0421\u043a\u0456\u043d\u0456\u0432 \u043d\u0435 \u0437\u043d\u0430\u0439\u0434\u0435\u043d\u043e");
        T.put("Skin ausgew\u00e4hlt: ", "\u0412\u0438\u0431\u0440\u0430\u043d\u043e \u0441\u043a\u0456\u043d: ");
        T.put("Fehler beim Ausw\u00e4hlen: ", "\u041f\u043e\u043c\u0438\u043b\u043a\u0430 \u0432\u0438\u0431\u043e\u0440\u0443: ");
        T.put("Loslassen, um die Datei zu verwenden", "\u0412\u0456\u0434\u043f\u0443\u0441\u0442\u0456\u0442\u044c, \u0449\u043e\u0431 \u0432\u0438\u043a\u043e\u0440\u0438\u0441\u0442\u0430\u0442\u0438 \u0444\u0430\u0439\u043b");
        T.put("Dieser Dateityp wird nicht unterst\u00fctzt", "\u0426\u0435\u0439 \u0442\u0438\u043f \u0444\u0430\u0439\u043b\u0443 \u043d\u0435 \u043f\u0456\u0434\u0442\u0440\u0438\u043c\u0443\u0454\u0442\u044c\u0441\u044f");
        T.put("Akzeptierte Formate: PNG, JPG, JPEG, WEBP", "\u041f\u0456\u0434\u0442\u0440\u0438\u043c\u0443\u0432\u0430\u043d\u0456 \u0444\u043e\u0440\u043c\u0430\u0442\u0438: PNG, JPG, JPEG, WEBP");
        T.put("Ung\u00fcltiges Format: ", "\u041d\u0435\u043f\u0456\u0434\u0442\u0440\u0438\u043c\u0443\u0432\u0430\u043d\u0438\u0439 \u0444\u043e\u0440\u043c\u0430\u0442: ");
        T.put(" (nur PNG, JPG, JPEG, WEBP)", " (\u043b\u0438\u0448\u0435 PNG, JPG, JPEG, WEBP)");
        T.put("Fehler: ", "\u041f\u043e\u043c\u0438\u043b\u043a\u0430: ");
        T.put("Skin-Datei hierher ziehen", "\u041f\u0435\u0440\u0435\u0442\u044f\u0433\u043d\u0456\u0442\u044c \u0444\u0430\u0439\u043b \u0441\u043a\u0456\u043d\u0430 \u0441\u044e\u0434\u0438");
        T.put("Ziehe deine Skin-Datei hierher", "\u041f\u0435\u0440\u0435\u0442\u044f\u0433\u043d\u0456\u0442\u044c \u0441\u044e\u0434\u0438 \u0444\u0430\u0439\u043b \u0441\u0432\u043e\u0433\u043e \u0441\u043a\u0456\u043d\u0430");
        T.put("Durchsuchen...", "\u041e\u0433\u043b\u044f\u0434...");
        T.put("Abbrechen", "\u0421\u043a\u0430\u0441\u0443\u0432\u0430\u0442\u0438");
        T.put("Fehler beim Senden der Skin an den Server: ", "\u041d\u0435 \u0432\u0434\u0430\u043b\u043e\u0441\u044f \u043d\u0430\u0434\u0456\u0441\u043b\u0430\u0442\u0438 \u0441\u043a\u0456\u043d \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440: ");
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || transformedName == null || !transformedName.startsWith(PREFIX)) {
            return basicClass;
        }
        final boolean[] changed = {false};
        ClassReader reader = new ClassReader(basicClass);
        ClassWriter writer = new ClassWriter(0);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String mName, String desc, String sig, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM9, super.visitMethod(access, mName, desc, sig, exceptions)) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof String) {
                            String uk = T.get(value);
                            if (uk != null) {
                                changed[0] = true;
                                value = uk;
                            }
                        }
                        super.visitLdcInsn(value);
                    }
                };
            }
        }, 0);
        return changed[0] ? writer.toByteArray() : basicClass;
    }
}
