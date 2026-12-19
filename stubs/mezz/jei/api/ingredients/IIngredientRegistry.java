package mezz.jei.api.ingredients;

public interface IIngredientRegistry {
    default <V> void addIngredientsAtRuntime(mezz.jei.api.recipe.IIngredientType<V> a0, java.util.Collection<V> a1) { }
    default <V> java.util.Collection<V> getAllIngredients(mezz.jei.api.recipe.IIngredientType<V> a0) { return null; }
    default <V> void removeIngredientsAtRuntime(mezz.jei.api.recipe.IIngredientType<V> a0, java.util.Collection<V> a1) { }
}
