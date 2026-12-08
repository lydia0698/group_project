package interface_adapter.generate_shopping_list;

/** Contains the display values for one shopping list table row. */
public class ShoppingListRow {

  private final String ingredient;
  private final String required;
  private final String available;
  private final String toBuy;
  private final boolean requiresReview;

  /** Creates the shopping list row. */
  public ShoppingListRow(
      String ingredient, String required, String available, String toBuy, boolean requiresReview) {

    this.ingredient = ingredient;
    this.required = required;
    this.available = available;
    this.toBuy = toBuy;
    this.requiresReview = requiresReview;
  }

  public String getIngredient() {
    return ingredient;
  }

  public String getRequired() {
    return required;
  }

  public String getAvailable() {
    return available;
  }

  public String getToBuy() {
    return toBuy;
  }

  /** Returns whether this row needs quantity or unit confirmation. */
  public boolean requiresReview() {
    return requiresReview;
  }
}
