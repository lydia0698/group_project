package use_case.recipe;

import entity.RecipeSummary;
import java.util.List;

/** Provides recipe-summary searches by recipe name. */
public interface RecipeSearchGateway {

  /**
   * Searches for recipes whose names match the supplied query.
   *
   * @param query the recipe name to search for
   * @return summaries of matching recipes
   */
  List<RecipeSummary> searchByName(String query);
}
