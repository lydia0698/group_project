package interface_adapter.search_recipes;

import use_case.search_recipes.SearchRecipesOutputBoundary;
import use_case.search_recipes.SearchRecipesOutputData;

import java.util.List;

public class SearchRecipesPresenter
        implements SearchRecipesOutputBoundary {

    private final SearchRecipesViewModel viewModel;

    public SearchRecipesPresenter(
            SearchRecipesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentPantryIngredients(
            SearchRecipesOutputData outputData) {

        viewModel.setPantryIngredients(
                outputData.getPantryIngredients());

        viewModel.setRecipes(List.of());
        viewModel.setSelectedRecipe(null);
        viewModel.setErrorMessage("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void presentSearchResults(
            SearchRecipesOutputData outputData) {

        viewModel.setRecipes(outputData.getRecipes());
        viewModel.setSelectedRecipe(null);

        if (outputData.getRecipes().isEmpty()) {
            viewModel.setErrorMessage("No matching recipes found.");
        } else {
            viewModel.setErrorMessage("");
        }

        viewModel.firePropertyChanged();
    }

    @Override
    public void presentRecipeDetails(
            SearchRecipesOutputData outputData) {

        viewModel.setSelectedRecipe(
                outputData.getSelectedRecipe());

        viewModel.setErrorMessage("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void presentError(String message) {

        viewModel.setSelectedRecipe(null);
        viewModel.setErrorMessage(message);
        viewModel.firePropertyChanged();
    }
}