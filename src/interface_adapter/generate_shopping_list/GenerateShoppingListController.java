package interface_adapter.generate_shopping_list;

import java.util.Map;
import java.util.Objects;
import use_case.generate_shopping_list.GenerateShoppingListInputBoundary;
import use_case.generate_shopping_list.GenerateShoppingListInputData;

/** Accepts shopping list requests and invokes the input boundary. */
public final class GenerateShoppingListController {
  private final GenerateShoppingListInputBoundary interactor;

  /** Creates the generate shopping list controller. */
  public GenerateShoppingListController(GenerateShoppingListInputBoundary interactor) {
    this.interactor = Objects.requireNonNull(interactor);
  }

  /** Generates a shopping list for the selected recipe. */
  public void generate(String recipeId) {
    generate(recipeId, Map.of());
  }

  /** Generates a shopping list for the selected recipe. */
  public void generate(String recipeId, Map<String, String> confirmedAmounts) {
    interactor.execute(new GenerateShoppingListInputData(recipeId, confirmedAmounts));
  }

  /** Regenerates the list using the confirmed ingredient amounts. */
  public void confirmQuantity(String recipeId, Map<String, String> confirmedAmounts) {
    generate(recipeId, confirmedAmounts);
  }
}
