package entity;

/** Represents an ingredient and its original recipe measurement. */
public class RecipeIngredient {

  private final String name;
  private final String recipeAmount;

  /** Creates the entity from the supplied values. */
  public RecipeIngredient(String name, String recipeAmount) {
    this.name = name;
    this.recipeAmount = recipeAmount;
  }

  public String getName() {
    return name;
  }

  public String getRecipeAmount() {
    return recipeAmount;
  }
}
