package mezz.jei.api.recipe;

public interface IRecipeCategory<T extends mezz.jei.api.recipe.IRecipeWrapper> {
    default java.lang.String getUid() { return null; }
}
