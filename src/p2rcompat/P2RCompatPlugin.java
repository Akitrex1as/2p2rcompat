package p2rcompat;

import fermiumbooter.FermiumRegistryAPI;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

/**
 * The first class of the mod to run, before Minecraft itself is loaded (named in the jar's manifest, see build.py): brings
 * the launcher's files up to date and hands the mixins to FermiumBooter.
 */
public class P2RCompatPlugin implements IFMLLoadingPlugin {

    public P2RCompatPlugin() {
        LauncherUpdate.run();

        // false = early: for Minecraft's own classes, which are transformed before the late configs are read; true = late:
        // for the classes of mods
        FermiumRegistryAPI.enqueueMixin(false, "mixins.2p2rcompat.early.json");
        FermiumRegistryAPI.enqueueMixin(true, "mixins.2p2rcompat.json");
    }

    @Override
    public String[] getASMTransformerClass() {
        // Ukrainian text for Saro's Skin Changer, whose strings are written into its code (see SaroTextTransformer);
        // Galacticraft's dead wiki links point at the pack's wiki (see GcWikiTransformer)
        return new String[]{"p2rcompat.asm.SaroTextTransformer", "p2rcompat.asm.GcWikiTransformer"};
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
