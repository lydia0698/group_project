package interface_adapter.search_recipes;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/** Stores observable display state for the recipe-search view. */
public class SearchRecipesViewModel {

  /** Display data for one recipe search result. */
  public record RecipeSummaryDisplay(String id, String name, String imageUrl) {}

  /** Display data for one ingredient in a selected recipe. */
  public record RecipeIngredientDisplay(String name, String recipeAmount) {}

  /** Display data for complete details of a selected recipe. */
  public record RecipeDetailsDisplay(
      String id, String name, List<RecipeIngredientDisplay> ingredients, String instructions) {

    /** Creates immutable recipe-detail display data. */
    public RecipeDetailsDisplay {
      ingredients = List.copyOf(ingredients);
    }
  }

  private List<String> pantryIngredients = List.of();
  private List<RecipeSummaryDisplay> recipes = List.of();
  private RecipeDetailsDisplay selectedRecipe;
  private String errorMessage = "";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  public List<String> getPantryIngredients() {
    return pantryIngredients;
  }

  public void setPantryIngredients(List<String> ingredients) {
    this.pantryIngredients = List.copyOf(ingredients);
  }

  public List<RecipeSummaryDisplay> getRecipes() {
    return recipes;
  }

  public void setRecipes(List<RecipeSummaryDisplay> recipes) {
    this.recipes = List.copyOf(recipes);
  }

  public RecipeDetailsDisplay getSelectedRecipe() {
    return selectedRecipe;
  }

  public void setSelectedRecipe(RecipeDetailsDisplay selectedRecipe) {
    this.selectedRecipe = selectedRecipe;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }

  /** Registers a listener for view-model state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }

  /** Notifies registered listeners that the display state changed. */
  public void firePropertyChanged() {
    support.firePropertyChange("state", null, this);
  }
}
