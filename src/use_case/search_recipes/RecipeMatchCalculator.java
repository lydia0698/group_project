package use_case.search_recipes;

import entity.PantryItem;
import entity.Recipe;
import entity.RecipeIngredient;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Calculates how much of a recipe is covered by the current pantry. */
public class RecipeMatchCalculator {

  private final Set<String> availableIngredients = new HashSet<>();

  /** Creates a calculator from the pantry items that have positive quantities. */
  public RecipeMatchCalculator(List<PantryItem> pantryItems) {

    for (PantryItem item : pantryItems) {

      if (item.getQuantity().signum() > 0) {
        availableIngredients.add(normalize(item.getName()));
      }
    }
  }

  /** Returns the fraction of distinct recipe ingredients available in the pantry. */
  public double calculate(Recipe recipe) {

    Set<String> requiredIngredients = new HashSet<>();

    for (RecipeIngredient ingredient : recipe.getIngredients()) {

      String name = normalize(ingredient.getName());

      if (!name.isEmpty()) {
        requiredIngredients.add(name);
      }
    }

    if (requiredIngredients.isEmpty()) {
      return 0.0;
    }

    int matched = 0;

    for (String ingredient : requiredIngredients) {

      if (availableIngredients.contains(ingredient)) {
        matched++;
      }
    }

    return (double) matched / requiredIngredients.size();
  }

  private String normalize(String ingredient) {

    return ingredient == null ? "" : ingredient.trim().toLowerCase(Locale.ROOT);
  }
}
