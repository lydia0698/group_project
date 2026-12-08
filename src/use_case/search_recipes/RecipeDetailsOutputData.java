package use_case.search_recipes;

import java.util.List;

/** Carries complete recipe details from the use case to its presenter. */
public record RecipeDetailsOutputData(
    String id, String name, List<RecipeIngredientOutputData> ingredients, String instructions) {

  /** Creates immutable recipe-detail output data. */
  public RecipeDetailsOutputData {
    ingredients = List.copyOf(ingredients);
  }
}
