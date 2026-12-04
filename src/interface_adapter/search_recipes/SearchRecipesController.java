package interface_adapter.search_recipes;

import use_case.search_recipes.SearchRecipesInputBoundary;

import java.util.List;

public class SearchRecipesController {

    private final SearchRecipesInputBoundary interactor;

    public SearchRecipesController(
            SearchRecipesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void loadPantryIngredients() {
        interactor.loadPantryIngredients();
    }

    public void searchByIngredient(String ingredient) {
        interactor.searchByIngredient(ingredient);
    }

    public void searchByIngredients(List<String> ingredients) {
        interactor.searchByIngredients(ingredients);
    }

    public void selectRecipe(String recipeId) {
        interactor.selectRecipe(recipeId);
    }
}