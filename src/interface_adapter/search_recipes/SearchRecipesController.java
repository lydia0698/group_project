package interface_adapter.search_recipes;

import java.util.List;
import use_case.search_recipes.SearchRecipesInputBoundary;
import use_case.search_recipes.SearchRecipesInputData;
import use_case.search_recipes.SelectRecipeInputData;

/** Converts recipe-search view actions into use-case input data. */
public class SearchRecipesController {

  private final SearchRecipesInputBoundary interactor;

  /** Creates a controller for the supplied recipe-search input boundary. */
  public SearchRecipesController(SearchRecipesInputBoundary interactor) {
    this.interactor = interactor;
  }

  /** Requests the current pantry ingredient choices. */
  public void loadPantryIngredients() {
    interactor.loadPantryIngredients();
  }

  /** Searches using a single ingredient. */
  public void searchByIngredient(String ingredient) {
    if (ingredient == null || ingredient.isBlank()) {
      searchByIngredients(List.of());
    } else {
      searchByIngredients(List.of(ingredient));
    }
  }

  /** Searches using all selected ingredients. */
  public void searchByIngredients(List<String> ingredients) {
    interactor.searchByIngredients(new SearchRecipesInputData(ingredients));
  }

  /** Requests details for the selected recipe. */
  public void selectRecipe(String recipeId) {
    interactor.selectRecipe(new SelectRecipeInputData(recipeId));
  }
}
