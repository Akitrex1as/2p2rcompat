package mezz.jei.api;

public interface IModPlugin {
    default void onRuntimeAvailable(mezz.jei.api.IJeiRuntime a0) { }
    default void register(mezz.jei.api.IModRegistry a0) { }
}
