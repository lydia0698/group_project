package interface_adapter.generate_shopping_list;

import use_case.generate_shopping_list.GenerateShoppingListInputBoundary;
import use_case.generate_shopping_list.GenerateShoppingListInputData;
import java.util.Map;
import java.util.Objects;

public final class GenerateShoppingListController {
    private final GenerateShoppingListInputBoundary interactor;

    public GenerateShoppingListController(
            GenerateShoppingListInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void generate(String recipeId) {
        generate(recipeId, Map.of());
    }

    public void generate(String recipeId, Map<String, String> confirmedAmounts) {
        interactor.execute(new GenerateShoppingListInputData(
                recipeId, confirmedAmounts));
    }

    public void confirmQuantity(String recipeId, Map<String, String> confirmedAmounts) {
        generate(recipeId, confirmedAmounts);
    }
}
