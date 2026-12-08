package use_case.search_recipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Carries the pantry ingredients selected for a recipe search. */
public record SearchRecipesInputData(List<String> ingredients) {

  /** Creates immutable search input data. */
  public SearchRecipesInputData {
    if (ingredients != null) {
      ingredients = Collections.unmodifiableList(new ArrayList<>(ingredients));
    }
  }
}
