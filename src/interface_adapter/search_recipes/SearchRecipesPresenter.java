package interface_adapter.search_recipes;

import use_case.search_recipes.SearchRecipesOutputBoundary;
import use_case.search_recipes.SearchRecipesOutputData;

import interface_adapter.common.UiExecutor;
import java.util.List;

public class SearchRecipesPresenter
        implements SearchRecipesOutputBoundary {

    private final SearchRecipesViewModel viewModel;
    private final UiExecutor uiExecutor;

    public SearchRecipesPresenter(
            SearchRecipesViewModel viewModel, UiExecutor uiExecutor) {
        this.viewModel = viewModel;
        this.uiExecutor = uiExecutor;
    }

    @Override
    public void presentPantryIngredients(
            SearchRecipesOutputData outputData) {

        uiExecutor.execute(() -> {

            viewModel.setPantryIngredients(
                    outputData.getPantryIngredients());

            viewModel.setRecipes(List.of());
            viewModel.setSelectedRecipe(null);
            viewModel.setErrorMessage("");
            viewModel.firePropertyChanged();
        });
    }

    @Override
    public void presentSearchResults(
            SearchRecipesOutputData outputData) {

        uiExecutor.execute(() -> {

            viewModel.setRecipes(
                    outputData.getRecipes().stream()
                            .map(recipe ->
                                    new SearchRecipesViewModel.RecipeSummaryDisplay(
                                            recipe.id(),
                                            recipe.name(),
                                            recipe.imageUrl()))
                            .toList());
            viewModel.setSelectedRecipe(null);

            if (outputData.getRecipes().isEmpty()) {
                viewModel.setErrorMessage(
                        "No matching recipes found.");
            } else {
                viewModel.setErrorMessage("");
            }

            viewModel.firePropertyChanged();
        });
    }

    @Override
    public void presentRecipeDetails(
            SearchRecipesOutputData outputData) {

        uiExecutor.execute(() -> {

            var recipe = outputData.getSelectedRecipe();

            if (recipe == null) {
                viewModel.setSelectedRecipe(null);
            } else {
                var ingredients = recipe.ingredients().stream()
                        .map(ingredient ->
                                new SearchRecipesViewModel.RecipeIngredientDisplay(
                                        ingredient.name(),
                                        ingredient.recipeAmount()))
                        .toList();

                viewModel.setSelectedRecipe(
                        new SearchRecipesViewModel.RecipeDetailsDisplay(
                                recipe.id(),
                                recipe.name(),
                                ingredients,
                                recipe.instructions()));
            }

            viewModel.setErrorMessage("");
            viewModel.firePropertyChanged();
        });
    }

    @Override
    public void presentError(String message) {

        uiExecutor.execute(() -> {

            viewModel.setSelectedRecipe(null);
            viewModel.setErrorMessage(message);
            viewModel.firePropertyChanged();
        });
    }
}
