package view.components;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.Icon;
import view.theme.UITheme;

/** Maps common English ingredient words to a consistent local line icon. */
public final class IngredientIconMapper {

  private static final Map<String, AppIcon.Type> KEYWORD_TYPES = createMappings();

  private IngredientIconMapper() {}

  /** Returns an icon for the ingredient at the default size. */
  public static Icon iconFor(String ingredientName) {
    return iconFor(ingredientName, UITheme.ICON_SIZE);
  }

  /** Returns an icon for the ingredient at the requested size. */
  public static Icon iconFor(String ingredientName, int size) {
    AppIcon.Type type = typeFor(ingredientName);
    return new AppIcon(type, size, UITheme.TEXT_PRIMARY);
  }

  static AppIcon.Type typeFor(String ingredientName) {
    if (ingredientName == null || ingredientName.isBlank()) {
      return AppIcon.Type.PACKAGE;
    }

    String normalized =
        ingredientName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();

    AppIcon.Type exact = KEYWORD_TYPES.get(normalized);
    if (exact != null) {
      return exact;
    }

    for (String word : normalized.split("\\s+")) {
      AppIcon.Type wordType = KEYWORD_TYPES.get(word);
      if (wordType != null) {
        return wordType;
      }
    }
    return AppIcon.Type.PACKAGE;
  }

  private static Map<String, AppIcon.Type> createMappings() {
    Map<String, AppIcon.Type> mappings = new HashMap<>();

    add(
        mappings,
        AppIcon.Type.APPLE,
        "apple",
        "apples",
        "pear",
        "pears",
        "peach",
        "peaches",
        "plum",
        "plums",
        "cherry",
        "cherries",
        "mango",
        "mangoes",
        "orange",
        "oranges",
        "lemon",
        "lemons",
        "lime",
        "limes",
        "grape",
        "grapes",
        "berry",
        "berries",
        "strawberry",
        "blueberry",
        "raspberry",
        "pineapple",
        "watermelon",
        "melon");
    add(mappings, AppIcon.Type.BANANA, "banana", "bananas", "plantain", "plantains");
    add(
        mappings,
        AppIcon.Type.VEGETABLE,
        "carrot",
        "carrots",
        "broccoli",
        "spinach",
        "lettuce",
        "cabbage",
        "kale",
        "celery",
        "cucumber",
        "cucumbers",
        "tomato",
        "tomatoes",
        "potato",
        "potatoes",
        "onion",
        "onions",
        "garlic",
        "pepper",
        "peppers",
        "zucchini",
        "eggplant",
        "mushroom",
        "mushrooms",
        "corn",
        "pea",
        "peas",
        "bean",
        "beans",
        "asparagus",
        "avocado");
    add(
        mappings,
        AppIcon.Type.MEAT,
        "chicken",
        "beef",
        "pork",
        "lamb",
        "turkey",
        "duck",
        "steak",
        "bacon",
        "ham",
        "sausage",
        "sausages",
        "meat",
        "veal");
    add(
        mappings,
        AppIcon.Type.FISH,
        "fish",
        "salmon",
        "tuna",
        "cod",
        "tilapia",
        "trout",
        "sardine",
        "sardines",
        "shrimp",
        "prawn",
        "prawns",
        "crab",
        "lobster",
        "seafood",
        "anchovy",
        "anchovies");
    add(
        mappings,
        AppIcon.Type.DAIRY,
        "milk",
        "yogurt",
        "yoghurt",
        "cheese",
        "cream",
        "butter",
        "mozzarella",
        "cheddar",
        "parmesan",
        "dairy");
    add(mappings, AppIcon.Type.EGG, "egg", "eggs");
    add(
        mappings,
        AppIcon.Type.BREAD,
        "bread",
        "bagel",
        "bagels",
        "bun",
        "buns",
        "toast",
        "tortilla",
        "tortillas",
        "croissant",
        "croissants",
        "pita");
    add(
        mappings,
        AppIcon.Type.GRAIN,
        "rice",
        "pasta",
        "noodle",
        "noodles",
        "spaghetti",
        "flour",
        "oat",
        "oats",
        "quinoa",
        "barley",
        "wheat",
        "cereal",
        "couscous");
    add(
        mappings,
        AppIcon.Type.SEASONING,
        "salt",
        "pepper",
        "sugar",
        "paprika",
        "cinnamon",
        "cumin",
        "oregano",
        "basil",
        "thyme",
        "rosemary",
        "spice",
        "spices",
        "seasoning",
        "vanilla",
        "vinegar",
        "oil",
        "sauce",
        "ketchup",
        "mustard",
        "mayonnaise",
        "honey");
    add(
        mappings,
        AppIcon.Type.DRINK,
        "water",
        "juice",
        "tea",
        "coffee",
        "soda",
        "cola",
        "lemonade",
        "drink",
        "beverage",
        "wine",
        "beer");

    return Map.copyOf(mappings);
  }

  private static void add(
      Map<String, AppIcon.Type> mappings, AppIcon.Type type, String... keywords) {
    Arrays.stream(keywords).forEach(keyword -> mappings.put(keyword, type));
  }
}
