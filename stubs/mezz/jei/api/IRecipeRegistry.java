package mezz.jei.api;

public interface IRecipeRegistry {
    default java.util.List<mezz.jei.api.recipe.IRecipeCategory> getRecipeCategories() { return null; }
    default <T extends mezz.jei.api.recipe.IRecipeWrapper> java.util.List<T> getRecipeWrappers(mezz.jei.api.recipe.IRecipeCategory<T> a0) { return null; }
    default void hideRecipe(mezz.jei.api.recipe.IRecipeWrapper a0, java.lang.String a1) { }
    default void unhideRecipe(mezz.jei.api.recipe.IRecipeWrapper a0, java.lang.String a1) { }
}
