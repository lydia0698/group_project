package use_case.generate_shopping_list;

import java.util.List;

/** Contains the recipe name and shopping list result values. */
public final class GenerateShoppingListOutputData {

  private final String recipeName;
  private final List<ShoppingListItemOutputData> items;

  /** Creates an instance with the supplied dependencies or result values. */
  public GenerateShoppingListOutputData(String recipeName, List<ShoppingListItemOutputData> items) {

    this.recipeName = recipeName;
    this.items = List.copyOf(items);
  }

  public String getRecipeName() {
    return recipeName;
  }

  public List<ShoppingListItemOutputData> getItems() {
    return items;
  }

  public List<String> getMissingIngredients() {
    return items.stream()
        .filter(item -> !item.requiresReview())
        .map(ShoppingListItemOutputData::getName)
        .toList();
  }
}
