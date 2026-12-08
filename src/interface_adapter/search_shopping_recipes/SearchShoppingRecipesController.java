package interface_adapter.search_shopping_recipes;

import java.util.Objects;
import use_case.search_shopping_recipes.SearchShoppingRecipesInputBoundary;
import use_case.search_shopping_recipes.SearchShoppingRecipesInputData;

/** Accepts recipe search requests and invokes the input boundary. */
public final class SearchShoppingRecipesController {
  private final SearchShoppingRecipesInputBoundary interactor;

  /** Creates the search shopping recipes controller. */
  public SearchShoppingRecipesController(SearchShoppingRecipesInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /** Searches for recipes matching the supplied query. */
  public void search(String query) {
    interactor.execute(new SearchShoppingRecipesInputData(query));
  }
}
