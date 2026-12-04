package use_case.search_recipes;

import java.util.List;

public interface SearchRecipesInputBoundary {

    void loadPantryIngredients();

    void searchByIngredient(String ingredient);

    void searchByIngredients(List<String> ingredients);

    void selectRecipe(String recipeId);
}