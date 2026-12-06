package use_case.search_recipes;

public interface SearchRecipesInputBoundary {

    void loadPantryIngredients();

    void searchByIngredients(SearchRecipesInputData inputData);

    void selectRecipe(SelectRecipeInputData inputData);
}
