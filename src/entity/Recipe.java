package entity;

import java.util.List;

/**
 * Represents a recipe with ingredients and cooking instructions.
 */
public class Recipe {

  private final String id;
  private final String name;
  private final List<RecipeIngredient> ingredients;
  private final String instructions;

  /**
   * Constructs a recipe without cooking instructions.
   *
   * @param id the recipe ID
   * @param name the recipe name
   * @param ingredients the recipe ingredients
   */
  public Recipe(String id, String name, List<RecipeIngredient> ingredients) {
    this(id, name, ingredients, "");
  }

  /**
   * Constructs a recipe with cooking instructions.
   *
   * @param id the recipe ID
   * @param name the recipe name
   * @param ingredients the recipe ingredients
   * @param instructions the cooking instructions
   */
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
