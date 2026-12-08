package use_case.search_recipes;

/** Defines how recipe-search results are presented. */
public interface SearchRecipesOutputBoundary {

  /** Presents the selectable pantry ingredients. */
  void presentPantryIngredients(SearchRecipesOutputData outputData);

  /** Presents matching recipe summaries. */
  void presentSearchResults(SearchRecipesOutputData outputData);

  /** Presents complete details for a selected recipe. */
  void presentRecipeDetails(SearchRecipesOutputData outputData);

  /** Presents a user-facing error message. */
  void presentError(String message);
}
