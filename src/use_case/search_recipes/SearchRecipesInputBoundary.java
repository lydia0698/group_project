package use_case.search_recipes;

public interface SearchRecipesInputBoundary {

    void loadPantryIngredients();

    void searchByIngredient(String ingredient);

    void selectRecipe(String recipeId);
}