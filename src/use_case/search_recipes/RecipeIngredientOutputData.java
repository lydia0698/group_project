package use_case.search_recipes;

/** Carries one recipe ingredient from the use case to its presenter. */
public record RecipeIngredientOutputData(String name, String recipeAmount) {}
