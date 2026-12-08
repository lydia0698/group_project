package use_case.search_shopping_recipes;

/** Receives shopping recipe search results and errors. */
public interface SearchShoppingRecipesOutputBoundary {

  /** Presents the successful use case result. */
  void presentSuccess(SearchShoppingRecipesOutputData outputData);

  /** Presents an error encountered while executing the use case. */
  void presentError(String errorMessage);
}
