package use_case.search_shopping_recipes;

/** Contains the recipe name query supplied by the user. */
public class SearchShoppingRecipesInputData {

  private final String query;

  /** Creates an instance with the supplied dependencies or result values. */
  public SearchShoppingRecipesInputData(String query) {
    this.query = query;
  }

  public String getQuery() {
    return query;
  }
}
