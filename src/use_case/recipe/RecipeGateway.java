package use_case.recipe;

import entity.Recipe;

/** Provides complete recipe details to use cases. */
public interface RecipeGateway {
  /** Returns the recipe with the requested identifier, or {@code null} when absent. */
  Recipe findById(String recipeId);
}
