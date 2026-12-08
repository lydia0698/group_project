package use_case.search_recipes;

/** Defines the operations exposed by the recipe-search use case. */
public interface SearchRecipesInputBoundary {

  /** Loads the ingredient choices from the pantry. */
  void loadPantryIngredients();

  /** Searches for recipes containing all selected ingredients. */
  void searchByIngredients(SearchRecipesInputData inputData);

  /** Loads details for the selected recipe. */
  void selectRecipe(SelectRecipeInputData inputData);
}
