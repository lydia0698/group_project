package use_case.search_shopping_recipes;

import entity.RecipeSummary;
import java.util.List;
import use_case.recipe.RecipeSearchGateway;

/** Searches for recipes by name and returns raw result values. */
public class SearchShoppingRecipesInteractor implements SearchShoppingRecipesInputBoundary {

  private final RecipeSearchGateway recipeGateway;
  private final SearchShoppingRecipesOutputBoundary presenter;

  /** Creates an instance with the supplied dependencies or result values. */
  public SearchShoppingRecipesInteractor(
      RecipeSearchGateway recipeGateway, SearchShoppingRecipesOutputBoundary presenter) {

    this.recipeGateway = recipeGateway;
    this.presenter = presenter;
  }

  @Override
  public void execute(SearchShoppingRecipesInputData inputData) {
    if (inputData == null || inputData.getQuery() == null || inputData.getQuery().isBlank()) {

      presenter.presentError("Please enter a recipe name.");
      return;
    }

    List<RecipeSummary> recipes;

    try {
      recipes = recipeGateway.searchByName(inputData.getQuery().trim());
    } catch (IllegalStateException exception) {
      presenter.presentError("Unable to search recipes. Please try again.");
      return;
    }

    List<ShoppingRecipeOutputData> outputRecipes =
        recipes.stream()
            .map(recipe ->
                new ShoppingRecipeOutputData(
                    recipe.getId(), recipe.getName(), recipe.getImageUrl()))
            .toList();

    presenter.presentSuccess(new SearchShoppingRecipesOutputData(outputRecipes));
  }
}
