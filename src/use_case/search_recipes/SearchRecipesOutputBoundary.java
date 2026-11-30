package use_case.search_recipes;

public interface SearchRecipesOutputBoundary {

    void presentPantryIngredients(SearchRecipesOutputData outputData);

    void presentSearchResults(SearchRecipesOutputData outputData);

    void presentRecipeDetails(SearchRecipesOutputData outputData);

    void presentError(String message);
}