package use_case.recipe;

import entity.RecipeSummary;
import java.util.List;

/** Searches for recipes containing a requested ingredient. */
public interface RecipeIngredientSearchGateway {

  /** Returns recipe summaries that contain the requested ingredient. */
  List<RecipeSummary> searchByIngredient(String ingredient);
}
