package use_case.generate_shopping_list;

import java.util.Map;

/** Contains the selected recipe ID and confirmed ingredient amounts. */
public class GenerateShoppingListInputData {

  private final String recipeId;

  // Ingredient name -> total required amount confirmed by the user.
  private final Map<String, String> confirmedAmounts;

  /** Creates an instance with the supplied dependencies or result values. */
  public GenerateShoppingListInputData(String recipeId) {
    this(recipeId, Map.of());
  }

  /** Creates an instance with the supplied dependencies or result values. */
  public GenerateShoppingListInputData(String recipeId, Map<String, String> confirmedAmounts) {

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
