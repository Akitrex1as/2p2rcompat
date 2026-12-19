package mezz.jei.gui.ingredients;

public interface IIngredientListElement<V> {
    default V getIngredient() { return null; }
}
