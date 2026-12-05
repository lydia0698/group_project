package use_case.search_shopping_recipes;

import java.util.List;

public final class SearchShoppingRecipesOutputData {

    private final List<ShoppingRecipeOutputData> recipes;

    public SearchShoppingRecipesOutputData(
            List<ShoppingRecipeOutputData> recipes) {

        this.recipes = List.copyOf(recipes);
    }

    public List<ShoppingRecipeOutputData> getRecipes() {
        return recipes;
    }
}