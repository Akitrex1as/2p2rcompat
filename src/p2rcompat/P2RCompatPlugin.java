package p2rcompat;

import fermiumbooter.FermiumRegistryAPI;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

public class P2RCompatPlugin implements IFMLLoadingPlugin {

    public P2RCompatPlugin() {
        LauncherUpdate.run();

        // MinecraftServer is transformed before the late configs are read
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
