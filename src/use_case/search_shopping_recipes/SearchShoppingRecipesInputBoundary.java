package use_case.search_shopping_recipes;

/** Defines the entry point for shopping recipe searches. */
public interface SearchShoppingRecipesInputBoundary {
  /** Executes the use case with the supplied input values. */
  void execute(SearchShoppingRecipesInputData inputData);
}
