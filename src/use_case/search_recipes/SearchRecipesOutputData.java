package use_case.search_recipes;

import java.util.List;

/** Carries recipe-search results from the interactor to the presenter. */
public class SearchRecipesOutputData {

  private final List<String> pantryIngredients;
  private final List<RecipeSummaryOutputData> recipes;
  private final RecipeDetailsOutputData selectedRecipe;

  /** Creates immutable recipe-search output data. */
  public SearchRecipesOutputData(
      List<String> pantryIngredients,
      List<RecipeSummaryOutputData> recipes,
      RecipeDetailsOutputData selectedRecipe) {

    this.pantryIngredients = List.copyOf(pantryIngredients);
    this.recipes = List.copyOf(recipes);
    this.selectedRecipe = selectedRecipe;
  }

  public List<String> getPantryIngredients() {
    return pantryIngredients;
  }

  public List<RecipeSummaryOutputData> getRecipes() {
    return recipes;
  }

  public RecipeDetailsOutputData getSelectedRecipe() {
    return selectedRecipe;
  }
}
