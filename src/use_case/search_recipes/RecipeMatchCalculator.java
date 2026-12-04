package use_case.search_recipes;

import entity.PantryItem;
import entity.Recipe;
import entity.RecipeIngredient;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RecipeMatchCalculator {

    private final Set<String> availableIngredients =
            new HashSet<>();

    public RecipeMatchCalculator(List<PantryItem> pantryItems) {

        for (PantryItem item : pantryItems) {

            if (item.getQuantity().signum() > 0) {
                availableIngredients.add(
                        normalize(item.getName()));
            }
        }
    }

    public double calculate(Recipe recipe) {

        Set<String> requiredIngredients = new HashSet<>();

        for (RecipeIngredient ingredient
                : recipe.getIngredients()) {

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

        return ingredient == null
                ? ""
                : ingredient.trim().toLowerCase(Locale.ROOT);
    }
}