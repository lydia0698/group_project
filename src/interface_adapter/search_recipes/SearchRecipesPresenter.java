package interface_adapter.search_recipes;

import use_case.search_recipes.SearchRecipesOutputBoundary;
import use_case.search_recipes.SearchRecipesOutputData;

import javax.swing.SwingUtilities;
import java.lang.reflect.InvocationTargetException;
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

        runOnEdt(() -> {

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

        runOnEdt(() -> {

            viewModel.setRecipes(outputData.getRecipes());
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

        runOnEdt(() -> {

            viewModel.setSelectedRecipe(
                    outputData.getSelectedRecipe());

            viewModel.setErrorMessage("");
            viewModel.firePropertyChanged();
        });
    }

    @Override
    public void presentError(String message) {

        runOnEdt(() -> {

            viewModel.setSelectedRecipe(null);
            viewModel.setErrorMessage(message);
            viewModel.firePropertyChanged();
        });
    }

    private void runOnEdt(Runnable action) {

        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }

        try {

            SwingUtilities.invokeAndWait(action);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "UI update interrupted.", e);

        } catch (InvocationTargetException e) {

            throw new IllegalStateException(
                    "Unable to update recipe view.",
                    e.getCause());
        }
    }
}