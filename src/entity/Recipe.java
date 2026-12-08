package entity;

import java.util.List;

/** Contains recipe details, ingredients, and cooking instructions. */
public class Recipe {

  private final String id;
  private final String name;
  private final List<RecipeIngredient> ingredients;
  private final String instructions;

  /** Creates the entity from the supplied values. */
  public Recipe(String id, String name, List<RecipeIngredient> ingredients) {
    this(id, name, ingredients, "");
  }

  /** Creates the entity from the supplied values. */
  public Recipe(String id, String name, List<RecipeIngredient> ingredients, String instructions) {
    this.id = id;
    this.name = name;
    this.ingredients = List.copyOf(ingredients);
    this.instructions = instructions;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public List<RecipeIngredient> getIngredients() {
    return ingredients;
  }

  public String getInstructions() {
    return instructions;
  }
}
