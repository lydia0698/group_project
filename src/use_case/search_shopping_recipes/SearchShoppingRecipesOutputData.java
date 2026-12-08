package use_case.search_shopping_recipes;

import java.util.List;

/** Contains recipe search results without domain entities. */
public final class SearchShoppingRecipesOutputData {

  private final List<ShoppingRecipeOutputData> recipes;

  /** Creates an instance with the supplied dependencies or result values. */
  public SearchShoppingRecipesOutputData(List<ShoppingRecipeOutputData> recipes) {

    this.recipes = List.copyOf(recipes);
  }

  public List<ShoppingRecipeOutputData> getRecipes() {
    return recipes;
  }
}
