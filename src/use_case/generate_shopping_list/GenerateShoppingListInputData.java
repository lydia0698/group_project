package use_case.generate_shopping_list;

import java.util.Map;

public class GenerateShoppingListInputData {

    private final String recipeId;

    // Ingredient name -> total required amount confirmed by the user.
    private final Map<String, String> confirmedAmounts;

    public GenerateShoppingListInputData(String recipeId) {
        this(recipeId, Map.of());
    }

    public GenerateShoppingListInputData(
            String recipeId,
            Map<String, String> confirmedAmounts) {

        this.recipeId = recipeId;
        this.confirmedAmounts = Map.copyOf(confirmedAmounts);
    }

    public String getRecipeId() {
        return recipeId;
    }

    public Map<String, String> getConfirmedAmounts() {
        return confirmedAmounts;
    }
}
