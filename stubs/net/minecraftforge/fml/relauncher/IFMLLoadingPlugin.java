package net.minecraftforge.fml.relauncher;

public interface IFMLLoadingPlugin {
    default java.lang.String[] getASMTransformerClass() { return null; }
    default java.lang.String getAccessTransformerClass() { return null; }
    default java.lang.String getModContainerClass() { return null; }
    default java.lang.String getSetupClass() { return null; }
    default void injectData(java.util.Map<java.lang.String, java.lang.Object> a0) { }
}
