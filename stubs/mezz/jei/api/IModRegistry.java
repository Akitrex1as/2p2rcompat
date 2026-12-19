package mezz.jei.api;

public interface IModRegistry {
    default mezz.jei.api.ingredients.IIngredientRegistry getIngredientRegistry() { return null; }
}
