package use_case.search_recipes;

import entity.Recipe;
import entity.RecipeSummary;

import java.util.List;

public class SearchRecipesOutputData {

    private final List<String> pantryIngredients;
    private final List<RecipeSummary> recipes;
    private final Recipe selectedRecipe;

    public SearchRecipesOutputData(
            List<String> pantryIngredients,
            List<RecipeSummary> recipes,
            Recipe selectedRecipe) {

        this.pantryIngredients = List.copyOf(pantryIngredients);
        this.recipes = List.copyOf(recipes);
        this.selectedRecipe = selectedRecipe;
    }

    public List<String> getPantryIngredients() {
        return pantryIngredients;
    }

    public List<RecipeSummary> getRecipes() {
        return recipes;
    }

    public Recipe getSelectedRecipe() {
        return selectedRecipe;
    }
}