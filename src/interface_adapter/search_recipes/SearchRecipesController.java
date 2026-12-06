package interface_adapter.search_recipes;

import use_case.search_recipes.SearchRecipesInputBoundary;
import use_case.search_recipes.SearchRecipesInputData;
import use_case.search_recipes.SelectRecipeInputData;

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
        if (ingredient == null || ingredient.isBlank()) {
            searchByIngredients(List.of());
        } else {
            searchByIngredients(List.of(ingredient));
        }
    }

    public void searchByIngredients(List<String> ingredients) {
        interactor.searchByIngredients(
                new SearchRecipesInputData(ingredients));
    }

    public void selectRecipe(String recipeId) {
        interactor.selectRecipe(
                new SelectRecipeInputData(recipeId));
    }
}
