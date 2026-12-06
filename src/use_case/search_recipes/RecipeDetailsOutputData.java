package use_case.search_recipes;

import java.util.List;

public record RecipeDetailsOutputData(
        String id,
        String name,
        List<RecipeIngredientOutputData> ingredients,
        String instructions) {

    public RecipeDetailsOutputData {
        ingredients = List.copyOf(ingredients);
    }
}
