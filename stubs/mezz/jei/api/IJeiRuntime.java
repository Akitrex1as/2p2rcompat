package mezz.jei.api;

public interface IJeiRuntime {
    default mezz.jei.api.IBookmarkOverlay getBookmarkOverlay() { return null; }
    default mezz.jei.api.IRecipeRegistry getRecipeRegistry() { return null; }
}
