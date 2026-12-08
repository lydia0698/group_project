package use_case.generate_shopping_list;

import java.util.List;
import java.util.Optional;

/** Raw shopping-list results without domain entities. */
public final class ShoppingListItemOutputData {

  private final String name;
  private final ShoppingQuantityOutputData requiredQuantity;
  private final ShoppingQuantityOutputData availableQuantity;
  private final ShoppingQuantityOutputData missingQuantity;
  private final List<String> recipeAmounts;
  private final List<ShoppingQuantityOutputData> pantryQuantities;
  private final boolean reviewRequired;
  private final boolean pantryEmpty;
  private final boolean unitMismatch;

  /** Creates an instance with the supplied dependencies or result values. */
  public ShoppingListItemOutputData(
      String name,
      ShoppingQuantityOutputData requiredQuantity,
      ShoppingQuantityOutputData availableQuantity,
      ShoppingQuantityOutputData missingQuantity,
      List<String> recipeAmounts,
      List<ShoppingQuantityOutputData> pantryQuantities,
      boolean reviewRequired,
      boolean pantryEmpty,
      boolean unitMismatch) {

    this.name = name;
    this.requiredQuantity = requiredQuantity;
    this.availableQuantity = availableQuantity;
    this.missingQuantity = missingQuantity;
    this.recipeAmounts = List.copyOf(recipeAmounts);
    this.pantryQuantities = List.copyOf(pantryQuantities);
    this.reviewRequired = reviewRequired;
    this.pantryEmpty = pantryEmpty;
    this.unitMismatch = unitMismatch;
  }

  public String getName() {
    return name;
  }

  public Optional<ShoppingQuantityOutputData> getRequiredQuantity() {
    return Optional.ofNullable(requiredQuantity);
  }

  public Optional<ShoppingQuantityOutputData> getAvailableQuantity() {
    return Optional.ofNullable(availableQuantity);
  }

  public Optional<ShoppingQuantityOutputData> getMissingQuantity() {
    return Optional.ofNullable(missingQuantity);
  }

  public List<String> getRecipeAmounts() {
    return recipeAmounts;
  }

  public List<ShoppingQuantityOutputData> getPantryQuantities() {
    return pantryQuantities;
  }

  /** Returns whether the ingredient requires quantity confirmation. */
  public boolean requiresReview() {
    return reviewRequired;
  }

  public boolean isPantryEmpty() {
    return pantryEmpty;
  }

  /** Returns whether the recipe and pantry units cannot be compared. */
  public boolean hasUnitMismatch() {
    return unitMismatch;
  }
}
