package view.components;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Maps common ingredient words to Unicode emoji rendered by the host OS. */
public final class IngredientEmojiMapper {

    private static final Map<String, String> EMOJIS = createMappings();

    private IngredientEmojiMapper() {
    }

    public static String emojiFor(String ingredientName) {
        if (ingredientName == null || ingredientName.isBlank()) {
            return "📦";
        }

        String normalized = ingredientName.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();

        String exact = EMOJIS.get(normalized);
        if (exact != null) {
            return exact;
        }

        for (String word : normalized.split("\\s+")) {
            String emoji = EMOJIS.get(word);
            if (emoji != null) {
                return emoji;
            }
        }
        return "📦";
    }

    private static Map<String, String> createMappings() {
        Map<String, String> emojis = new HashMap<>();

        add(emojis, "🍎", "apple", "apples");
        add(emojis, "🍐", "pear", "pears");
        add(emojis, "🍌", "banana", "bananas", "plantain", "plantains");
        add(emojis, "🍇", "grape", "grapes");
        add(emojis, "🍓", "berry", "berries", "strawberry", "strawberries", "raspberry");
        add(emojis, "🫐", "blueberry", "blueberries");
        add(emojis, "🍑", "peach", "peaches", "plum", "plums");
        add(emojis, "🥭", "mango", "mangoes");
        add(emojis, "🍊", "orange", "oranges", "tangerine", "tangerines");
        add(emojis, "🍋", "lemon", "lemons", "lime", "limes");
        add(emojis, "🍍", "pineapple", "pineapples");
        add(emojis, "🍉", "watermelon", "watermelons", "melon", "melons");
        add(emojis, "🥝", "kiwi", "kiwis");

        add(emojis, "🍅", "tomato", "tomatoes");
        add(emojis, "🥕", "carrot", "carrots");
        add(emojis, "🥦", "broccoli");
        add(emojis, "🥬", "lettuce", "spinach", "cabbage", "kale", "celery");
        add(emojis, "🥒", "cucumber", "cucumbers", "zucchini");
        add(emojis, "🥔", "potato", "potatoes");
        add(emojis, "🧅", "onion", "onions");
        add(emojis, "🧄", "garlic");
        add(emojis, "🌶️", "pepper", "peppers", "chili", "chilli");
        add(emojis, "🌽", "corn");
        add(emojis, "🍄", "mushroom", "mushrooms");
        add(emojis, "🍆", "eggplant", "eggplants");
        add(emojis, "🥑", "avocado", "avocados");
        add(emojis, "🫛", "pea", "peas");
        add(emojis, "🫘", "bean", "beans");

        add(emojis, "🍗", "chicken", "turkey", "duck");
        add(emojis, "🥩", "beef", "steak", "meat", "veal", "lamb");
        add(emojis, "🥓", "bacon", "ham", "pork");
        add(emojis, "🌭", "sausage", "sausages");
        add(emojis, "🐟", "fish", "salmon", "tuna", "cod", "tilapia", "trout", "sardine", "sardines");
        add(emojis, "🍤", "shrimp", "prawn", "prawns");
        add(emojis, "🦀", "crab");
        add(emojis, "🦞", "lobster");

        add(emojis, "🥛", "milk", "cream", "dairy");
        add(emojis, "🧀", "cheese", "mozzarella", "cheddar", "parmesan");
        add(emojis, "🧈", "butter");
        add(emojis, "🥚", "egg", "eggs");
        add(emojis, "🍦", "yogurt", "yoghurt");

        add(emojis, "🍞", "bread", "toast", "loaf");
        add(emojis, "🥯", "bagel", "bagels");
        add(emojis, "🥐", "croissant", "croissants");
        add(emojis, "🫓", "pita", "tortilla", "tortillas");
        add(emojis, "🍚", "rice");
        add(emojis, "🍝", "pasta", "spaghetti", "noodle", "noodles");
        add(emojis, "🌾", "flour", "wheat", "oat", "oats", "barley", "quinoa", "cereal", "couscous");

        add(emojis, "🧂", "salt", "seasoning", "seasonings", "spice", "spices");
        add(emojis, "🍯", "honey");
        add(emojis, "🫒", "olive", "olives", "oil");
        add(emojis, "🥫", "sauce", "ketchup", "mustard", "mayonnaise");
        add(emojis, "🍬", "sugar");

        add(emojis, "💧", "water");
        add(emojis, "🧃", "juice", "lemonade");
        add(emojis, "☕", "coffee", "tea");
        add(emojis, "🥤", "soda", "cola", "drink", "beverage");
        add(emojis, "🍷", "wine");
        add(emojis, "🍺", "beer");

        return Map.copyOf(emojis);
    }

    private static void add(Map<String, String> emojis,
                            String emoji,
                            String... keywords) {
        for (String keyword : keywords) {
            emojis.put(keyword, emoji);
        }
    }
}
