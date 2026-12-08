package interface_adapter.search_shopping_recipes;

import interface_adapter.common.UiExecutor;
import java.util.List;
import use_case.search_shopping_recipes.SearchShoppingRecipesOutputBoundary;
import use_case.search_shopping_recipes.SearchShoppingRecipesOutputData;

/** Formats recipe search results and schedules ViewModel updates. */
public class SearchShoppingRecipesPresenter implements SearchShoppingRecipesOutputBoundary {

  private final SearchShoppingRecipesViewModel viewModel;
  private final UiExecutor uiExecutor;

  /** Creates the search shopping recipes presenter. */
  public SearchShoppingRecipesPresenter(
      SearchShoppingRecipesViewModel viewModel, UiExecutor uiExecutor) {

    this.viewModel = viewModel;
    this.uiExecutor = uiExecutor;
  }

  @Override
  public void presentSuccess(SearchShoppingRecipesOutputData outputData) {

    int count = outputData.getRecipes().size();

    String message =
        count == 0
            ? "No recipes found. Try another recipe name."
            : count + " recipes found. Select one " + "to generate a shopping list.";

    List<ShoppingSearchOption> options =
        outputData.getRecipes().stream()
            .map(recipe ->
                new ShoppingSearchOption(recipe.getId(), recipe.getName(), recipe.getImageUrl()))
            .toList();

    updateViewModel(() -> viewModel.setResults(options, message));
  }

  @Override
  public void presentError(String errorMessage) {
    updateViewModel(() -> viewModel.setError(errorMessage));
  }

  private void updateViewModel(Runnable update) {
    uiExecutor.execute(update);
  }
}
