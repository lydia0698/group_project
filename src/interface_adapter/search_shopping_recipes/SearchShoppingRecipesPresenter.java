package interface_adapter.search_shopping_recipes;

import use_case.search_shopping_recipes.SearchShoppingRecipesOutputBoundary;
import use_case.search_shopping_recipes.SearchShoppingRecipesOutputData;
import interface_adapter.common.UiExecutor;

import java.util.List;

public class SearchShoppingRecipesPresenter
        implements SearchShoppingRecipesOutputBoundary {

    private final SearchShoppingRecipesViewModel viewModel;
    private final UiExecutor uiExecutor;

    public SearchShoppingRecipesPresenter(
            SearchShoppingRecipesViewModel viewModel,
            UiExecutor uiExecutor) {

        this.viewModel = viewModel;
        this.uiExecutor = uiExecutor;
    }

    @Override
    public void presentSuccess(
            SearchShoppingRecipesOutputData outputData) {

        int count = outputData.getRecipes().size();

        String message = count == 0
                ? "No recipes found. Try another recipe name."
                : count + " recipes found. Select one "
                + "to generate a shopping list.";

        List<ShoppingRecipeOption> options = outputData.getRecipes()
                .stream()
                .map(recipe -> new ShoppingRecipeOption(
                        recipe.getId(),
                        recipe.getName(),
                        recipe.getImageUrl()))
                .toList();

        updateViewModel(() -> viewModel.setResults(
                options,
                message));
    }

    @Override
    public void presentError(String errorMessage) {
        updateViewModel(
                () -> viewModel.setError(errorMessage));
    }

    private void updateViewModel(Runnable update) {
        uiExecutor.execute(update);
    }
}
