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
 * Galacticraft's help messages (/gchelp and the hints on a player's first flights) link to wiki.micdoodle8.com, which
 * is gone. The chat JSON is glued together from string pieces: the visible text "wiki." + "micdoodle8." + "com", the
 * click URL "http://wiki." + "micdoodle8." + "com/wiki/1". Swapping those exact constants makes the text read
 * "Енциклопедія 2P2R" and the click open the pack's wiki on the matching page. Only the two classes are touched.
 * /gchelp is built on the server, the first-flight hints on the client, so both sides need it.
 */
public class GcWikiTransformer implements IClassTransformer {
    static final String WIKI = "https://akitrex1as.github.io/2p2r-wiki/";
    private static final String HELP = "micdoodle8.mods.galacticraft.core.command.CommandGCHelp";
    private static final String HINTS = "micdoodle8.mods.galacticraft.core.entities.player.PlayerClient";
    private static final String TAIL = "\",\"color\":\"green\",\"hoverEvent\":{\"action\":\"show_text\",\"value\":{\"text\":\"";
    private static final Map<String, String> T = new HashMap<>();

    static {
        T.put("wiki.", "Енциклопедія 2P2R");   // Енциклопедія 2P2R
        T.put("micdoodle8.", "");
        // end of the visible text: drop the "com" / "com/wiki/n" that followed the domain
        T.put("com" + TAIL, TAIL);
        T.put("com/wiki/1" + TAIL, TAIL);
        T.put("com/wiki/2" + TAIL, TAIL);
        T.put("com/wiki/oil" + TAIL, TAIL);
        T.put("com/wiki/pre" + TAIL, TAIL);
        // the URL: its start, then the page
        T.put("\",\"color\":\"yellow\"}},\"clickEvent\":{\"action\":\"open_url\",\"value\":\"http://wiki.",
              "\",\"color\":\"yellow\"}},\"clickEvent\":{\"action\":\"open_url\",\"value\":\"" + WIKI);
        T.put("com/wiki\"}}]", "#home\"}}]");
        T.put("com/wiki/1\"}}]", "#home\"}}]");
        T.put("com/wiki/2\"}}]", "#space-start\"}}]");
        T.put("com/wiki/oil\"}}]", "#space-start\"}}]");
        T.put("com/wiki/pre\"}}]", "#home\"}}]");
        // hover text and the hints themselves: own keys from 2P2Rcompat's lang (the old ones name the dead wiki)
        T.put("gui.message.clicklink", "2p2rcompat.gcwiki.click");
        T.put("gui.message.help2", "2p2rcompat.gcwiki.help2");
        T.put("gui.message.help3", "2p2rcompat.gcwiki.help3");
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || !(HELP.equals(transformedName) || HINTS.equals(transformedName))) return basicClass;
        final int[] changed = {0};
        ClassReader reader = new ClassReader(basicClass);
        ClassWriter writer = new ClassWriter(0);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String mName, String desc, String sig, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM9, super.visitMethod(access, mName, desc, sig, exceptions)) {
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof String && T.containsKey(value)) {
                            changed[0]++;
                            value = T.get(value);
                        }
                        super.visitLdcInsn(value);
                    }
                };
            }
        }, 0);
        if (changed[0] == 0) return basicClass;
        System.out.println("[2P2Rcompat] Galacticraft wiki links -> pack wiki in " + transformedName + " (" + changed[0] + ")");
        return writer.toByteArray();
    }
}
